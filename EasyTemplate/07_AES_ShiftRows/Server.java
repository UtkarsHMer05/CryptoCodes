// 7. AES ShiftRows - Server | Input: "00112233445566778899AABBCCDDEEFF"
import java.io.*;
import java.net.*;
public class Server {
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        String hex = d[0];
        // Parse into 4x4 matrix (column-major: byte[i] -> matrix[i%4][i/4])
        int[][] m = new int[4][4];
        for (int i=0; i<16; i++) m[i%4][i/4] = Integer.parseInt(hex.substring(i*2,i*2+2),16);
        out.println("Input Matrix:");
        for (int r=0;r<4;r++){StringBuilder sb=new StringBuilder("  ");for(int c=0;c<4;c++)sb.append(String.format("%02X ",m[r][c]));out.println(sb);}
        // ShiftRows: row r shifted left by r
        int[][] s = new int[4][4];
        for (int r=0; r<4; r++)
            for (int c=0; c<4; c++) s[r][c] = m[r][(c+r)%4];
        out.println("After ShiftRows (row i shifted left by i):");
        for (int r=0;r<4;r++){StringBuilder sb=new StringBuilder("  ");for(int c=0;c<4;c++)sb.append(String.format("%02X ",s[r][c]));out.println(sb);}
        StringBuilder res = new StringBuilder();
        for (int c=0;c<4;c++) for (int r=0;r<4;r++) res.append(String.format("%02X",s[r][c]));
        out.println("Output: " + res);
        out.println("ShiftRows: Provides diffusion across columns");
    }
    // ====================
    public static void main(String[] a) throws Exception {
        ServerSocket ss = new ServerSocket(3001); System.out.println("Server on 3001");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        String[] d = in.readLine().split(",");
        solve(d, out);
        s.close(); ss.close();
    }
}
