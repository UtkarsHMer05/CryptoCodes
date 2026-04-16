// Lab 2b: DES Full - Client
import java.io.*;
import java.net.*;

public class DESClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String plaintext = "0123456789ABCDEF"; // 64-bit plaintext
        String key = "133457799BBCDFF1";       // 64-bit key
        System.out.println("Sending PT: " + plaintext + " Key: " + key);

        out.println(plaintext);
        out.println(key);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);

        s.close();
    }
}
