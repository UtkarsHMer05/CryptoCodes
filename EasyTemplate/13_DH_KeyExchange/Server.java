// 13. Diffie-Hellman Key Exchange - Server (Bob) | Input: "23,5,6" (p,g,Alice's private a)
import java.io.*;
import java.net.*;
public class Server {
    static long modPow(long base,long exp,long mod){long r=1;base%=mod;while(exp>0){if((exp&1)==1)r=(r*base)%mod;exp>>=1;base=(base*base)%mod;}return r;}
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        long p=Long.parseLong(d[0]), g=Long.parseLong(d[1]), a=Long.parseLong(d[2]);
        long b = 13; // Bob's private key
        long A = modPow(g, a, p); // Alice's public = g^a mod p
        long B = modPow(g, b, p); // Bob's public = g^b mod p
        long secretA = modPow(B, a, p); // Alice's shared = B^a mod p
        long secretB = modPow(A, b, p); // Bob's shared = A^b mod p
        out.println("Public: p=" + p + " g=" + g);
        out.println("Alice: private a=" + a + " public A=g^a mod p=" + A);
        out.println("Bob:   private b=" + b + " public B=g^b mod p=" + B);
        out.println("Alice shared = B^a mod p = " + secretA);
        out.println("Bob shared   = A^b mod p = " + secretB);
        out.println("Match: " + (secretA == secretB));
        // Demo encrypted message
        String msg = "HELLO";
        StringBuilder enc = new StringBuilder();
        for (char c : msg.toCharArray()) enc.append((char)(c ^ (char)(secretA % 256)));
        StringBuilder dec = new StringBuilder();
        for (char c : enc.toString().toCharArray()) dec.append((char)(c ^ (char)(secretA % 256)));
        out.println("Encrypted msg: " + enc);
        out.println("Decrypted msg: " + dec);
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
