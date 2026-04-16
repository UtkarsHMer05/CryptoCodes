// Lab 3e: AES Key Expansion - Client
import java.io.*;
import java.net.*;

public class AESKeyExpClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String key = "000102030405060708090A0B0C0D0E0F"; // 128-bit key
        System.out.println("Sending key: " + key);
        out.println(key);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
