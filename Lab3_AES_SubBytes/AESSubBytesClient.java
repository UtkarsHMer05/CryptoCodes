// Lab 3a: AES SubBytes - Client
import java.io.*;
import java.net.*;

public class AESSubBytesClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        // 16 bytes (32 hex chars) state
        String state = "00112233445566778899AABBCCDDEEFF";
        System.out.println("Sending state: " + state);
        out.println(state);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
