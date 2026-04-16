// 17. MD5 Hashing - Server | Input: "HELLO WORLD"
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
public class Server {
    static String md5(String s) throws Exception {
        byte[] h = MessageDigest.getInstance("MD5").digest(s.getBytes());
        StringBuilder sb = new StringBuilder(); for(byte b:h) sb.append(String.format("%02X",b)); return sb.toString();
    }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) throws Exception {
        String msg = d[0];
        String hash = md5(msg);
        out.println("Message: " + msg);
        out.println("MD5:     " + hash);
        out.println("Length:  128 bits (32 hex chars)");
        out.println("MD5 vs SHA-512: MD5=128bit (weak, collisions found), SHA-512=512bit (strong)");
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
