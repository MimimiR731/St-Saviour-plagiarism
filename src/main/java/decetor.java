import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class decetor {
    
   // Base value used for hashing
    public static final int D = 256;

    // Prime number used in modulo hashing
    public static final int Q = 101;

    public static void main(String[] args) {
        String originalFile = "poem.txt";
        String plagiarizedFile = "cheat.txt";

        try {
            // Step 1: Read both files into memory
            ArrayList<String> originalLines = readFileLines(originalFile);
            ArrayList<String> plagiarizedLines = readFileLines(plagiarizedFile);

            System.out.println("Original file: " + originalFile);
            System.out.println("Suspicious file: " + plagiarizedFile);
            System.out.println();

            boolean foundAny = false;

            // Step 2: Treat each line from cheat.txt as a pattern to search for
            for (String pattern : plagiarizedLines) {
                if (pattern.trim().isEmpty()) {
                    continue;
                }

                for (int i = 0; i < originalLines.size(); i++) {
                    String text = originalLines.get(i);

                    if (rabinKarpSearch(pattern, text, Q)) {
                        foundAny = true;
                        printMatchReport(pattern, text, i + 1);
                    }
                }
            }

            // Step 3: Print final result if nothing matched
            if (!foundAny) {
                System.out.println("No plagiarism matches were found.");
            }

        } catch (FileNotFoundException e) {
            System.out.println("Error: Could not find one or both files.");
        }
    }

    // Reads a UTF-8 text file line by line and stores each line in an ArrayList
    public static ArrayList<String> readFileLines(String fileName) throws FileNotFoundException {
        ArrayList<String> lines = new ArrayList<>();

        File file = new File(fileName);
        Scanner scanner = new Scanner(file, "UTF-8");

        while (scanner.hasNextLine()) {
            lines.add(scanner.nextLine());
        }

        scanner.close();
        return lines;
    }

    // Prints a detailed explanation of why a match was flagged
    public static void printMatchReport(String pattern, String originalLine, int lineNumber) {
        System.out.println("Plagiarism detected!");
        System.out.println("Matched phrase: \"" + pattern + "\"");

        if (pattern.equals(originalLine)) {
            System.out.println("Reason: This line is exactly the same in both files.");
        }
        }

        System.out.println("Original line number: " + lineNumber);
        System.out.println("Original line: \"" + originalLine + "\"");
        System.out.println();
    


    // Rabin-Karp search method:
    // Returns true if pattern appears anywhere inside txt
    public static boolean rabinKarpSearch(String pattern, String txt, int q) {
        int m = pattern.length();
        int n = txt.length();

        // If the pattern is longer than the text, it cannot match
        if (m > n) {
            return false;
        }

        int patternHash = 0;
        int textHash = 0;
        int h = 1;

        // Calculate h = (D^(m-1)) % q
        for (int i = 0; i < m - 1; i++) {
            h = (h * D) % q;
        }

        // Calculate initial hash values for pattern and first text window
        for (int i = 0; i < m; i++) {
            patternHash = (D * patternHash + pattern.charAt(i)) % q;
            textHash = (D * textHash + txt.charAt(i)) % q;
        }

        // Slide the pattern over the text one character at a time
        for (int i = 0; i <= n - m; i++) {

            // If hashes match, check characters one by one
            if (patternHash == textHash) {
                int j = 0;

                while (j < m && txt.charAt(i + j) == pattern.charAt(j)) {
                    j++;
                }

                // Full match found
                if (j == m) {
                    return true;
                }
            }

            // Calculate hash for the next window
            if (i < n - m) {
                textHash = (D * (textHash - txt.charAt(i) * h) + txt.charAt(i + m)) % q;

                // Make sure hash stays positive
                if (textHash < 0) {
                    textHash += q;
                }
            }
        }

        return false;
    }
}          