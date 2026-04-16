// Lab 2a: DES Key Generation - Server
// Shows how 64-bit key -> 16 round keys (48-bit each)
import java.io.*;
import java.net.*;

public class DESKeyGenServer {
    // PC-1: 64-bit key -> 56-bit (remove parity bits)
    static int[] PC1 = {57,49,41,33,25,17,9,1,58,50,42,34,26,18,
        10,2,59,51,43,35,27,19,11,3,60,52,44,36,
        63,55,47,39,31,23,15,7,62,54,46,38,30,22,
        14,6,61,53,45,37,29,21,13,5,28,20,12,4};

    // PC-2: 56-bit -> 48-bit round key
    static int[] PC2 = {14,17,11,24,1,5,3,28,15,6,21,10,
        23,19,12,4,26,8,16,7,27,20,13,2,
        41,52,31,37,47,55,30,40,51,45,33,48,
        44,49,39,56,34,53,46,42,50,36,29,32};

    // Left shifts per round
    static int[] SHIFTS = {1,1,2,2,2,2,2,2,1,2,2,2,2,2,2,1};

    // Convert hex string to binary string
    static String hexToBin(String hex) {
        StringBuilder sb = new StringBuilder();
        for (char c : hex.toCharArray()) {
            String bin = Integer.toBinaryString(Integer.parseInt("" + c, 16));
            sb.append(String.format("%4s", bin).replace(' ', '0'));
        }
        return sb.toString();
    }

    // Apply permutation table
    static String permute(String input, int[] table) {
        StringBuilder sb = new StringBuilder();
        for (int pos : table) sb.append(input.charAt(pos - 1));
        return sb.toString();
    }

    // Left circular shift
    static String leftShift(String bits, int n) {
        return bits.substring(n) + bits.substring(0, n);
    }

    // Generate 16 round keys
    static String[] generateKeys(String key64) {
        String key56 = permute(key64, PC1);
        System.out.println("After PC-1 (56-bit): " + key56);

        String C = key56.substring(0, 28);
        String D = key56.substring(28);
        String[] roundKeys = new String[16];

        for (int i = 0; i < 16; i++) {
            C = leftShift(C, SHIFTS[i]);
            D = leftShift(D, SHIFTS[i]);
            String CD = C + D;
            roundKeys[i] = permute(CD, PC2);
            System.out.println("Round " + (i+1) + " Key (48-bit): " + roundKeys[i]);
        }
        return roundKeys;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("DES Key Generation Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String keyHex = in.readLine(); // 16 hex chars = 64 bits
        System.out.println("Received Key (hex): " + keyHex);
        String keyBin = hexToBin(keyHex);
        System.out.println("Key (binary): " + keyBin);

        System.out.println("\n--- Generating 16 Round Keys ---");
        String[] keys = generateKeys(keyBin);

        out.println("Generated 16 round keys from key: " + keyHex);
        for (int i = 0; i < 16; i++)
            out.println("Round " + (i+1) + ": " + keys[i]);
        out.println("Feistel: Uses same keys in reverse order for decryption");

        s.close(); ss.close();
    }
}
