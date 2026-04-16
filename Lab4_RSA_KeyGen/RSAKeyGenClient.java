// Lab 4a: RSA Key Generation - Client
import java.io.*;
import java.net.*;

public class RSAKeyGenClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        long p = 61, q = 53; // Two primes
        System.out.println("Sending p=" + p + " q=" + q);
        out.println(p);
        out.println(q);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
