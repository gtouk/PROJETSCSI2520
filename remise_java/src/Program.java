//Noms: Gilly Dyvan Toukam Mengaptche
//#etudiant : 300268205

// Project CSI2120/CSI2520
// Winter 2026
// Robert Laganiere, uottawa.ca

import java.util.ArrayList;
import java.util.HashMap;

// completed Program class
public class Program {

    private String programID;
    private String name;
    private int quota;
    private int[] rol;

    // matched residents (store objects)
    private ArrayList<Resident> matchedResidents = new ArrayList<>();

    // rank lookup: residentID -> preference rank (0 best)
    private HashMap<Integer, Integer> rankMap = new HashMap<>();

    // constructs a Program
    public Program(String id, String n, int q) {
        programID = id;
        name = n;
        quota = q;
    }

    public String getProgramID() { return programID; }
    public String getName() { return name; }
    public int getQuota() { return quota; }

    public ArrayList<Resident> getMatchedResidents() { return matchedResidents; }

    // the rol in order of preference
    public void setROL(int[] rol) {
        this.rol = rol;

        // build rankMap for O(1) rank checks
        rankMap.clear();
        for (int i = 0; i < rol.length; i++) {
            rankMap.put(rol[i], i);
        }
    }

    // member(residentID): true if resident appears in this program's ROL
    public boolean member(int residentID) {
        return rankMap.containsKey(residentID);
    }

    // rank(residentID): returns rank in ROL, or -1 if not present
    public int rank(int residentID) {
        Integer r = rankMap.get(residentID);
        return (r == null) ? -1 : r;
    }

    // leastPreferred(): returns currently matched resident with worst rank (max rank value)
    public Resident leastPreferred() {
        if (matchedResidents.isEmpty()) return null;

        Resident worst = matchedResidents.get(0);
        int worstRank = rank(worst.getResidentID());

        for (Resident r : matchedResidents) {
            int rr = rank(r.getResidentID());
            if (rr > worstRank) {
                worstRank = rr;
                worst = r;
            }
        }
        return worst;
    }

    // addResident(r):
    // - if r not in ROL => rejected = r
    // - else if space => accept, rejected = null
    // - else replace worst if r better, rejected = worst
    // - else reject r, rejected = r
    public Resident addResident(Resident r) {
        int rRank = rank(r.getResidentID());
        if (rRank == -1) {
            return r; // not acceptable -> reject
        }

        if (matchedResidents.size() < quota) {
            matchedResidents.add(r);
            r.setMatched(this, rRank);
            return null; // accepted, nobody ejected
        }

        Resident worst = leastPreferred();
        int worstRank = rank(worst.getResidentID());

        if (rRank < worstRank) {
            // replace
            matchedResidents.remove(worst);
            worst.unmatch();

            matchedResidents.add(r);
            r.setMatched(this, rRank);

            return worst; // ejected resident
        }

        return r; // rejected
    }

    public int remainingPositions() {
        return quota - matchedResidents.size();
    }

    // string representation
    public String toString() {
        int len = (rol == null) ? 0 : rol.length;
        return "[" + programID + "]: " + name + " {" + quota + "}" + " (" + len + ")";
    }
}
