// Lab 3b: AES ShiftRows - Server
// ShiftRows: Cyclically shift rows of the 4x4 state matrix
import java.io.*;
import java.net.*;

public class AESShiftRowsServer {
    // State is stored column-wise: state[col][row]
    // Row 0: no shift, Row 1: shift left 1, Row 2: shift left 2, Row 3: shift left 3

    static int[][] toMatrix(int[] state) {
        int[][] m = new int[4][4];
        for (int i = 0; i < 16; i++)
            m[i % 4][i / 4] = state[i]; // column-major
        return m;
    }

    static int[] toArray(int[][] m) {
        int[] arr = new int[16];
        for (int i = 0; i < 16; i++)
            arr[i] = m[i % 4][i / 4];
        return arr;
    }

    static void printMatrix(String label, int[][] m) {
        System.out.println(label);
        for (int r = 0; r < 4; r++) {
            System.out.print("  ");
            for (int c = 0; c < 4; c++)
                System.out.printf("%02X ", m[r][c]);
            System.out.println();
        }
    }

    static int[][] shiftRows(int[][] m) {
        int[][] result = new int[4][4];
        for (int r = 0; r < 4; r++) {
            System.out.print("  Row " + r + ": shift left by " + r + " -> ");
            for (int c = 0; c < 4; c++) {
                result[r][c] = m[r][(c + r) % 4];
                System.out.printf("%02X ", result[r][c]);
            }
            System.out.println();
        }
        return result;
    }

    static String stateToHex(int[] state) {
        StringBuilder sb = new StringBuilder();
        for (int b : state) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("AES ShiftRows Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String hexInput = in.readLine();
        int[] state = new int[16];
        for (int i = 0; i < 16; i++)
            state[i] = Integer.parseInt(hexInput.substring(i*2, i*2+2), 16);

        int[][] matrix = toMatrix(state);
        printMatrix("Input Matrix:", matrix);

        System.out.println("\n--- ShiftRows ---");
        int[][] shifted = shiftRows(matrix);
        printMatrix("\nAfter ShiftRows:", shifted);

        int[] result = toArray(shifted);
        out.println("Input:  " + stateToHex(state));
        out.println("Output: " + stateToHex(result));
        out.println("ShiftRows provides diffusion across columns");

        s.close(); ss.close();
    }
}
