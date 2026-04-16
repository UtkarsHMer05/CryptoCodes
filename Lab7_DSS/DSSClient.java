// Lab 7c: DSS - Client (Verifier)
import java.io.*;
import java.net.*;

public class DSSClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String msg = "IMPORTANT DOCUMENT";
        System.out.println("Sending message to sign: " + msg);
        out.println(msg);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
