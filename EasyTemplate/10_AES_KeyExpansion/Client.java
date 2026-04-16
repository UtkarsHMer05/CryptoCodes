// 10. AES Key Expansion - Client
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("000102030405060708090A0B0C0D0E0F"); // 128-bit key
        String l; while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
