package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

public class RiskTest {

    private Risk r;

    @BeforeEach
    public void runBefore() {
        r = new Risk(1, "Schedule slip", "Schedule", 2, 3);
    }

    @Test
    public void testConstructorInitializesOpen() {
        assertEquals(RiskStatus.OPEN, r.getStatus());
        assertEquals(6, r.getScore());
    }

    @Test
    public void testGetScore() {
        assertEquals(6, r.getScore());
    }

    @Test
    public void testCloseSetsStatusClosed() {
        r.close();
        assertEquals(RiskStatus.CLOSED, r.getStatus());
    }

    @Test
    public void testCloseRepeat() {
        r.close();
        r.close();
        assertEquals(RiskStatus.CLOSED, r.getStatus());
    }

    @Test
    public void testToStringContainsKeyFields() {
        String s = r.toString();
        assertTrue(s.contains("ID 1"));
        assertTrue(s.contains("Score=6"));
        assertTrue(s.contains("OPEN"));
    }
}
