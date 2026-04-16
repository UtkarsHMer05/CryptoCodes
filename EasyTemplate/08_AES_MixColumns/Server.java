// 8. AES MixColumns - Server | Input: "00112233445566778899AABBCCDDEEFF"
import java.io.*;
import java.net.*;
public class Server {
    // Galois Field multiply
    static int gmul(int a, int b) {
        int r=0; for(int i=0;i<8;i++){if((b&1)!=0)r^=a;boolean hi=(a&0x80)!=0;a=(a<<1)&0xFF;if(hi)a^=0x1B;b>>=1;} return r;
    }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        String hex = d[0];
        int[][] m = new int[4][4]; // column-major
        for (int i=0; i<16; i++) m[i%4][i/4] = Integer.parseInt(hex.substring(i*2,i*2+2),16);
        // MixColumns: multiply each column by fixed matrix {2,3,1,1},{1,2,3,1},{1,1,2,3},{3,1,1,2}
        int[][] r = new int[4][4];
        for (int c=0; c<4; c++) {
            r[0][c]=gmul(2,m[0][c])^gmul(3,m[1][c])^m[2][c]^m[3][c];
            r[1][c]=m[0][c]^gmul(2,m[1][c])^gmul(3,m[2][c])^m[3][c];
            r[2][c]=m[0][c]^m[1][c]^gmul(2,m[2][c])^gmul(3,m[3][c]);
            r[3][c]=gmul(3,m[0][c])^m[1][c]^m[2][c]^gmul(2,m[3][c]);
            out.println(String.format("  Col%d: %02X%02X%02X%02X -> %02X%02X%02X%02X",c,m[0][c],m[1][c],m[2][c],m[3][c],r[0][c],r[1][c],r[2][c],r[3][c]));
        }
        StringBuilder sb = new StringBuilder();
        for(int c=0;c<4;c++) for(int row=0;row<4;row++) sb.append(String.format("%02X",r[row][c]));
        out.println("Input:  " + hex);
        out.println("Output: " + sb);
        out.println("MixColumns: GF(2^8) multiply, each byte affects all 4 in column");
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
