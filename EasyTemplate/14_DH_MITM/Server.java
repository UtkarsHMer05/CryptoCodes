// 14. DH MITM Attack - Server | Input: "23,5,6" (p,g,Alice's_a)
// Simulates: Alice, Attacker, Bob all in one program
import java.io.*;
import java.net.*;
public class Server {
    static long modPow(long base,long exp,long mod){long r=1;base%=mod;while(exp>0){if((exp&1)==1)r=(r*base)%mod;exp>>=1;base=(base*base)%mod;}return r;}
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        long p=Long.parseLong(d[0]), g=Long.parseLong(d[1]), a=Long.parseLong(d[2]);
        long b = 13; // Bob's private
        long e = 9;  // Attacker's private
        long A = modPow(g,a,p); // Alice -> g^a mod p
        long B = modPow(g,b,p); // Bob   -> g^b mod p
        long E = modPow(g,e,p); // Eve   -> g^e mod p
        out.println("=== NORMAL (no attack) ===");
        out.println("Alice A=" + A + " Bob B=" + B);
        out.println("Shared = " + modPow(B,a,p));
        out.println("");
        out.println("=== MITM ATTACK ===");
        out.println("Attacker intercepts, sends E=" + E + " to both");
        long secretAliceEve = modPow(A, e, p); // Attacker-Alice shared
        long secretBobEve = modPow(B, e, p);   // Attacker-Bob shared
        out.println("Attacker-Alice shared = A^e mod p = " + secretAliceEve);
        out.println("Attacker-Bob shared   = B^e mod p = " + secretBobEve);
        // Alice encrypts with her shared key (with attacker)
        long aliceShared = modPow(E, a, p); // Alice thinks E is Bob
        String msg = "HELLO";
        StringBuilder enc = new StringBuilder();
        for (char c : msg.toCharArray()) enc.append((char)(c^(char)(aliceShared%256)));
        // Attacker decrypts with Alice's shared key
        StringBuilder dec = new StringBuilder();
        for (char c : enc.toString().toCharArray()) dec.append((char)(c^(char)(secretAliceEve%256)));
        out.println("Alice encrypts '" + msg + "' with key=" + aliceShared);
        out.println("Attacker decrypts: " + dec);
        // Attacker re-encrypts modified msg for Bob
        String modified = "HACKED";
        long bobShared = modPow(E, b, p);
        StringBuilder reEnc = new StringBuilder();
        for (char c : modified.toCharArray()) reEnc.append((char)(c^(char)(secretBobEve%256)));
        StringBuilder bobDec = new StringBuilder();
        for (char c : reEnc.toString().toCharArray()) bobDec.append((char)(c^(char)(bobShared%256)));
        out.println("Attacker sends modified '" + modified + "' to Bob");
        out.println("Bob decrypts: " + bobDec);
        out.println("");
        out.println("Countermeasure: Digital certificates, authenticated key exchange");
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
