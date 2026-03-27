package model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import org.junit.jupiter.api.BeforeEach;

@ExcludeFromJacocoGeneratedReport
public class RiskRegisterTest {

    private RiskRegister register;
    private Risk r1;
    private Risk r2;
    private Risk r3;

    @BeforeEach
    public void setUp() {
        register = new RiskRegister("myRegister");
        r1 = register.addRisk("Minor scope problem", "Scope", 2, 2);
        r2 = register.addRisk("Task delay", "Schedule", 5, 4);
        r3 = register.addRisk("Integration issues", "Technical", 3, 3);
    }

    @Test
    public void testConstructorFirstIdIsOne() {
        RiskRegister rr = new RiskRegister("myRegister");
        Risk r = rr.addRisk("Test", "Cat", 1, 1);
        assertEquals(1, r.getId());
    }

    @Test
    public void testStartingIdConstructorException() {
        boolean thrown = false;

        try {
            new RiskRegister("myRegister", 0);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testStartingIdConstructorUsesStartingId() {
        RiskRegister rr = new RiskRegister("myRegister", 10);
        Risk a = rr.addRisk("A", "BBall", 1, 1);
        Risk b = rr.addRisk("B", "BBall", 1, 1);
        assertEquals(10, a.getId());
        assertEquals(11, b.getId());
    }

    @Test
    public void testAddRiskAddsDistinctRisks() {
        assertNotEquals(r1.getId(), r2.getId());
        assertNotEquals(r2.getId(), r3.getId());
        assertEquals(r1, register.findById(r1.getId()));
        assertEquals(r2, register.findById(r2.getId()));
        assertEquals(r3, register.findById(r3.getId()));
    }

    @Test
    public void testAddRiskThrowsExceptionNullTitle() {
        boolean thrown = false;

        try {
            register.addRisk(null, "Schedule", 3, 3);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }
    
    @Test
    public void testAddRiskThrowsExceptionNullCategory() {
        boolean thrown = false;

        try {
            register.addRisk("Timing", null, 2, 2);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    public void testFindByIdReturnsNullWhenMissing() {
        assertNull(register.findById(67));
    }

    @Test
    public void testUpdateRiskReturnsTrueAndUpdatesScore() {
        boolean ok = register.updateRisk(r1.getId(), 5, 5);
        assertTrue(ok);
        assertEquals(25, register.findById(r1.getId()).getScore());
    }

    @Test
    public void testUpdateRiskReturnsFalseWhenMissing() {
        assertFalse(register.updateRisk(67, 2, 2));
    }

    @Test
    public void testUpdateRiskReturnsFalseWhenClosed() {
        assertTrue(register.closeRisk(r3.getId()));
        assertFalse(register.updateRisk(r3.getId(), 1, 1));
    }

    @Test
    public void testCloseRiskReturnsTrueThenFalseIfAlreadyClosed() {
        assertTrue(register.closeRisk(r2.getId()));
        assertEquals(RiskStatus.CLOSED, register.findById(r2.getId()).getStatus());
        assertFalse(register.closeRisk(r2.getId()));
    }

    @Test
    public void testCloseRiskReturnsFalseWhenMissing() {
        assertFalse(register.closeRisk(67));
    }

    @Test
    public void testGetOpenRisksReturnsAllOpenInInsertionOrder() {
        List<Risk> open = register.getOpenRisks();
        assertEquals(3, open.size());
        assertEquals(r1, open.get(0));
        assertEquals(r2, open.get(1));
        assertEquals(r3, open.get(2));
    }

    @Test
    public void testGetOpenRisksExcludesClosedRisks() {
        assertTrue(register.closeRisk(r2.getId()));
        List<Risk> open = register.getOpenRisks();
        assertEquals(2, open.size());
        assertFalse(open.contains(r2));
    }

    @Test
    public void testGetOpenRisksKeepsInsertionOrderEvenIfScoresDiffer() {
        RiskRegister rr = new RiskRegister("myRegister");
        Risk a = rr.addRisk("A", "Punk", 1, 5);
        Risk b = rr.addRisk("B", "Punk", 5, 5);
        List<Risk> open = rr.getOpenRisks();

        assertEquals(2, open.size());
        assertEquals(a, open.get(0));
        assertEquals(b, open.get(1));
    }

    @Test
    public void testRemoveRiskRemovesExistingRisk() {
        boolean thrown = false;

        try {
            Risk removed = register.removeRisk(r1.getId());
            assertEquals(r1, removed);
            assertEquals(null, register.findById(r1.getId()));
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertFalse(thrown);
    }

    @Test
    public void testRemoveRiskThrowsExceptionIdMissing() {
        boolean thrown = false;

        try {
            register.removeRisk(999);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }

        assertTrue(thrown);
    }

    @Test
    void testviewOpenRisks() {
        List<Risk> view = register.viewOpenRisks();
        assertEquals(3, view.size());
        assertEquals(r1, view.get(0));
        assertEquals(r2, view.get(1));
        assertEquals(r3, view.get(2));
    }
}
