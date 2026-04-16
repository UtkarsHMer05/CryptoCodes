// Lab 7c: Digital Signature Scheme (DSS) - Server (Signer)
// Uses RSA-based signing with SHA-512 hash
import java.io.*;
import java.net.*;
import java.security.MessageDigest;

public class DSSServer {
    static long gcd(long a, long b) {
        while (b != 0) { long t = b; b = a % b; a = t; }
        return a;
    }
    static long modInverse(long a, long m) {
        long m0 = m, x0 = 0, x1 = 1;
        while (a > 1) {
            long q = a / m, t = m;
            m = a % m; a = t; t = x0;
            x0 = x1 - q * x0; x1 = t;
        }
        return x1 < 0 ? x1 + m0 : x1;
    }
    static long modPow(long base, long exp, long mod) {
        long result = 1; base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = (result * base) % mod;
            exp >>= 1; base = (base * base) % mod;
        }
        return result;
    }

    static long hashToLong(String msg) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] hash = md.digest(msg.getBytes());
        // Take first 4 bytes for small number demo
        long h = 0;
        for (int i = 0; i < 4; i++) h = (h << 8) | (hash[i] & 0xFF);
        return Math.abs(h);
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("DSS Server (Signer) on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String msg = in.readLine();
        System.out.println("Message to sign: " + msg);

        // RSA Key Gen
        long p = 61, q = 53, n = p * q;
        long phi = (p-1) * (q-1);
        long e = 17;
        long d = modInverse(e, phi);
        System.out.println("Keys: e=" + e + " d=" + d + " n=" + n);

        // Step 1: Hash the message
        long hashVal = hashToLong(msg) % n;
        System.out.println("Hash(msg) mod n = " + hashVal);

        // Step 2: Sign = Hash^d mod n (sign with private key)
        long signature = modPow(hashVal, d, n);
        System.out.println("Signature = Hash^d mod n = " + signature);

        // Step 3: Verify = Signature^e mod n (verify with public key)
        long verified = modPow(signature, e, n);
        System.out.println("Verify = Sig^e mod n = " + verified);
        System.out.println("Match: " + (verified == hashVal));

        out.println("Message: " + msg);
        out.println("Hash: " + hashVal);
        out.println("Signature: " + signature);
        out.println("Public Key: (e=" + e + ", n=" + n + ")");
        out.println("Verification: Sig^e mod n = " + verified);
        out.println("Valid: " + (verified == hashVal));
        out.println("DSS: Sign with private key, verify with public key. Non-repudiation!");

        s.close(); ss.close();
    }
}
