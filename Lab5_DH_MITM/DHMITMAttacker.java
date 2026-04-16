// Lab 5b: MITM Attacker - Sits between Alice and Bob
// Run SECOND: listens on 3001 (for Alice), connects to 3002 (Bob)
import java.io.*;
import java.net.*;

public class DHMITMAttacker {
    static long modPow(long base, long exp, long mod) {
        long result = 1; base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = (result * base) % mod;
            exp >>= 1; base = (base * base) % mod;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        // Listen for Alice on port 3001
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("ATTACKER listening on port 3001 for Alice...");
        Socket alice = ss.accept();
        BufferedReader fromAlice = new BufferedReader(new InputStreamReader(alice.getInputStream()));
        PrintWriter toAlice = new PrintWriter(alice.getOutputStream(), true);

        // Read Alice's p, g, A
        long p = Long.parseLong(fromAlice.readLine());
        long g = Long.parseLong(fromAlice.readLine());
        long A = Long.parseLong(fromAlice.readLine());
        System.out.println("Intercepted from Alice: p=" + p + " g=" + g + " A=" + A);

        // Attacker picks own private key
        long e = 9; // attacker's private key
        long E = modPow(g, e, p); // attacker's public value
        System.out.println("Attacker's private=" + e + " public E=" + E);

        // Connect to Bob on 3002, send p, g, E (instead of A)
        Socket bob = new Socket("localhost", 3002);
        PrintWriter toBob = new PrintWriter(bob.getOutputStream(), true);
        BufferedReader fromBob = new BufferedReader(new InputStreamReader(bob.getInputStream()));

        toBob.println(p);
        toBob.println(g);
        toBob.println(E); // Send attacker's public to Bob!
        System.out.println("Sent to Bob: E=" + E + " (instead of A=" + A + ")");

        // Receive B from Bob
        long B = Long.parseLong(fromBob.readLine());
        System.out.println("Received from Bob: B=" + B);

        // Send E to Alice (instead of B)
        toAlice.println(E);
        System.out.println("Sent to Alice: E=" + E + " (instead of B=" + B + ")");

        // Compute shared secrets
        long secretWithAlice = modPow(A, e, p); // attacker-Alice shared
        long secretWithBob = modPow(B, e, p);   // attacker-Bob shared
        System.out.println("Shared with Alice = " + secretWithAlice);
        System.out.println("Shared with Bob = " + secretWithBob);

        // Intercept Alice's message, decrypt, modify, re-encrypt for Bob
        String encFromAlice = fromAlice.readLine();
        StringBuilder decrypted = new StringBuilder();
        for (int i = 0; i < encFromAlice.length(); i++)
            decrypted.append((char)(encFromAlice.charAt(i) ^ (char)(secretWithAlice % 256)));
        System.out.println("Decrypted Alice's message: " + decrypted);

        // Modify and re-encrypt for Bob
        String modified = "HACKED";
        StringBuilder reEncrypted = new StringBuilder();
        for (int i = 0; i < modified.length(); i++)
            reEncrypted.append((char)(modified.charAt(i) ^ (char)(secretWithBob % 256)));
        toBob.println(reEncrypted);
        System.out.println("Sent modified message to Bob: " + modified);

        System.out.println("\nCountermeasure: Use digital signatures or certificates to authenticate public keys!");

        alice.close(); bob.close(); ss.close();
    }
}
