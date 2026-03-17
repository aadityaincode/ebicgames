package ca.ucalgary.seng300;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class JUnitTesting {

    @Test
    void testAddition() {
        assertNotEquals(1+2+3,5);
    }
}
