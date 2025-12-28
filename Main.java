import java.io.File;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Please provide the XML file name as an argument.");
            return;
        }

        File xmlFile = new File(args[0]);
        if (!xmlFile.exists()) {
            System.out.println("File not found: " + args[0]);
            return;
        }

        AlienFlora flora = new AlienFlora(xmlFile);
        flora.readGenomes();
        flora.evaluateEvolutions();
        flora.evaluateAdaptations();
    }
}
