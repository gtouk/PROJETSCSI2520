//Noms: Gilly Dyvan Toukam Mengaptche
//#etudiant : 300268205

public class StableMatching {
    public static void main(String[] args) {
        if (args.length != 3) {
            System.out.println("Usage: java StableMatching <residents.csv> <programs.csv> <output.txt>");
            return;
        }

        try {
            GaleShapley gs = new GaleShapley(args[0], args[1]);
            gs.run();
            gs.writeOutput(args[2]);
            System.out.println("Done. Output written to: " + args[2]);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
