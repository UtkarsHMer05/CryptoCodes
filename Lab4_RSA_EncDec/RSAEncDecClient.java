// Lab 4b: RSA Encryption & Decryption - Client
import java.io.*;
import java.net.*;

public class RSAEncDecClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        long p = 61, q = 53, msg = 65;
        System.out.println("p=" + p + " q=" + q + " msg=" + msg);
        out.println(p);
        out.println(q);
        out.println(msg);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
 