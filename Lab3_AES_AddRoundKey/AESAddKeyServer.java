// Lab 3d: AES AddRoundKey - Server
// AddRoundKey: XOR state with round key
import java.io.*;
import java.net.*;

public class AESAddKeyServer {
    static int[] addRoundKey(int[] state, int[] key) {
        int[] result = new int[16];
        System.out.println("--- AddRoundKey (XOR) ---");
        for (int i = 0; i < 16; i++) {
            result[i] = state[i] ^ key[i];
            System.out.printf("  %02X XOR %02X = %02X%n", state[i], key[i], result[i]);
        }
        return result;
    }

    static String toHex(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int b : arr) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    static int[] parseHex(String hex) {
        int[] arr = new int[16];
        for (int i = 0; i < 16; i++)
            arr[i] = Integer.parseInt(hex.substring(i*2, i*2+2), 16);
        return arr;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("AES AddRoundKey Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        int[] state = parseHex(in.readLine());
        int[] key = parseHex(in.readLine());

        System.out.println("State: " + toHex(state));
        System.out.println("Key:   " + toHex(key));

        int[] result = addRoundKey(state, key);

        out.println("State:  " + toHex(state));
        out.println("Key:    " + toHex(key));
        out.println("Result: " + toHex(result));
        out.println("AddRoundKey: XOR is its own inverse (apply twice = original)");

        s.close(); ss.close();
    }
}
