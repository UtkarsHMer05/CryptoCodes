// Lab 1c: Vigenere Cipher - Client
import java.io.*;
import java.net.*;

public class VigenereClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String plaintext = "HELLO";
        String key = "KEY";
        System.out.println("Sending: " + plaintext + " | Key: " + key);

        out.println(plaintext);
        out.println(key);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);

        s.close();
    }
}
