// 11. RSA Key Generation - Server | Input: "61,53"
import java.io.*;
import java.net.*;
public class Server {
    static long gcd(long a, long b) { while(b!=0){long t=b;b=a%b;a=t;} return a; }
    static long modInverse(long a, long m) {
        long m0=m,x0=0,x1=1;
        while(a>1){long q=a/m,t=m;m=a%m;a=t;t=x0;x0=x1-q*x0;x1=t;}
        return x1<0?x1+m0:x1;
    }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        long p = Long.parseLong(d[0]), q = Long.parseLong(d[1]);
        long n = p * q;
        long phi = (p-1)*(q-1);
        long e = 2;
        while (gcd(e, phi) != 1) e++;
        long dd = modInverse(e, phi);
        out.println("p=" + p + " q=" + q);
        out.println("n = p*q = " + n);
        out.println("phi = (p-1)(q-1) = " + phi);
        out.println("e (gcd(e,phi)=1) = " + e);
        out.println("d = e^-1 mod phi = " + dd);
        out.println("Public Key:  (e=" + e + ", n=" + n + ")");
        out.println("Private Key: (d=" + dd + ", n=" + n + ")");
        out.println("Verify: e*d mod phi = " + (e*dd%phi));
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
