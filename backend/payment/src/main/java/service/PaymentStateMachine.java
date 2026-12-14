package service;

import java.time.Duration;
import java.util.EnumSet;
import model.PaymentEvent;
import model.PaymentStatus;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult.ResultType;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Отдельная машина на переход; исходное состояние берётся из заблокированной строки. */
@Component
public class PaymentStateMachine {
    public PaymentStatus target(PaymentStatus current, PaymentEvent event) {
        var machine = machine();
        try {
            machine.getStateMachineAccessor().doWithAllRegions(access -> access.resetStateMachineReactively(
                    new DefaultStateMachineContext<>(current, null, null, null)).block(Duration.ofSeconds(5)));
            machine.startReactively().block(Duration.ofSeconds(5));
            var results = machine.sendEventCollect(Mono.just(MessageBuilder.withPayload(event).build())).block(Duration.ofSeconds(5));
            if (results == null || results.isEmpty() || results.stream().anyMatch(r -> r.getResultType() != ResultType.ACCEPTED)) {
                throw new PaymentConflictException("Недопустимый переход платежа из состояния " + current);
            }
            results.forEach(r -> r.complete().block(Duration.ofSeconds(5)));
            return machine.getState().getId();
        } finally { machine.stopReactively().block(Duration.ofSeconds(5)); }
    }

    private StateMachine<PaymentStatus, PaymentEvent> machine() {
        try {
            var builder = StateMachineBuilder.<PaymentStatus, PaymentEvent>builder();
            builder.configureConfiguration().withConfiguration().autoStartup(false);
            builder.configureStates().withStates().initial(PaymentStatus.CREATING).states(EnumSet.allOf(PaymentStatus.class));
            var transitions = builder.configureTransitions();
            transitions.withExternal().source(PaymentStatus.CREATING).target(PaymentStatus.PENDING).event(PaymentEvent.CREATED);
            for (var source : EnumSet.of(PaymentStatus.CREATING, PaymentStatus.PENDING, PaymentStatus.CANCEL_REQUESTED)) {
                transitions.withExternal().source(source).target(PaymentStatus.SUCCEEDED).event(PaymentEvent.SUCCEED);
                transitions.withExternal().source(source).target(PaymentStatus.FAILED).event(PaymentEvent.FAIL);
            }
            for (var source : EnumSet.of(PaymentStatus.CREATING, PaymentStatus.PENDING)) {
                transitions.withExternal().source(source).target(PaymentStatus.CANCEL_REQUESTED).event(PaymentEvent.REQUEST_CANCEL);
            }
            transitions.withExternal().source(PaymentStatus.PENDING).target(PaymentStatus.CANCELLED).event(PaymentEvent.CANCEL);
            transitions.withExternal().source(PaymentStatus.CANCEL_REQUESTED).target(PaymentStatus.CANCELLED).event(PaymentEvent.CANCEL);
            return builder.build();
        } catch (Exception failure) { throw new IllegalStateException("Cannot build payment state machine", failure); }
    }
}
