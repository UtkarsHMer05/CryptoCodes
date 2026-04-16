// 9. AES AddRoundKey - Server | Input: "00112233445566778899AABBCCDDEEFF,000102030405060708090A0B0C0D0E0F"
import java.io.*;
import java.net.*;
public class Server {
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        String state = d[0], key = d[1];
        StringBuilder sb = new StringBuilder();
        out.println("State: " + state);
        out.println("Key:   " + key);
        for (int i=0; i<16; i++) {
            int s = Integer.parseInt(state.substring(i*2,i*2+2),16);
            int k = Integer.parseInt(key.substring(i*2,i*2+2),16);
            int r = s ^ k;
            sb.append(String.format("%02X", r));
            out.println(String.format("  %02X XOR %02X = %02X", s, k, r));
        }
        out.println("Result: " + sb);
        out.println("AddRoundKey: XOR is its own inverse (apply twice = original)");
    }
    // ====================
    public static void main(String[] a) throws Exception {
        ServerSocket ss = new ServerSocket(3001); System.out.println("Server on 3001");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        String[] d = in.readLine().split(",");
        solve(d, out);
        s.close(); ss.close();
    }
}
