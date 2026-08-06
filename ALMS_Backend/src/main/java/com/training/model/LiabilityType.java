package com.training.model;

public enum LiabilityType {
    FIXED_DEPOSIT,
    SAVINGS_DEPOSIT,
    RECURRING_DEPOSIT,
    OTHER_LIABILITY;

    public static LiabilityType from(String value) {
        try {
            return LiabilityType.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException(
                    "Liability type must be FIXED_DEPOSIT, SAVINGS_DEPOSIT, RECURRING_DEPOSIT, or OTHER_LIABILITY.");
        }
    }
}
