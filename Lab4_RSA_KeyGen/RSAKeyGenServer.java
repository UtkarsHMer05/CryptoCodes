// Lab 4a: RSA Key Generation - Server
// Manual GCD, Modular Inverse, Key Gen
import java.io.*;
import java.net.*;

public class RSAKeyGenServer {
    // GCD using Euclidean algorithm
    static long gcd(long a, long b) {
        System.out.println("  GCD(" + a + ", " + b + ")");
        while (b != 0) { long t = b; b = a % b; a = t; }
        return a;
    }

    // Extended Euclidean: returns modular inverse of a mod m
    static long modInverse(long a, long m) {
        long m0 = m, x0 = 0, x1 = 1;
        if (m == 1) return 0;
        while (a > 1) {
            long q = a / m;
            long t = m;
            m = a % m; a = t;
            t = x0;
            x0 = x1 - q * x0; x1 = t;
        }
        if (x1 < 0) x1 += m0;
        return x1;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("RSA KeyGen Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        long p = Long.parseLong(in.readLine());
        long q = Long.parseLong(in.readLine());

        System.out.println("p = " + p + ", q = " + q);

        // Step 1: n = p * q
        long n = p * q;
        System.out.println("n = p * q = " + n);

        // Step 2: phi(n) = (p-1)(q-1)
        long phi = (p - 1) * (q - 1);
        System.out.println("phi(n) = (p-1)(q-1) = " + phi);

        // Step 3: Choose e such that 1 < e < phi and gcd(e, phi) = 1
        long e = 2;
        while (e < phi) {
            if (gcd(e, phi) == 1) break;
            e++;
        }
        System.out.println("e (public exponent) = " + e);

        // Step 4: d = e^(-1) mod phi
        long d = modInverse(e, phi);
        System.out.println("d (private exponent) = " + d);

        // Verify: e * d mod phi = 1
        System.out.println("Verify: e*d mod phi = " + (e * d % phi));

        out.println("Public Key:  (e=" + e + ", n=" + n + ")");
        out.println("Private Key: (d=" + d + ", n=" + n + ")");
        out.println("phi(n) = " + phi);
        out.println("Verification: e*d mod phi = " + (e * d % phi));

        s.close(); ss.close();
    }
}
