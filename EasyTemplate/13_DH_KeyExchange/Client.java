// 13. DH Key Exchange - Client
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("23,5,6"); // p,g,Alice's_private_a
        String l; while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
