// Lab 7a: SHA-512 Hashing - Server
// Built-in library allowed for hashing as per instructions
import java.io.*;
import java.net.*;
import java.security.MessageDigest;

public class SHA512Server {
    static String sha512(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] hash = md.digest(input.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("SHA-512 Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String msg = in.readLine();
        System.out.println("Message: " + msg);

        String hash = sha512(msg);
        System.out.println("SHA-512 Hash: " + hash);
        System.out.println("Hash length: " + hash.length() + " hex chars = " + (hash.length()*4) + " bits");

        // Show avalanche effect - change 1 character
        String msg2 = msg.substring(0, msg.length()-1) + (char)(msg.charAt(msg.length()-1) + 1);
        String hash2 = sha512(msg2);
        System.out.println("\nModified: " + msg2);
        System.out.println("New Hash: " + hash2);

        out.println("Message: " + msg);
        out.println("SHA-512: " + hash);
        out.println("Length: 512 bits (128 hex chars)");
        out.println("Modified msg: " + msg2);
        out.println("New SHA-512: " + hash2);
        out.println("Avalanche: Completely different hash from 1 char change!");
        out.println("SHA-512: 512-bit output, very collision resistant");

        s.close(); ss.close();
    }
}
