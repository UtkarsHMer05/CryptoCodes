// 16. SHA-512 Hashing - Server | Input: "HELLO WORLD"
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
public class Server {
    static String sha512(String s) throws Exception {
        byte[] h = MessageDigest.getInstance("SHA-512").digest(s.getBytes());
        StringBuilder sb = new StringBuilder(); for(byte b:h) sb.append(String.format("%02X",b)); return sb.toString();
    }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) throws Exception {
        String msg = d[0];
        String hash = sha512(msg);
        String msg2 = msg.substring(0,msg.length()-1)+(char)(msg.charAt(msg.length()-1)+1);
        String hash2 = sha512(msg2);
        out.println("Message:  " + msg);
        out.println("SHA-512:  " + hash);
        out.println("Length:   512 bits (128 hex chars)");
        out.println("Modified: " + msg2);
        out.println("New Hash: " + hash2);
        out.println("Avalanche: 1 char change -> completely different hash!");
        out.println("SHA-512: Strong collision resistance, 512-bit output");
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
