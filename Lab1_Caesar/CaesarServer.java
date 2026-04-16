// Lab 1a: Caesar Cipher - Server
import java.io.*;
import java.net.*;

public class CaesarServer {
    // Encrypt: shift each letter by key
    static String encrypt(String text, int key) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toUpperCase().toCharArray()) {
            if (Character.isLetter(c)) {
                char enc = (char) ('A' + (c - 'A' + key) % 26);
                System.out.println("  " + c + " -> shift " + key + " -> " + enc);
                sb.append(enc);
            } else sb.append(c);
        }
        return sb.toString();
    }

    // Decrypt: shift each letter by (26 - key)
    static String decrypt(String text, int key) {
        return encrypt(text, 26 - key);
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("Caesar Server running on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String plaintext = in.readLine();
        int key = Integer.parseInt(in.readLine());
        System.out.println("Received: " + plaintext + " | Key: " + key);

        System.out.println("\n--- Encryption Steps ---");
        String cipher = encrypt(plaintext, key);
        System.out.println("Ciphertext: " + cipher);

        System.out.println("\n--- Decryption Steps ---");
        String decrypted = decrypt(cipher, key);
        System.out.println("Decrypted: " + decrypted);

        out.println("Encrypted: " + cipher);
        out.println("Decrypted: " + decrypted);
        out.println("Strength: Simple, fast | Weakness: Only 25 keys, easy brute force");

        s.close(); ss.close();
    }
}
