// 4. DES Key Generation - Server | Input: "133457799BBCDFF1"
import java.io.*;
import java.net.*;
public class Server {
    static int[] PC1={57,49,41,33,25,17,9,1,58,50,42,34,26,18,10,2,59,51,43,35,27,19,11,3,60,52,44,36,63,55,47,39,31,23,15,7,62,54,46,38,30,22,14,6,61,53,45,37,29,21,13,5,28,20,12,4};
    static int[] PC2={14,17,11,24,1,5,3,28,15,6,21,10,23,19,12,4,26,8,16,7,27,20,13,2,41,52,31,37,47,55,30,40,51,45,33,48,44,49,39,56,34,53,46,42,50,36,29,32};
    static int[] SHIFTS={1,1,2,2,2,2,2,2,1,2,2,2,2,2,2,1};
    static String hexToBin(String h) { StringBuilder sb=new StringBuilder(); for(char c:h.toCharArray()) sb.append(String.format("%4s",Integer.toBinaryString(Integer.parseInt(""+c,16))).replace(' ','0')); return sb.toString(); }
    static String perm(String in,int[] t) { StringBuilder sb=new StringBuilder(); for(int p:t) sb.append(in.charAt(p-1)); return sb.toString(); }
    static String lshift(String b,int n) { return b.substring(n)+b.substring(0,n); }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        String keyBin = hexToBin(d[0]);
        String k56 = perm(keyBin, PC1);
        String C = k56.substring(0,28), D = k56.substring(28);
        out.println("Key: " + d[0] + " (64-bit)");
        out.println("After PC-1: " + k56 + " (56-bit)");
        for (int i=0; i<16; i++) {
            C = lshift(C, SHIFTS[i]); D = lshift(D, SHIFTS[i]);
            String rk = perm(C+D, PC2);
            out.println("Round "+(i+1)+" Key: "+rk+" (48-bit)");
        }
        out.println("Feistel: Same keys in reverse for decryption");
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
