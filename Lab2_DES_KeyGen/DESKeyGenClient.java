// Lab 2a: DES Key Generation - Client
import java.io.*;
import java.net.*;

public class DESKeyGenClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String key = "133457799BBCDFF1"; // 64-bit key in hex
        System.out.println("Sending key: " + key);
        out.println(key);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);

        s.close();
    }
}
