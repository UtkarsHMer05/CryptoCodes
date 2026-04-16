// Lab 3d: AES AddRoundKey - Client
import java.io.*;
import java.net.*;

public class AESAddKeyClient {
    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        String state = "00112233445566778899AABBCCDDEEFF";
        String key =   "000102030405060708090A0B0C0D0E0F";
        System.out.println("Sending state: " + state + " key: " + key);
        out.println(state);
        out.println(key);

        String line;
        while ((line = in.readLine()) != null)
            System.out.println("Server: " + line);
        s.close();
    }
}
