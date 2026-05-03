package com.canyon.tutoring.model;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class TutorPayoutMethodTest {

    @Test
    public void isComplete_allRequiredFieldsPresent_returnsTrue() {
        TutorPayoutMethod method = completeMethod();

        assertThat(method.isComplete()).isTrue();
    }

    @Test
    public void isComplete_missingAccountLast4_returnsFalse() {
        TutorPayoutMethod method = completeMethod();
        method.setAccountLast4("");

        assertThat(method.isComplete()).isFalse();
    }

    @Test
    public void getDisplayLabel_redactsBankAccount() {
        TutorPayoutMethod method = completeMethod();

        assertThat(method.getDisplayLabel()).isEqualTo("Canyon Bank ending in 6789");
    }

    private TutorPayoutMethod completeMethod() {
        TutorPayoutMethod method = new TutorPayoutMethod();
        method.setTutorId("tutor-1");
        method.setMethodType("bank_account");
        method.setAccountHolderName("Avery Tutor");
        method.setInstitutionName("Canyon Bank");
        method.setRoutingLast4("1234");
        method.setAccountLast4("6789");
        return method;
    }
}
