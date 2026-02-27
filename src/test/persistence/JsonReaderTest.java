package persistence;

import model.Risk;
import model.RiskStatus;
import model.RiskRegister;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Citation:
// Adapted from CPSC 210's JSONSERIALIZATIONDEMO project's JsonReaderTest.java
// Accessed 2026-02-26 via GitHub
// Modifications: renamed classes, reconfigured test methods to fit RiskRegister

@ExcludeFromJacocoGeneratedReport
class JsonReaderTest extends JsonTest {

    @Test
    void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");
        try {
            RiskRegister rr = reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testReaderEmptyRiskRegister() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyRiskRegister.json");
        try {
            RiskRegister rr = reader.read();
            assertEquals("My risk register", rr.getName());
            assertEquals(0, rr.getAllRisks().size());
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }

    @Test
    void testReaderGeneralRiskRegister() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralRiskRegister.json");
        try {
            RiskRegister rr = reader.read();
            assertEquals("My risk register", rr.getName());
            List<Risk> risks = rr.getAllRisks();
            assertEquals(2, risks.size());
            checkRisk(1, "Cartwheel", "Exercise", 1, 1, RiskStatus.OPEN, risks.get(0));
            checkRisk(2, "Tripping", "Exercise", 2, 2, RiskStatus.OPEN, risks.get(1));
        } catch (IOException e) {
            fail("Couldn't read from file");
        }
    }
}