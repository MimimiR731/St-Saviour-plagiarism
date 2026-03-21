import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class decetor {
    
    public static final int D = 256; // Suggested num for D value

    public static final int Q = 101; // Suggested num for Q value

    public static void main(String[] args) throws FileNotFoundException {

        String originalFile = "poem.txt";
        String plagiarizedFile = "cheat.txt";
            
        // read both files into arraylusts of strings
            ArrayList<String> originalLines = readFileLines(originalFile); 
            ArrayList<String> plagiarizedLines = readFileLines(plagiarizedFile); 

            System.out.println("Original file: " + originalFile);
            System.out.println("Suspicious file: " + plagiarizedFile);
            System.out.println(); 

            boolean foundAny = false;

            // checks each line in cheat and sees if it appears in poem
            for (String pattern : plagiarizedLines) {

                if (pattern.trim().isEmpty()) { // skip empty lines
                    continue;
                }

                for (int i = 0; i < originalLines.size(); i++) { 
                    String text = originalLines.get(i);

                    if (rabinKarpSearch(pattern, text, Q)) { // Rabin-Karp search for patterns
                        foundAny = true;
                        printMatchReport(pattern, text, i + 1); // explains why something is being flagged
                    }
                }
            }

            // if no match was found after checking all lines
            if (!foundAny) {  
                System.out.println("No plagiarism matches were found.");
            }
        }

    // Reads a file line by line and stores each line in an ArrayList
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

        if (pattern.equals(originalLine)) { // if the entire line is the same
            System.out.println("Reason: This line is exactly the same in both files.");
        }
        else if (originalLine.contains(pattern)) { // if the pattern is a substring of the original line
            System.out.println("Reason: This phrase appears as part of a line in the original file.");
        }
        else { // if the pattern matches but is not an exact substring (shouldn't happen with Rabin-Karp, but just in case)
            System.out.println("Reason: This phrase matches a line in the original file, but there may be some differences.");
        }

        System.out.println("Original line number: " + lineNumber);
        System.out.println("Original line: \"" + originalLine + "\"");
        System.out.println();
    }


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

        // Calculate initial hash values 
        for (int i = 0; i < m; i++) {
            patternHash = (D * patternHash + pattern.charAt(i)) % q;
            textHash = (D * textHash + txt.charAt(i)) % q;
        }

        // Slide pattern over the text one character at a time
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

            // Calculate hash for next substring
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