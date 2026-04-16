// Lab 5b: Diffie-Hellman MITM Attack
// Run order: 1) DHMITMBob  2) DHMITMAttacker  3) DHMITMAlice
// Alice(3002) -> Attacker(3001 & connects to 3002) -> Bob(3002)

// ===== BOB (Server) - Run FIRST on port 3002 =====
import java.io.*;
import java.net.*;

public class DHMITMBob {
    static long modPow(long base, long exp, long mod) {
        long result = 1; base %= mod;
        while (exp > 0) {
            if ((exp & 1) == 1) result = (result * base) % mod;
            exp >>= 1; base = (base * base) % mod;
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3002);
        System.out.println("Bob listening on port 3002...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        long p = Long.parseLong(in.readLine());
        long g = Long.parseLong(in.readLine());
        long Aprime = Long.parseLong(in.readLine()); // Actually attacker's value!

        long b = 13;
        long B = modPow(g, b, p);
        System.out.println("Bob: p=" + p + " g=" + g + " b=" + b + " B=" + B);
        System.out.println("Bob thinks Alice's public = " + Aprime);

        long sharedBob = modPow(Aprime, b, p);
        System.out.println("Bob's shared secret (with attacker!) = " + sharedBob);

        out.println(B);

        // Bob receives and decrypts message
        String encMsg = in.readLine();
        StringBuilder dec = new StringBuilder();
        for (int i = 0; i < encMsg.length(); i++)
            dec.append((char)(encMsg.charAt(i) ^ (char)(sharedBob % 256)));
        System.out.println("Bob decrypted: " + dec);

        s.close(); ss.close();
    }
}
