package dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import model.VerificationStatus;

public class MedicalCardVerificationRequest {
    @NotNull
    public VerificationStatus verStatus;

    @AssertTrue(message = "Допустимы только VERIFIED или REJECTED")
    public boolean isDecision() {
        return verStatus == VerificationStatus.VERIFIED || verStatus == VerificationStatus.REJECTED;
    }
}
