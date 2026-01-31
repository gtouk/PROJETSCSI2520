//Noms: Gilly Dyvan Toukam Mengaptche
//#etudiant : 300268205

// Project CSI2120/CSI2520
// Winter 2026
// Robert Laganiere, uottawa.ca

import java.util.Arrays;

// completed Resident class
public class Resident {

    private int residentID;
    private String firstname;
    private String lastname;
    private String[] rol;

    // matching info
    private Program matchedProgram = null;
    private int matchedRank = -1;     // rank in matched program, -1 if unmatched

    // algorithm state: next program to propose to
    private int nextChoiceIndex = 0;

    // constructs a Resident
    public Resident(int id, String fname, String lname) {
        residentID = id;
        firstname = fname;
        lastname = lname;
    }

    // the rol in order of preference
    public void setROL(String[] rol) {
        this.rol = rol;
    }

    // getters needed by algorithm/output
    public int getResidentID() { return residentID; }
    public String getFirstname() { return firstname; }
    public String getLastname() { return lastname; }
    public String[] getROL() { return rol; }

    public Program getMatchedProgram() { return matchedProgram; }
    public int getMatchedRank() { return matchedRank; }

    public void setMatched(Program p, int rankInProgram) {
        matchedProgram = p;
        matchedRank = rankInProgram;
    }

    public void unmatch() {
        matchedProgram = null;
        matchedRank = -1;
    }

    public boolean hasMoreChoices() {
        return rol != null && nextChoiceIndex < rol.length;
    }

    // returns next program id to propose to (and advances pointer)
    public String nextProgramToPropose() {
        if (!hasMoreChoices()) return null;
        return rol[nextChoiceIndex++];
    }

    // string representation
    public String toString() {
        int len = (rol == null) ? 0 : rol.length;
        return "[" + residentID + "]: " + firstname + " " + lastname + " (" + len + ")";
    }
}
