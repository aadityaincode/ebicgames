package ca.ucalgary.seng300.service;

import ca.ucalgary.seng300.domain.Player;

import java.io.IOException;
import java.util.ArrayList;

public abstract class AuthenticationService {
    public static ArrayList<Player> registeredPlayers;

    // Register new account
    public static boolean signup(String username, String password) {
        if (validateUsername(username) && validatePassword(password)) {

        }
        return false;
    }

    // Authenticate existing account
    public static boolean login(String username, String password) {
        return false;
    }



    // Update registered users
    public static void updateRegisteredPlayers() throws IOException {
        registeredPlayers = PlayerDataStore.getAllPlayers();
    }



    // Verify username
    private static boolean validateUsername(String username) {
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedUsername.length() < 4 || Character.isDigit(trimmedUsername.charAt(0))) {
            return false;
        }

        boolean hasLetter = false;
        for (int i = 0; i < trimmedUsername.length(); i++) {
            char ch = trimmedUsername.charAt(i);

            if (Character.isLetter(ch)) {
                hasLetter = true;
                continue;
            }
            if (Character.isDigit(ch)) {
                continue;
            }
            if (ch == '_') {
                continue;
            }
            return false;
        }
        if (!hasLetter) {return false;}
        return true;
    }

    // Verify password
    private static boolean validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        if (password.length() < 6) {
            return false;
        }
        if (password.length() > 20) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;

        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);

            if (Character.isWhitespace(ch)) {
                return RegistrationStatus.PASSWORD_HAS_SPACE;
            }

            if (Character.isLetter(ch)) {
                hasLetter = true;
            }

            if (Character.isDigit(ch)) {
                hasDigit = true;
            }
        }
        if (!hasLetter) {
            return RegistrationStatus.PASSWORD_MISSING_LETTER;
        }
        if (!hasDigit) {
            return RegistrationStatus.PASSWORD_MISSING_NUMBER;
        }
        return RegistrationStatus.SUCCESS;
    }
}