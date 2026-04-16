// Lab 6: RSA Multiplicative Homomorphic Property - Server
import java.io.*;
import java.net.*;

public class RSAHomoServer {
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

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("RSA Homomorphic Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        long m1 = Long.parseLong(in.readLine()); // message 1
        long m2 = Long.parseLong(in.readLine()); // message 2

        // RSA Key Generation
        long p = 61, q = 53;
        long n = p * q;            // 3233
        long phi = (p-1) * (q-1); // 3120
        long e = 17;               // public exponent
        long d = modInverse(e, phi); // private exponent
        System.out.println("Keys: e=" + e + " d=" + d + " n=" + n);

        // Encrypt both messages
        long c1 = modPow(m1, e, n);
        long c2 = modPow(m2, e, n);
        System.out.println("m1=" + m1 + " -> c1=" + c1);
        System.out.println("m2=" + m2 + " -> c2=" + c2);

        // Homomorphic property: E(m1) * E(m2) mod n = E(m1 * m2)
        long cProduct = (c1 * c2) % n;
        System.out.println("c1 * c2 mod n = " + cProduct);

        // Decrypt the product of ciphertexts
        long decProduct = modPow(cProduct, d, n);
        System.out.println("Decrypt(c1*c2) = " + decProduct);

        // Verify: m1 * m2 mod n
        long expectedProduct = (m1 * m2) % n;
        System.out.println("m1 * m2 mod n = " + expectedProduct);

        out.println("Public Key: (e=" + e + ", n=" + n + ")");
        out.println("m1=" + m1 + " -> E(m1)=" + c1);
        out.println("m2=" + m2 + " -> E(m2)=" + c2);
        out.println("E(m1) * E(m2) mod n = " + cProduct);
        out.println("D(E(m1)*E(m2)) = " + decProduct);
        out.println("m1 * m2 mod n = " + expectedProduct);
        out.println("Homomorphic Verified: " + (decProduct == expectedProduct));
        out.println("Security: Attacker can multiply ciphertexts to get encrypted product without knowing key!");

        s.close(); ss.close();
    }
}
