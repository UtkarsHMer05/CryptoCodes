// Lab 7a: SHA-512 - Client
import java.io.*;
import java.net.*;

public class SHA512Client {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String msg = "HELLO WORLD";
        System.out.println("Sending: " + msg);
        out.println(msg);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
