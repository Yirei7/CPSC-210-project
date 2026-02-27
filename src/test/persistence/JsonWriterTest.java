package persistence;

import model.Risk;
import model.RiskRegister;
import model.RiskStatus;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Citation:
// Adapted from CPSC 210's JSONSERIALIZATIONDEMO project's JsonWriterTest.java
// Accessed 2026-02-26 via GitHub
// Modifications: renamed classes, reconfigured test methods to fit RiskRegister

@ExcludeFromJacocoGeneratedReport
class JsonWriterTest extends JsonTest {
    //NOTE TO CPSC 210 STUDENTS: the strategy in designing tests for the JsonWriter is to
    //write data to a file and then use the reader to read it back in and check that we
    //read in a copy of what was written out.

    @Test
    void testWriterInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");
            writer.open();
            fail("IOException was expected");
        } catch (IOException e) {
            // pass
        }
    }

    @Test
    void testWriterEmptyWorkroom() {
        try {
            RiskRegister rr = new RiskRegister("My risk register");
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyRiskRegister.json");
            writer.open();
            writer.write(rr);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyRiskRegister.json");
            rr = reader.read();
            assertEquals("My risk register", rr.getName());
            assertEquals(0, rr.getAllRisks().size());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }

    @Test
    void testWriterGeneralWorkroom() {
        try {
            RiskRegister rr = new RiskRegister("My risk register", 1);
            rr.addRisk("Cartwheel", "Exercise", 1, 1);
            rr.addRisk("Tripping", "Exercise", 2, 2);
            JsonWriter writer = new JsonWriter("./data/testWriterGeneralRiskRegister.json");
            writer.open();
            writer.write(rr);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterGeneralRiskRegister.json");
            rr = reader.read();
            assertEquals("My risk register", rr.getName());
            List<Risk> risks = rr.getAllRisks();
            assertEquals(2, risks.size());
            checkRisk(1, "Cartwheel", "Exercise", 1, 1, RiskStatus.OPEN, risks.get(0));
            checkRisk(2, "Tripping", "Exercise", 2, 2, RiskStatus.OPEN, risks.get(1));
    
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        }
    }
}