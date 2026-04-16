// 3. Vigenere Cipher - Server | Input: "HELLO,KEY"
import java.io.*;
import java.net.*;
public class Server {
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        String text = d[0].toUpperCase(), key = d[1].toUpperCase();
        // Generate repeating key
        StringBuilder fullKey = new StringBuilder();
        for (int i=0,j=0; i<text.length(); i++)
            if (Character.isLetter(text.charAt(i))) fullKey.append(key.charAt(j++%key.length()));
            else fullKey.append(text.charAt(i));
        // Encrypt
        StringBuilder enc = new StringBuilder();
        for (int i=0; i<text.length(); i++)
            if (Character.isLetter(text.charAt(i)))
                enc.append((char)('A'+(text.charAt(i)-'A'+fullKey.charAt(i)-'A')%26));
            else enc.append(text.charAt(i));
        // Decrypt
        StringBuilder dec = new StringBuilder();
        for (int i=0; i<enc.length(); i++)
            if (Character.isLetter(enc.charAt(i)))
                dec.append((char)('A'+(enc.charAt(i)-fullKey.charAt(i)+26)%26));
            else dec.append(enc.charAt(i));
        out.println("Plain:    " + text);
        out.println("Key:      " + key + " -> " + fullKey);
        out.println("Encrypt:  " + enc);
        out.println("Decrypt:  " + dec);
        out.println("Strength: Polyalphabetic | Weakness: Repeating key pattern");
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
