// Lab 7b: MD5 Hashing - Server
import java.io.*;
import java.net.*;
import java.security.MessageDigest;

public class MD5Server {
    static String md5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(input.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("MD5 Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String msg = in.readLine();
        System.out.println("Message: " + msg);

        String hash = md5(msg);
        System.out.println("MD5 Hash: " + hash);
        System.out.println("Hash length: " + hash.length() + " hex chars = " + (hash.length()*4) + " bits");

        out.println("Message: " + msg);
        out.println("MD5: " + hash);
        out.println("Length: 128 bits (32 hex chars)");
        out.println("MD5 vs SHA-512: MD5 is 128-bit (weak, collisions found), SHA-512 is 512-bit (strong)");

        s.close(); ss.close();
    }
}
