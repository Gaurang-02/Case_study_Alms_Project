package com.training.model;

public enum AssetType {
    HOME_LOAN,
    VEHICLE_LOAN,
    EDUCATION_LOAN,
    OTHER_LOAN;

    public static AssetType from(String value) {
        try {
            return AssetType.valueOf(value);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IllegalArgumentException(
                    "Asset type must be HOME_LOAN, VEHICLE_LOAN, EDUCATION_LOAN, or OTHER_LOAN.");
        }
    }
}
