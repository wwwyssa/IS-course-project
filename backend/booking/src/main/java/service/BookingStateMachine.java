package service;

import java.time.Duration;
import java.util.EnumSet;
import model.BookingEvent;
import model.BookingStatus;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachineEventResult.ResultType;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Короткоживущая машина на операцию. Состояние всегда восстанавливается из БД. */
@Component
public class BookingStateMachine {
    public BookingStatus target(BookingStatus current, BookingEvent event) {
        StateMachine<BookingStatus, BookingEvent> machine = machine();
        try {
            machine.getStateMachineAccessor().doWithAllRegions(access -> access.resetStateMachineReactively(
                    new DefaultStateMachineContext<>(current, null, null, null)).block(Duration.ofSeconds(5)));
            machine.startReactively().block(Duration.ofSeconds(5));
            var results = machine.sendEventCollect(Mono.just(MessageBuilder.withPayload(event).build()))
                    .block(Duration.ofSeconds(5));
            if (results == null || results.isEmpty() || results.stream().anyMatch(r -> r.getResultType() != ResultType.ACCEPTED)) {
                throw new BookingConflictException("Недопустимый переход из состояния " + current);
            }
            results.forEach(r -> r.complete().block(Duration.ofSeconds(5)));
            return machine.getState().getId();
        } finally { machine.stopReactively().block(Duration.ofSeconds(5)); }
    }

    private StateMachine<BookingStatus, BookingEvent> machine() {
        try {
            var builder = StateMachineBuilder.<BookingStatus, BookingEvent>builder();
            builder.configureConfiguration().withConfiguration().autoStartup(false);
            builder.configureStates().withStates().initial(BookingStatus.AWAITING_PAYMENT)
                    .states(EnumSet.allOf(BookingStatus.class));
            builder.configureTransitions()
                    .withExternal().source(BookingStatus.AWAITING_PAYMENT).target(BookingStatus.CANCELLED).event(BookingEvent.CANCEL).and()
                    .withExternal().source(BookingStatus.CONFIRMED).target(BookingStatus.CANCELLED).event(BookingEvent.CANCEL).and()
                    .withExternal().source(BookingStatus.CONFIRMED).target(BookingStatus.CHECKED_IN).event(BookingEvent.CHECK_IN).and()
                    .withExternal().source(BookingStatus.CHECKED_IN).target(BookingStatus.COMPLETED).event(BookingEvent.CHECK_OUT);
            return builder.build();
        } catch (Exception failure) { throw new IllegalStateException("Cannot build booking state machine", failure); }
    }
}
