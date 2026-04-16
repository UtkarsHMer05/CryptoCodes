// Lab 1b: Playfair Cipher - Server
import java.io.*;
import java.net.*;

public class PlayfairServer {
    static char[][] matrix = new char[5][5];

    // Build 5x5 key matrix (I/J combined)
    static void buildMatrix(String key) {
        boolean[] used = new boolean[26];
        used['J' - 'A'] = true; // J = I
        StringBuilder sb = new StringBuilder();
        for (char c : (key.toUpperCase() + "ABCDEFGHIKLMNOPQRSTUVWXYZ").toCharArray()) {
            if (Character.isLetter(c) && !used[c - 'A']) {
                sb.append(c);
                used[c - 'A'] = true;
            }
        }
        System.out.println("Key Matrix String: " + sb);
        for (int i = 0; i < 25; i++) {
            matrix[i / 5][i % 5] = sb.charAt(i);
        }
        System.out.println("\n--- 5x5 Matrix ---");
        for (char[] row : matrix) {
            for (char c : row) System.out.print(c + " ");
            System.out.println();
        }
    }

    // Find position of char in matrix
    static int[] find(char c) {
        if (c == 'J') c = 'I';
        for (int i = 0; i < 5; i++)
            for (int j = 0; j < 5; j++)
                if (matrix[i][j] == c) return new int[]{i, j};
        return null;
    }

    // Prepare text into digraphs
    static String prepare(String text) {
        text = text.toUpperCase().replaceAll("[^A-Z]", "").replace('J', 'I');
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append(text.charAt(i));
            if (i + 1 < text.length() && text.charAt(i) == text.charAt(i + 1))
                sb.append('X');
        }
        if (sb.length() % 2 != 0) sb.append('X');
        System.out.println("Digraphs: " + sb);
        return sb.toString();
    }

    static String process(String text, boolean encrypt) {
        text = prepare(text);
        StringBuilder sb = new StringBuilder();
        int dir = encrypt ? 1 : -1;
        for (int i = 0; i < text.length(); i += 2) {
            int[] a = find(text.charAt(i)), b = find(text.charAt(i + 1));
            char c1, c2;
            if (a[0] == b[0]) { // Same row
                c1 = matrix[a[0]][(a[1] + dir + 5) % 5];
                c2 = matrix[b[0]][(b[1] + dir + 5) % 5];
                System.out.println("  " + text.charAt(i) + "" + text.charAt(i+1) + " -> Same Row -> " + c1 + c2);
            } else if (a[1] == b[1]) { // Same column
                c1 = matrix[(a[0] + dir + 5) % 5][a[1]];
                c2 = matrix[(b[0] + dir + 5) % 5][b[1]];
                System.out.println("  " + text.charAt(i) + "" + text.charAt(i+1) + " -> Same Col -> " + c1 + c2);
            } else { // Rectangle swap
                c1 = matrix[a[0]][b[1]];
                c2 = matrix[b[0]][a[1]];
                System.out.println("  " + text.charAt(i) + "" + text.charAt(i+1) + " -> Rectangle -> " + c1 + c2);
            }
            sb.append(c1).append(c2);
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("Playfair Server running on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String plaintext = in.readLine();
        String key = in.readLine();
        System.out.println("Received: " + plaintext + " | Key: " + key);

        buildMatrix(key);

        System.out.println("\n--- Encryption ---");
        String cipher = process(plaintext, true);
        System.out.println("Ciphertext: " + cipher);

        System.out.println("\n--- Decryption ---");
        String decrypted = process(cipher, false);
        System.out.println("Decrypted: " + decrypted);

        out.println("Encrypted: " + cipher);
        out.println("Decrypted: " + decrypted);
        out.println("Strength: Digraph substitution harder to break | Weakness: 5x5 matrix limits to 25 chars");

        s.close(); ss.close();
    }
}
