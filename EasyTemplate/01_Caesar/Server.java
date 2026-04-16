// 1. Caesar Cipher - Server | Input: "HELLO,3"
import java.io.*;
import java.net.*;
public class Server {
    // ====== ONLY WRITE THIS ======
    static void solve(String[] d, PrintWriter out) {
        String text = d[0].toUpperCase();
        int key = Integer.parseInt(d[1]);
        StringBuilder enc = new StringBuilder(), dec = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                enc.append((char)('A' + (c - 'A' + key) % 26));
            } else enc.append(c);
        }
        for (char c : enc.toString().toCharArray()) {
            if (Character.isLetter(c)) {
                dec.append((char)('A' + (c - 'A' + 26 - key) % 26));
            } else dec.append(c);
        }
        out.println("Plain:   " + text);
        out.println("Key:     " + key);
        out.println("Encrypt: " + enc);
        out.println("Decrypt: " + dec);
        out.println("Strength: Simple | Weakness: Only 25 keys, brute force easy");
    }
    // =============================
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
