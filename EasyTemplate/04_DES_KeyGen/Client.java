// 4. DES KeyGen - Client
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("133457799BBCDFF1"); // 64-bit key in hex
        String l; while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
