// 2. Playfair Cipher - Server | Input: "HELLO,MONARCHY"
import java.io.*;
import java.net.*;
public class Server {
    static char[][] matrix = new char[5][5];
    static void buildMatrix(String key) {
        boolean[] used = new boolean[26]; used['J'-'A'] = true;
        StringBuilder sb = new StringBuilder();
        for (char c : (key + "ABCDEFGHIKLMNOPQRSTUVWXYZ").toCharArray())
            if (Character.isLetter(c) && !used[c-'A']) { sb.append(c); used[c-'A'] = true; }
        for (int i = 0; i < 25; i++) matrix[i/5][i%5] = sb.charAt(i);
    }
    static int[] find(char c) {
        if (c=='J') c='I';
        for (int i=0;i<5;i++) for (int j=0;j<5;j++) if (matrix[i][j]==c) return new int[]{i,j};
        return null;
    }
    static String prepare(String t) {
        t = t.replaceAll("[^A-Z]","").replace('J','I');
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<t.length();i++) { sb.append(t.charAt(i)); if (i+1<t.length()&&t.charAt(i)==t.charAt(i+1)) sb.append('X'); }
        if (sb.length()%2!=0) sb.append('X');
        return sb.toString();
    }
    static String cipher(String text, int dir) {
        text = prepare(text);
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<text.length();i+=2) {
            int[] a=find(text.charAt(i)), b=find(text.charAt(i+1));
            if (a[0]==b[0]) { sb.append(matrix[a[0]][(a[1]+dir+5)%5]); sb.append(matrix[b[0]][(b[1]+dir+5)%5]); }
            else if (a[1]==b[1]) { sb.append(matrix[(a[0]+dir+5)%5][a[1]]); sb.append(matrix[(b[0]+dir+5)%5][b[1]]); }
            else { sb.append(matrix[a[0]][b[1]]); sb.append(matrix[b[0]][a[1]]); }
        }
        return sb.toString();
    }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        String text = d[0].toUpperCase(), key = d[1].toUpperCase();
        buildMatrix(key);
        out.println("Matrix Key: " + key);
        for (char[] row : matrix) { StringBuilder r = new StringBuilder(); for (char c:row) r.append(c+" "); out.println("  "+r); }
        String enc = cipher(text, 1);
        String dec = cipher(enc, -1);
        out.println("Plain:   " + text + " -> Digraphs: " + prepare(text.replaceAll("[^A-Z]","").replace('J','I')));
        out.println("Encrypt: " + enc);
        out.println("Decrypt: " + dec);
        out.println("Strength: Digraph, harder | Weakness: 5x5 limits to 25 chars");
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
