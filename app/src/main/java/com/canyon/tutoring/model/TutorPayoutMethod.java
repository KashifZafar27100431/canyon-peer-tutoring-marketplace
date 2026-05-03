package com.canyon.tutoring.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

public class TutorPayoutMethod {
    private String tutorId;
    private String methodType;
    private String accountHolderName;
    private String institutionName;
    private String routingLast4;
    private String accountLast4;
    private String providerAccountId;
    private String verificationStatus;
    private boolean defaultMethod;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public TutorPayoutMethod() {
    }

    @Exclude
    public boolean isComplete() {
        return hasText(tutorId)
                && hasText(methodType)
                && hasText(accountHolderName)
                && hasText(institutionName)
                && hasText(routingLast4)
                && hasText(accountLast4)
                && isVerified();
    }

    @Exclude
    public boolean isVerified() {
        return verificationStatus == null
                || verificationStatus.trim().isEmpty()
                || "verified".equalsIgnoreCase(verificationStatus.trim());
    }

    @Exclude
    public String getDisplayLabel() {
        String institution = hasText(institutionName) ? institutionName.trim() : "Payout account";
        String last4 = hasText(accountLast4) ? accountLast4.trim() : "----";
        return institution + " ending in " + last4;
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    public String getMethodType() { return methodType; }
    public void setMethodType(String methodType) { this.methodType = methodType; }

    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public String getRoutingLast4() { return routingLast4; }
    public void setRoutingLast4(String routingLast4) { this.routingLast4 = routingLast4; }

    public String getAccountLast4() { return accountLast4; }
    public void setAccountLast4(String accountLast4) { this.accountLast4 = accountLast4; }

    public String getProviderAccountId() { return providerAccountId; }
    public void setProviderAccountId(String providerAccountId) { this.providerAccountId = providerAccountId; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }

    public boolean isDefaultMethod() { return defaultMethod; }
    public void setDefaultMethod(boolean defaultMethod) { this.defaultMethod = defaultMethod; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}
