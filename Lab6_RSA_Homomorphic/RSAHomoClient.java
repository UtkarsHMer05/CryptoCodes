// Lab 6: RSA Homomorphic - Client
import java.io.*;
import java.net.*;

public class RSAHomoClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        long m1 = 7, m2 = 3;
        System.out.println("Sending messages: m1=" + m1 + " m2=" + m2);
        out.println(m1);
        out.println(m2);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
