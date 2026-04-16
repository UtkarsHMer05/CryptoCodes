// Lab 5a: Diffie-Hellman Key Exchange - Server (Bob)
import java.io.*;
import java.net.*;

public class DHServer {
    // Manual modular exponentiation
    static long modPow(long base, long exp, long mod) {
        long result = 1;
        base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = (result * base) % mod;
            exp >>= 1;
            base = (base * base) % mod;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("DH Server (Bob) on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        // Step 1: Receive public params p, g and Alice's public value A
        long p = Long.parseLong(in.readLine()); // prime
        long g = Long.parseLong(in.readLine()); // generator
        long A = Long.parseLong(in.readLine()); // Alice's public = g^a mod p

        System.out.println("Received: p=" + p + " g=" + g + " A=" + A);

        // Step 2: Bob picks private key b
        long b = 13; // Bob's private key
        System.out.println("Bob's private key b = " + b);

        // Step 3: B = g^b mod p (Bob's public value)
        long B = modPow(g, b, p);
        System.out.println("Bob's public value B = g^b mod p = " + B);

        // Step 4: Shared secret = A^b mod p
        long sharedSecret = modPow(A, b, p);
        System.out.println("Shared Secret = A^b mod p = " + sharedSecret);

        // Send B back to Alice
        out.println(String.valueOf(B));
        out.println("Shared Secret computed: " + sharedSecret);

        // Simple encrypted message using shared secret as key (XOR)
        String msg = in.readLine();
        System.out.println("Received encrypted msg: " + msg);
        StringBuilder decrypted = new StringBuilder();
        for (int i = 0; i < msg.length(); i++)
            decrypted.append((char)(msg.charAt(i) ^ (char)(sharedSecret % 256)));
        System.out.println("Decrypted message: " + decrypted);
        out.println("Decrypted: " + decrypted);

        s.close(); ss.close();
    }
}
