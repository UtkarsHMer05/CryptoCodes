// Lab 2b: DES Full Encryption/Decryption - Server
// Implements: IP, 16 Feistel rounds (Expansion, XOR, S-Box, P-Box), FP
import java.io.*;
import java.net.*;

public class DESServer {

    // =====================================================================
    // PART 1: PERMUTATION TABLES (Standard DES constants - just memorize names)
    // =====================================================================

    // --- Initial Permutation (IP) ---
    // Applied ONCE at the start on the 64-bit plaintext block
    // Rearranges bit positions (bit 58 goes to position 1, bit 50 to position 2, etc.)
    static int[] IP = {58,50,42,34,26,18,10,2,60,52,44,36,28,20,12,4,
        62,54,46,38,30,22,14,6,64,56,48,40,32,24,16,8,
        57,49,41,33,25,17,9,1,59,51,43,35,27,19,11,3,
        61,53,45,37,29,21,13,5,63,55,47,39,31,23,15,7};

    // --- Final Permutation (FP / IP-inverse) ---
    // Applied ONCE at the end after all 16 rounds; reverses the IP
    static int[] FP = {40,8,48,16,56,24,64,32,39,7,47,15,55,23,63,31,
        38,6,46,14,54,22,62,30,37,5,45,13,53,21,61,29,
        36,4,44,12,52,20,60,28,35,3,43,11,51,19,59,27,
        34,2,42,10,50,18,58,26,33,1,41,9,49,17,57,25};

    // --- Expansion Permutation (E / E-Box) ---
    // Used INSIDE the Feistel function: expands 32-bit R half to 48 bits
    // so it can be XORed with the 48-bit round key
    static int[] E = {32,1,2,3,4,5,4,5,6,7,8,9,8,9,10,11,12,13,
        12,13,14,15,16,17,16,17,18,19,20,21,20,21,22,23,24,25,
        24,25,26,27,28,29,28,29,30,31,32,1};

    // --- P-Box Permutation (Straight Permutation) ---
    // Used INSIDE the Feistel function: applied AFTER S-Box substitution
    // Permutes the 32-bit S-Box output to provide diffusion
    static int[] P = {16,7,20,21,29,12,28,17,1,15,23,26,5,18,31,10,
        2,8,24,14,32,27,3,9,19,13,30,6,22,11,4,25};

    // =====================================================================
    // PART 2: KEY SCHEDULE TABLES (Used for generating 16 round keys)
    // =====================================================================

    // --- Permuted Choice 1 (PC-1) ---
    // Selects 56 bits from the 64-bit key (drops every 8th parity bit)
    // Output: 56-bit key split into C0 (28 bits) and D0 (28 bits)
    static int[] PC1 = {57,49,41,33,25,17,9,1,58,50,42,34,26,18,
        10,2,59,51,43,35,27,19,11,3,60,52,44,36,
        63,55,47,39,31,23,15,7,62,54,46,38,30,22,
        14,6,61,53,45,37,29,21,13,5,28,20,12,4};

    // --- Permuted Choice 2 (PC-2) ---
    // Selects 48 bits from the 56-bit (C+D) to form each round key
    static int[] PC2 = {14,17,11,24,1,5,3,28,15,6,21,10,
        23,19,12,4,26,8,16,7,27,20,13,2,
        41,52,31,37,47,55,30,40,51,45,33,48,
        44,49,39,56,34,53,46,42,50,36,29,32};

    // --- Left Shift Schedule ---
    // Number of left circular shifts for C and D in each round (1 or 2)
    // Rounds 1, 2, 9, 16 → shift by 1; all others → shift by 2
    static int[] SHIFTS = {1,1,2,2,2,2,2,2,1,2,2,2,2,2,2,1};

    // =====================================================================
    // PART 3: S-BOXES (Substitution Boxes - the ONLY non-linear part of DES)
    // =====================================================================
    // 8 S-Boxes, each: 4 rows x 16 columns
    // Input: 6 bits → row = bit1+bit6 (0-3), col = bits 2-5 (0-15)
    // Output: 4 bits (lookup value from table)
    // This is what provides CONFUSION in DES (Shannon's principle)
    static int[][][] SBOX = {
        {{14,4,13,1,2,15,11,8,3,10,6,12,5,9,0,7},{0,15,7,4,14,2,13,1,10,6,12,11,9,5,3,8},{4,1,14,8,13,6,2,11,15,12,9,7,3,10,5,0},{15,12,8,2,4,9,1,7,5,11,3,14,10,0,6,13}},
        {{15,1,8,14,6,11,3,4,9,7,2,13,12,0,5,10},{3,13,4,7,15,2,8,14,12,0,1,10,6,9,11,5},{0,14,7,11,10,4,13,1,5,8,12,6,9,3,2,15},{13,8,10,1,3,15,4,2,11,6,7,12,0,5,14,9}},
        {{10,0,9,14,6,3,15,5,1,13,12,7,11,4,2,8},{13,7,0,9,3,4,6,10,2,8,5,14,12,11,15,1},{13,6,4,9,8,15,3,0,11,1,2,12,5,10,14,7},{1,10,13,0,6,9,8,7,4,15,14,3,11,5,2,12}},
        {{7,13,14,3,0,6,9,10,1,2,8,5,11,12,4,15},{13,8,11,5,6,15,0,3,4,7,2,12,1,10,14,9},{10,6,9,0,12,11,7,13,15,1,3,14,5,2,8,4},{3,15,0,6,10,1,13,8,9,4,5,11,12,7,2,14}},
        {{2,12,4,1,7,10,11,6,8,5,3,15,13,0,14,9},{14,11,2,12,4,7,13,1,5,0,15,10,3,9,8,6},{4,2,1,11,10,13,7,8,15,9,12,5,6,3,0,14},{11,8,12,7,1,14,2,13,6,15,0,9,10,4,5,3}},
        {{12,1,10,15,9,2,6,8,0,13,3,4,14,7,5,11},{10,15,4,2,7,12,9,5,6,1,13,14,0,11,3,8},{9,14,15,5,2,8,12,3,7,0,4,10,1,13,11,6},{4,3,2,12,9,5,15,10,11,14,1,7,6,0,8,13}},
        {{4,11,2,14,15,0,8,13,3,12,9,7,5,10,6,1},{13,0,11,7,4,9,1,10,14,3,5,12,2,15,8,6},{1,4,11,13,12,3,7,14,10,15,6,8,0,5,9,2},{6,11,13,8,1,4,10,7,9,5,0,15,14,2,3,12}},
        {{13,2,8,4,6,15,11,1,10,9,3,14,5,0,12,7},{1,15,13,8,10,3,7,4,12,5,6,2,0,14,9,11},{7,11,4,1,9,12,14,2,0,6,10,13,15,3,5,8},{2,1,14,7,4,10,8,13,15,12,9,0,3,5,6,11}}
    };

    // =====================================================================
    // PART 4: UTILITY / HELPER FUNCTIONS
    // =====================================================================

    // --- Hex to Binary conversion ---
    // Converts each hex character to 4-bit binary string
    static String hexToBin(String hex) {
        StringBuilder sb = new StringBuilder();
        for (char c : hex.toCharArray())
            sb.append(String.format("%4s", Integer.toBinaryString(Integer.parseInt(""+c, 16))).replace(' ', '0'));
        return sb.toString();
    }

    // --- Binary to Hex conversion ---
    // Converts every 4 binary digits to one hex character
    static String binToHex(String bin) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bin.length(); i += 4)
            sb.append(Integer.toHexString(Integer.parseInt(bin.substring(i, i+4), 2)));
        return sb.toString().toUpperCase();
    }

    // --- General Permutation function ---
    // Rearranges bits of 'in' according to positions in 'table'
    // Used by IP, FP, E, P, PC1, PC2 — all permutations use this
    static String permute(String in, int[] table) {
        StringBuilder sb = new StringBuilder();
        for (int p : table) sb.append(in.charAt(p-1));
        return sb.toString();
    }

    // --- XOR of two binary strings (same length) ---
    static String xor(String a, String b) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length(); i++) sb.append(a.charAt(i) == b.charAt(i) ? '0' : '1');
        return sb.toString();
    }

    // --- Left Circular Shift ---
    // Used in key generation to rotate C and D halves
    static String leftShift(String bits, int n) {
        return bits.substring(n) + bits.substring(0, n);
    }

    // =====================================================================
    // PART 5: KEY GENERATION (Key Schedule - generates 16 round keys)
    // =====================================================================
    // Input:  64-bit key (binary string)
    // Step 1: Apply PC-1 → 56-bit key (parity bits dropped)
    // Step 2: Split into C0 (28 bits) and D0 (28 bits)
    // Step 3: For each round i (1-16):
    //           - Left-shift C and D by SHIFTS[i] positions
    //           - Apply PC-2 on (C + D) → 48-bit round key Ki
    // Output: 16 round keys, each 48 bits
    static String[] genKeys(String key) {
        String k56 = permute(key, PC1);         // Step 1: PC-1 → 56 bits
        String C = k56.substring(0, 28), D = k56.substring(28); // Step 2: Split
        String[] keys = new String[16];
        for (int i = 0; i < 16; i++) {          // Step 3: 16 rounds
            C = leftShift(C, SHIFTS[i]);         //   Rotate C left
            D = leftShift(D, SHIFTS[i]);         //   Rotate D left
            keys[i] = permute(C + D, PC2);       //   PC-2 → 48-bit key
        }
        return keys;
    }

    // =====================================================================
    // PART 6: FEISTEL FUNCTION f(R, K) — the heart of each DES round
    // =====================================================================
    // Input:  R = 32-bit right half, K = 48-bit round key
    // Step 1: EXPANSION — E-box expands R from 32 → 48 bits
    // Step 2: XOR — expanded R ⊕ round key K (both 48 bits)
    // Step 3: S-BOX SUBSTITUTION — split 48 bits into 8 blocks of 6 bits
    //         each block → S-Box lookup → 4-bit output (48 → 32 bits)
    //         Row = bit1 & bit6, Col = bits 2-5
    // Step 4: P-BOX PERMUTATION — permute 32-bit S-Box output using P table
    // Output: 32-bit value
    static String feistel(String R, String K) {
        // Step 1: Expansion (32 → 48 bits)
        String expanded = permute(R, E);

        // Step 2: XOR with round key (48 ⊕ 48)
        String xored = xor(expanded, K);

        // Step 3: S-Box substitution (48 → 32 bits)
        StringBuilder sboxOut = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            String block = xored.substring(i*6, i*6+6);   // 6-bit block
            int row = Integer.parseInt("" + block.charAt(0) + block.charAt(5), 2); // row = bit1+bit6
            int col = Integer.parseInt(block.substring(1, 5), 2);                   // col = bits 2-5
            sboxOut.append(String.format("%4s", Integer.toBinaryString(SBOX[i][row][col])).replace(' ', '0'));
        }

        // Step 4: P-Box permutation (32 → 32 bits, rearranged)
        return permute(sboxOut.toString(), P);
    }

    // =====================================================================
    // PART 7: DES ROUND PROCESSING (16 Feistel Rounds + IP + FP)
    // =====================================================================
    // This is the MAIN DES algorithm:
    // Step 1: Generate 16 round keys from the key
    // Step 2: Apply Initial Permutation (IP) on 64-bit input
    // Step 3: Split into L0 (32 bits) and R0 (32 bits)
    // Step 4: 16 Feistel Rounds:
    //           Li = R(i-1)
    //           Ri = L(i-1) ⊕ f(R(i-1), Ki)
    //         For DECRYPTION: same process but keys used in REVERSE order (K16 first)
    // Step 5: After round 16, SWAP halves → combine as R16 + L16
    // Step 6: Apply Final Permutation (FP) → 64-bit ciphertext
    static String desProcess(String plainBin, String keyBin, boolean encrypt) {
        // Step 1: Key Generation
        String[] keys = genKeys(keyBin);

        // Step 2: Initial Permutation (IP)
        String ip = permute(plainBin, IP);

        // Step 3: Split into L and R halves (32 bits each)
        String L = ip.substring(0, 32), R = ip.substring(32);
        System.out.println("After IP -> L0: " + binToHex(L) + " R0: " + binToHex(R));

        // Step 4: 16 Feistel Rounds
        for (int i = 0; i < 16; i++) {
            int ki = encrypt ? i : 15 - i;              // Decrypt = reverse key order
            String newR = xor(L, feistel(R, keys[ki])); // Ri = Li-1 ⊕ f(Ri-1, Ki)
            L = R;                                       // Li = Ri-1
            R = newR;
            System.out.println("Round " + (i+1) + " -> L: " + binToHex(L) + " R: " + binToHex(R));
        }

        // Step 5 & 6: Swap halves (R16 + L16) and apply Final Permutation (FP)
        return permute(R + L, FP);
    }

    // =====================================================================
    // PART 8: SERVER MAIN — Socket communication + Encrypt/Decrypt
    // =====================================================================
    public static void main(String[] args) throws Exception {
        // --- Setup TCP Server ---
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("DES Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        // --- Receive plaintext and key from client (hex format) ---
        String ptHex = in.readLine();  // 16 hex chars = 64 bits
        String keyHex = in.readLine(); // 16 hex chars = 64 bits
        System.out.println("Plaintext: " + ptHex + " | Key: " + keyHex);

        // --- Convert hex to binary ---
        String ptBin = hexToBin(ptHex), keyBin = hexToBin(keyHex);

        // --- ENCRYPTION: plaintext → ciphertext ---
        System.out.println("\n=== ENCRYPTION ===");
        String cipherBin = desProcess(ptBin, keyBin, true);
        String cipherHex = binToHex(cipherBin);
        System.out.println("Ciphertext: " + cipherHex);

        // --- DECRYPTION: ciphertext → plaintext (same algo, keys reversed) ---
        System.out.println("\n=== DECRYPTION ===");
        String decBin = desProcess(cipherBin, keyBin, false);
        String decHex = binToHex(decBin);
        System.out.println("Decrypted: " + decHex);

        // --- Send results back to client ---
        out.println("Ciphertext: " + cipherHex);
        out.println("Decrypted: " + decHex);
        out.println("Verified: " + ptHex.equalsIgnoreCase(decHex));
        out.println("Feistel: Same algorithm for enc/dec, keys in reverse order");

        s.close(); ss.close();
    }
}
