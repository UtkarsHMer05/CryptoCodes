// Lab 5a: Diffie-Hellman Key Exchange - Client (Alice)
import java.io.*;
import java.net.*;

public class DHClient {
    static long modPow(long base, long exp, long mod) {
        long result = 1; base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = (result * base) % mod;
            exp >>= 1; base = (base * base) % mod;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        // Public parameters
        long p = 23; // prime
        long g = 5;  // generator
        long a = 6;  // Alice's private key

        // A = g^a mod p
        long A = modPow(g, a, p);
        System.out.println("Alice's private a=" + a + " public A=g^a mod p=" + A);
        System.out.println("Public params: p=" + p + " g=" + g);

        // Send p, g, A to Bob
        out.println(p);
        out.println(g);
        out.println(A);

        // Receive B from Bob
        long B = Long.parseLong(in.readLine());
        System.out.println("Received Bob's public B=" + B);

        // Shared secret = B^a mod p
        long sharedSecret = modPow(B, a, p);
        System.out.println("Alice's Shared Secret = B^a mod p = " + sharedSecret);
        System.out.println("Server says: " + in.readLine());

        // Encrypt a message using shared secret
        String msg = "HELLO";
        StringBuilder encrypted = new StringBuilder();
        for (int i = 0; i < msg.length(); i++)
            encrypted.append((char)(msg.charAt(i) ^ (char)(sharedSecret % 256)));
        System.out.println("Sending encrypted: " + encrypted);
        out.println(encrypted);

        System.out.println("Server: " + in.readLine());
        s.close();
    }
}
