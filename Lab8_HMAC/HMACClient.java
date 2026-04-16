// Lab 8: HMAC with SHA-512 - Client
import java.io.*;
import java.net.*;

public class HMACClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String message = "HELLO SECURE WORLD";
        String key = "MYSECRETKEY";
        System.out.println("Sending message: " + message + " key: " + key);
        out.println(message);
        out.println(key);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
