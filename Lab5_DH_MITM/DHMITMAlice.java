// Lab 5b: MITM - Alice (Client) - Run THIRD
// Connects to attacker on port 3001 (thinks it's Bob)
import java.io.*;
import java.net.*;

public class DHMITMAlice {
    static long modPow(long base, long exp, long mod) {
        long result = 1; base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = (result * base) % mod;
            exp >>= 1; base = (base * base) % mod;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        Socket s = new Socket("localhost", 3001); // Connects to attacker!
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

        long p = 23, g = 5, a = 6;
        long A = modPow(g, a, p);
        System.out.println("Alice: p=" + p + " g=" + g + " a=" + a + " A=" + A);

        out.println(p);
        out.println(g);
        out.println(A);

        // Receive "B" (actually attacker's E)
        long Bprime = Long.parseLong(in.readLine());
        System.out.println("Alice received public = " + Bprime + " (thinks it's Bob)");

        long sharedAlice = modPow(Bprime, a, p);
        System.out.println("Alice's shared secret (with attacker!) = " + sharedAlice);

        // Send encrypted message
        String msg = "HELLO";
        StringBuilder enc = new StringBuilder();
        for (int i = 0; i < msg.length(); i++)
            enc.append((char)(msg.charAt(i) ^ (char)(sharedAlice % 256)));
        out.println(enc);
        System.out.println("Alice sent encrypted: " + msg);

        s.close();
    }
}
