// 19. HMAC with SHA-512 - Server | Input: "HELLO SECURE WORLD,MYSECRETKEY"
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;
public class Server {
    static byte[] sha512(byte[] in) throws Exception { return MessageDigest.getInstance("SHA-512").digest(in); }
    static byte[] concat(byte[] a, byte[] b) { byte[] r=new byte[a.length+b.length]; System.arraycopy(a,0,r,0,a.length); System.arraycopy(b,0,r,a.length,b.length); return r; }
    static byte[] xorPad(byte[] k, byte p) { byte[] r=new byte[k.length]; for(int i=0;i<k.length;i++) r[i]=(byte)(k[i]^p); return r; }
    static String hex(byte[] b) { StringBuilder sb=new StringBuilder(); for(byte v:b) sb.append(String.format("%02X",v)); return sb.toString(); }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) throws Exception {
        String msg = d[0];
        byte[] key = d[1].getBytes();
        // Pad key to 128 bytes (SHA-512 block size)
        if (key.length > 128) key = sha512(key);
        key = Arrays.copyOf(key, 128);
        // HMAC = H(K⊕opad || H(K⊕ipad || msg))
        byte[] ipad = xorPad(key, (byte)0x36); // ipad = key XOR 0x36
        byte[] opad = xorPad(key, (byte)0x5C); // opad = key XOR 0x5C
        byte[] inner = sha512(concat(ipad, msg.getBytes()));
        byte[] hmac  = sha512(concat(opad, inner));
        // Verify
        byte[] hmac2 = sha512(concat(opad, sha512(concat(ipad, msg.getBytes()))));
        // Tamper check
        byte[] hmacT = sha512(concat(opad, sha512(concat(ipad, (msg+"X").getBytes()))));
        out.println("Message: " + msg);
        out.println("Key: " + d[1]);
        out.println("HMAC-SHA512: " + hex(hmac));
        out.println("Verified: " + Arrays.equals(hmac, hmac2));
        out.println("Tamper detected: " + !Arrays.equals(hmac, hmacT));
        out.println("Formula: HMAC = H(K xor opad || H(K xor ipad || msg))");
        out.println("ipad=0x36, opad=0x5C");
        out.println("HMAC ensures INTEGRITY + AUTHENTICITY");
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
