// Lab 3c: AES MixColumns - Server
// MixColumns: Matrix multiplication in GF(2^8) on each column
import java.io.*;
import java.net.*;

public class AESMixColServer {
    // Multiply in GF(2^8) with irreducible polynomial x^8 + x^4 + x^3 + x + 1
    static int gmul(int a, int b) {
        int result = 0;
        for (int i = 0; i < 8; i++) {
            if ((b & 1) != 0) result ^= a;
            boolean hiBit = (a & 0x80) != 0;
            a <<= 1;
            if (hiBit) a ^= 0x1B; // reduction
            a &= 0xFF;
            b >>= 1;
        }
        return result;
    }

    // MixColumns fixed matrix: {{2,3,1,1},{1,2,3,1},{1,1,2,3},{3,1,1,2}}
    static int[][] mixColumns(int[][] state) {
        int[][] mix = {{2,3,1,1},{1,2,3,1},{1,1,2,3},{3,1,1,2}};
        int[][] result = new int[4][4];

        for (int c = 0; c < 4; c++) {
            System.out.println("  Column " + c + ":");
            for (int r = 0; r < 4; r++) {
                result[r][c] = gmul(mix[r][0], state[0][c]) ^ gmul(mix[r][1], state[1][c])
                             ^ gmul(mix[r][2], state[2][c]) ^ gmul(mix[r][3], state[3][c]);
                System.out.printf("    %X*%02X ^ %X*%02X ^ %X*%02X ^ %X*%02X = %02X%n",
                    mix[r][0], state[0][c], mix[r][1], state[1][c],
                    mix[r][2], state[2][c], mix[r][3], state[3][c], result[r][c]);
            }
        }
        return result;
    }

    static void printMatrix(String label, int[][] m) {
        System.out.println(label);
        for (int r = 0; r < 4; r++) {
            System.out.print("  ");
            for (int c = 0; c < 4; c++) System.out.printf("%02X ", m[r][c]);
            System.out.println();
        }
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("AES MixColumns Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String hexInput = in.readLine();
        // Parse into 4x4 matrix (column-major)
        int[][] state = new int[4][4];
        for (int i = 0; i < 16; i++)
            state[i % 4][i / 4] = Integer.parseInt(hexInput.substring(i*2, i*2+2), 16);

        printMatrix("Input:", state);
        System.out.println("\n--- MixColumns ---");
        int[][] result = mixColumns(state);
        printMatrix("\nAfter MixColumns:", result);

        // Convert back to hex
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < 4; c++)
            for (int r = 0; r < 4; r++) sb.append(String.format("%02X", result[r][c]));

        out.println("Input:  " + hexInput);
        out.println("Output: " + sb);
        out.println("MixColumns provides diffusion - each byte affects all 4 bytes in column");

        s.close(); ss.close();
    }
}
