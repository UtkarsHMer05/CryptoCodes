// Lab 4b: RSA Encryption & Decryption - Server
// Full RSA with manual modular exponentiation
import java.io.*;
import java.net.*;

public class RSAEncDecServer {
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

    // Modular exponentiation: (base^exp) mod mod  -- Square and Multiply
    static long modPow(long base, long exp, long mod) {
        long result = 1;
        base %= mod;
        System.out.print("  ModPow: ");
        while (exp > 0) {
            if ((exp & 1) == 1) {
                result = (result * base) % mod;
                System.out.print("*" + base + " ");
            }
            exp >>= 1;
            base = (base * base) % mod;
        }
        System.out.println("= " + result);
        return result;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("RSA Enc/Dec Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        long p = Long.parseLong(in.readLine());
        long q = Long.parseLong(in.readLine());
        long msg = Long.parseLong(in.readLine());

        long n = p * q;
        long phi = (p-1) * (q-1);
        long e = 2;
        while (gcd(e, phi) != 1) e++;
        long d = modInverse(e, phi);

        System.out.println("p=" + p + " q=" + q + " n=" + n + " phi=" + phi);
        System.out.println("e=" + e + " d=" + d);
        System.out.println("Message: " + msg);

        // Encrypt: C = M^e mod n
        System.out.println("\n--- Encryption: C = M^e mod n ---");
        long cipher = modPow(msg, e, n);
        System.out.println("Ciphertext: " + cipher);

        // Decrypt: M = C^d mod n
        System.out.println("\n--- Decryption: M = C^d mod n ---");
        long decrypted = modPow(cipher, d, n);
        System.out.println("Decrypted: " + decrypted);

        out.println("Public Key: (e=" + e + ", n=" + n + ")");
        out.println("Private Key: (d=" + d + ", n=" + n + ")");
        out.println("Message: " + msg);
        out.println("Encrypted: " + cipher);
        out.println("Decrypted: " + decrypted);
        out.println("Verified: " + (msg == decrypted));

        s.close(); ss.close();
    }
}
