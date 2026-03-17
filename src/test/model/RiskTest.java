package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import org.junit.jupiter.api.BeforeEach;

@ExcludeFromJacocoGeneratedReport
public class RiskTest {

    private Risk risk;

    @BeforeEach
    public void runBefore() {
        risk = new Risk(1, "Schedule slip", "Schedule", 2, 3);
    }

    @Test
    public void testConstructorInitializesOpen() {
        assertEquals(RiskStatus.OPEN, risk.getStatus());
        assertEquals(6, risk.getScore());
    }

    @Test
    public void testGetScore() {
        assertEquals(6, risk.getScore());
    }

    @Test
    public void testCloseSetsStatusClosed() {
        risk.close();
        assertEquals(RiskStatus.CLOSED, risk.getStatus());
    }

    @Test
    public void testCloseRepeat() {
        risk.close();
        risk.close();
        assertEquals(RiskStatus.CLOSED, risk.getStatus());
    }

    @Test
    public void testToStringContainsKeyFields() {
        String s = risk.toString();
        assertTrue(s.contains("ID 1"));
        assertTrue(s.contains("Score=6"));
        assertTrue(s.contains("OPEN"));
    }

    @Test
    public void testGetTitle() {
        assertEquals("Schedule slip", risk.getTitle());
    }

    @Test
    public void testGetCategory() {
        assertEquals("Schedule", risk.getCategory());
    }

    @Test
    public void testGetImpact() {
        assertEquals(3, risk.getImpact());
    }

    @Test
    public void testGetLikelihood() {
        assertEquals(2, risk.getLikelihood());
    }

    @Test
    public void testConstructorThrowsExceptionBadId() {
        boolean thrown = false;

        try {
            new Risk(0, "A", "B", 1, 1);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testConstructorThrowsExceptionNullTitle() {
        boolean thrown = false;

        try {
            new Risk(1, null, "A", 2, 2);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testConstructorThrowsExceptionNullCategory() {
        boolean thrown = false;

        try {
            new Risk(1, "Prep", null, 2, 2);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testConstructorThrowsExceptionBadLikelihood() {
        boolean thrown = false;

        try {
            new Risk(1, "A", "B", 0, 1);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testConstructorThrowsExceptionBadImpact() {
        boolean thrown = false;

        try {
            new Risk(1, "A", "B", 1, 7);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testSetLikelihoodExceptionTooSmall() {
        boolean thrown = false;

        try {
            risk.setLikelihood(0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testSetLikelihoodExceptionTooLarge() {
        boolean thrown = false;

        try {
            risk.setLikelihood(6);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testSetImpactExceptionTooSmall() {
        boolean thrown = false;

        try {
            risk.setImpact(0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testSetImpactExceptionTooLarge() {
        boolean thrown = false;

        try {
            risk.setImpact(6);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }
}
