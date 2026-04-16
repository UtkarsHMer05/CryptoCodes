// Lab 1c: Vigenere Cipher - Server
import java.io.*;
import java.net.*;

public class VigenereServer {
    // Generate repeating key
    static String generateKey(String text, String key) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0, j = 0; i < text.length(); i++) {
            if (Character.isLetter(text.charAt(i)))
                sb.append(key.charAt(j++ % key.length()));
            else sb.append(text.charAt(i));
        }
        System.out.println("Generated Key: " + sb);
        return sb.toString();
    }

    static String encrypt(String text, String key) {
        text = text.toUpperCase();
        String fullKey = generateKey(text, key.toUpperCase());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) {
                char enc = (char) ('A' + (c - 'A' + fullKey.charAt(i) - 'A') % 26);
                System.out.println("  " + c + " + " + fullKey.charAt(i) + " = " + enc);
                sb.append(enc);
            } else sb.append(c);
        }
        return sb.toString();
    }

    static String decrypt(String text, String key) {
        text = text.toUpperCase();
        String fullKey = generateKey(text, key.toUpperCase());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetter(c)) {
                char dec = (char) ('A' + (c - fullKey.charAt(i) + 26) % 26);
                System.out.println("  " + c + " - " + fullKey.charAt(i) + " = " + dec);
                sb.append(dec);
            } else sb.append(c);
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("Vigenere Server running on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String plaintext = in.readLine();
        String key = in.readLine();
        System.out.println("Received: " + plaintext + " | Key: " + key);

        System.out.println("\n--- Encryption ---");
        String cipher = encrypt(plaintext, key);
        System.out.println("Ciphertext: " + cipher);

        System.out.println("\n--- Decryption ---");
        String decrypted = decrypt(cipher, key);
        System.out.println("Decrypted: " + decrypted);

        out.println("Encrypted: " + cipher);
        out.println("Decrypted: " + decrypted);
        out.println("Strength: Polyalphabetic, harder frequency analysis | Weakness: Repeating key pattern");

        s.close(); ss.close();
    }
}
