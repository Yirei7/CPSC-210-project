package persistence;

import model.Risk;
import model.RiskRegister;
import model.RiskStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

// Citation:
// Adapted from CPSC 210's JSONSERIALIZATIONDEMO project's JsonTest.java
// Accessed 2026-02-26 via GitHub
// Modifications: renamed class, reconfigured test to fit RiskRegister

@ExcludeFromJacocoGeneratedReport
public class JsonTest {
    protected void checkRisk(int id, String title, String category, int likelilhood, 
                                int impact, RiskStatus status, Risk risk) {
        assertEquals(id, risk.getId());
        assertEquals(title, risk.getTitle());
        assertEquals(category, risk.getCategory());
        assertEquals(likelilhood, risk.getLikelihood());
        assertEquals(impact, risk.getImpact());
        assertEquals(status, risk.getStatus());
    }
}

