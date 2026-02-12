package model;

/**
 * A single project risk entry.
 * Stores fields for details (title, category), risk factors (likelihood, impact),
 * and a status (OPEN or CLOSED). The priority score is computed as likelihood * impact.
 */
public class Risk {

    // REQUIRES: id > 0; title is not null; category is not null; likelihood in [1, 5]; impact in [1, 5]
    // EFFECTS: constructs a risk entry with given id/title/category/likelihood/impact and status
    public Risk(int id, String title, String category, int likelihood, int impact) {
        // stub
    }

    // EFFECTS: returns this risk's unique id
    public int getId() {
        return 0;
    }

    // EFFECTS: returns this risk's title
    public String getTitle() {
        return "";
    }

    // EFFECTS: returns this risk's category
    public String getCategory() {
        return "";
    }

    // EFFECTS: returns this risk's likelihood (1 to 5)
    public int getLikelihood() {
        return 0;
    }

    // EFFECTS: returns this risk's impact (1 to 5)
    public int getImpact() {
        return 0;
    }

    // EFFECTS: return this risk's status (OPEN or CLOSED)
    public RiskStatus getStatus() {
        return null;
    }

    // EFFECTS: returns likelihood * impact
    public int getScore() {
        return 0;
    }

    // REQUIRES: likelihood is in [1, 5]
    // MODIFIES: this
    // EFFECTS: sets this risk's likelihood to given value
    public void setLikelihood(int likelihood) {
        // stub
    }
    
    // REQUIRES: impact is in [1, 5]
    // MODIFIES: this
    // EFFECTS: sets this risk's impact to the given value
    public void setImpact(int impact) {
        // stub
    }

    // MODIFIES: this
    // EFFECTS: sets status to CLOSED
    public void close() {
        // stub
    }

    // EFFECTS: returns a human readable single line summary of risk
    @Override
    public String toString() {
        return "";
    }
}
