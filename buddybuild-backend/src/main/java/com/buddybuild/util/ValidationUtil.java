package com.buddybuild.util;

import com.buddybuild.exception.CustomException;

public class ValidationUtil {

    public static void validateRatingScore(int score) {
        if (score < Constants.MIN_RATING_SCORE || score > Constants.MAX_RATING_SCORE) {
            throw new CustomException("Rating score must be between 1 and 5");
        }
    }

    public static void validateProficiency(String proficiency) {
        if (!proficiency.equalsIgnoreCase("BEGINNER") &&
            !proficiency.equalsIgnoreCase("INTERMEDIATE") &&
            !proficiency.equalsIgnoreCase("ADVANCED")) {
            throw new CustomException("Proficiency must be BEGINNER, INTERMEDIATE, or ADVANCED");
        }
    }

    public static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new CustomException(fieldName + " cannot be blank");
        }
    }
}
