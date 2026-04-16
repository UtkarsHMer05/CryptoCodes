// 11. RSA KeyGen - Client
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("61,53"); // p,q (two primes)
        String l; while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
