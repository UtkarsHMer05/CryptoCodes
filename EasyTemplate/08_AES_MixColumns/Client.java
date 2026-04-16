// 8. AES MixColumns - Client
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("00112233445566778899AABBCCDDEEFF");
        String l; while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
