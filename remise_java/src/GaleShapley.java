//Noms: Gilly Dyvan Toukam Mengaptche
//#etudiant : 300268205

// Project CSI2120/CSI2520
// Winter 2026
// Robert Laganiere, uottawa.ca
import java.io.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

// class that generates the resident and program maps + runs matching
public class GaleShapley {

    public HashMap<Integer,Resident> residents;
    public HashMap<String,Program> programs;

    public GaleShapley(String residentsFilename, String programsFilename) throws IOException,
            NumberFormatException {

        readResidents(residentsFilename);
        readPrograms(programsFilename);
    }

    // Reads the residents csv file
    // It populates the residents HashMap
    public void readResidents(String residentsFilename) throws IOException,
            NumberFormatException {

        String line;
        residents= new HashMap<Integer,Resident>();
        BufferedReader br = new BufferedReader(new FileReader(residentsFilename));

        int residentID;
        String firstname;
        String lastname;
        String plist;
        String[] rol;

        // Read each line from the CSV file
        line = br.readLine(); // skipping first line
        while ((line = br.readLine()) != null && line.length() > 0) {

            int split;
            int i;

            // extracts the resident ID
            for (split=0; split < line.length(); split++) {
                if (line.charAt(split) == ',') {
                    break;
                }
            }
            if (split > line.length()-2)
                throw new IOException("Error: Invalid line format: " + line);

            residentID= Integer.parseInt(line.substring(0,split));
            split++;

            // extracts the resident firstname
            for (i= split ; i < line.length(); i++) {
                if (line.charAt(i) == ',') {
                    break;
                }
            }
            if (i > line.length()-2)
                throw new IOException("Error: Invalid line format: " + line);

            firstname= line.substring(split,i);
            split= i+1;

            // extracts the resident lastname
            for (i= split ; i < line.length(); i++) {
                if (line.charAt(i) == ',') {
                    break;
                }
            }
            if (i > line.length()-2)
                throw new IOException("Error: Invalid line format: " + line);

            lastname= line.substring(split,i);
            split= i+1;

            Resident resident= new Resident(residentID,firstname,lastname);

            for (i= split ; i < line.length(); i++) {
                if (line.charAt(i) == '"') {
                    break;
                }
            }

            // extracts the program list
            plist= line.substring(i+2,line.length()-2);
            String delimiter = ","; // Assuming values are separated by commas
            rol = plist.split(delimiter);

            resident.setROL(rol);

            residents.put(residentID,resident);
        }
        br.close();
    }


    // Reads the programs csv file
    // It populates the programs HashMap
    public void readPrograms(String programsFilename) throws IOException,
            NumberFormatException {

        String line;
        programs= new HashMap<String,Program>();
        BufferedReader br = new BufferedReader(new FileReader(programsFilename));

        String programID;
        String name;
        int quota;
        String rlist;
        int[] rol;

        // Read each line from the CSV file
        line = br.readLine(); // skipping first line
        while ((line = br.readLine()) != null && line.length() > 0) {

            int split;
            int i;

            // extracts the program ID
            for (split=0; split < line.length(); split++) {
                if (line.charAt(split) == ',') {
                    break;
                }
            }
            if (split > line.length()-2)
                throw new IOException("Error: Invalid line format: " + line);


            programID= line.substring(0,split);
            split++;

            // extracts the program name
            for (i= split ; i < line.length(); i++) {
                if (line.charAt(i) == ',') {
                    break;
                }
            }
            if (i > line.length()-2)
                throw new IOException("Error: Invalid line format: " + line);

            name= line.substring(split,i);
            split= i+1;

            // extracts the program quota
            for (i= split ; i < line.length(); i++) {
                if (line.charAt(i) == ',') {
                    break;
                }
            }
            if (i > line.length()-2)
                throw new IOException("Error: Invalid line format: " + line);

            quota= Integer.parseInt(line.substring(split,i));
            split= i+1;

            Program program= new Program(programID,name,quota);

            for (i= split ; i < line.length(); i++) {
                if (line.charAt(i) == '"') {
                    break;
                }
            }

            // extracts the resident list
            rlist= line.substring(i+2,line.length()-2);
            String delimiter = ","; // Assuming values are separated by commas
            String[] rol_string = rlist.split(delimiter);
            rol= new int[rol_string.length];
            for (int j=0; j<rol_string.length; j++) {
                rol[j]= Integer.parseInt(rol_string[j]);
            }

            program.setROL(rol);

            programs.put(programID,program);
        }
        br.close();
    }

    // ---------------------------------------------------------
    // Iterative Gale–Shapley (residents propose)
    // ---------------------------------------------------------
    public void run() {
        ArrayDeque<Resident> free = new ArrayDeque<>();

        for (Resident r : residents.values()) {
            if (r.hasMoreChoices()) free.add(r);
        }

        while (!free.isEmpty()) {
            Resident r = free.poll();

            String pid = r.nextProgramToPropose();
            if (pid == null) continue; // no more choices

            Program p = programs.get(pid);
            if (p == null) { // unknown program id in resident ROL
                if (r.hasMoreChoices()) free.add(r);
                continue;
            }

            Resident rejected = p.addResident(r);

            if (rejected == null) {
                // accepted, no ejection
                continue;
            }

            if (rejected == r) {
                // r was rejected
                if (r.hasMoreChoices()) free.add(r);
            } else {
                // someone else was ejected
                if (rejected.hasMoreChoices()) free.add(rejected);
            }
        }
    }

    public int countUnmatchedResidents() {
        int c = 0;
        for (Resident r : residents.values()) {
            if (r.getMatchedProgram() == null) c++;
        }
        return c;
    }

    public int countRemainingPositions() {
        int sum = 0;
        for (Program p : programs.values()) {
            sum += p.remainingPositions();
        }
        return sum;
    }

    public void writeOutput(String outFilename) throws IOException {
        ArrayList<Resident> list = new ArrayList<>(residents.values());
        list.sort(Comparator.comparing(Resident::getLastname).thenComparing(Resident::getFirstname));

        PrintWriter pw = new PrintWriter(new FileWriter(outFilename));
        pw.println("lastname,firstname,residentID,programID,name");

        for (Resident r : list) {
            Program mp = r.getMatchedProgram();
            if (mp == null) {
                pw.printf("%s,%s,%d,XXX,NOT_MATCHED%n",
                        r.getLastname(), r.getFirstname(), r.getResidentID());
            } else {
                pw.printf("%s,%s,%d,%s,%s%n",
                        r.getLastname(), r.getFirstname(), r.getResidentID(),
                        mp.getProgramID(), mp.getName());
            }
        }

        pw.printf("Number of unmatched residents: %d%n", countUnmatchedResidents());
        pw.printf("Number of positions available: %d%n", countRemainingPositions());
        pw.close();
    }
}
