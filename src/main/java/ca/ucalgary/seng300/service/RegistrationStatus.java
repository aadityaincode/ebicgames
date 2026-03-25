package ca.ucalgary.seng300.service;

/**
 * Shared status values for signup validation and registration flow.
 */
public enum RegistrationStatus {
    SUCCESS,
    USERNAME_TOO_SHORT,
    USERNAME_STARTS_WITH_NUMBER,
    USERNAME_MISSING_LETTER,
    USERNAME_INVALID_SYMBOL,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    PASSWORD_MISSING_LETTER,
    PASSWORD_MISSING_NUMBER,
    PASSWORD_HAS_SPACE,
    USERNAME_EXISTS,
    PERSISTENCE_ERROR
}