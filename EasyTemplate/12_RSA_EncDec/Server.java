// 12. RSA Encryption/Decryption - Server | Input: "61,53,65"
import java.io.*;
import java.net.*;
public class Server {
    static long gcd(long a,long b){while(b!=0){long t=b;b=a%b;a=t;}return a;}
    static long modInverse(long a,long m){long m0=m,x0=0,x1=1;while(a>1){long q=a/m,t=m;m=a%m;a=t;t=x0;x0=x1-q*x0;x1=t;}return x1<0?x1+m0:x1;}
    static long modPow(long base,long exp,long mod){long r=1;base%=mod;while(exp>0){if((exp&1)==1)r=(r*base)%mod;exp>>=1;base=(base*base)%mod;}return r;}
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        long p=Long.parseLong(d[0]),q=Long.parseLong(d[1]),msg=Long.parseLong(d[2]);
        long n=p*q, phi=(p-1)*(q-1);
        long e=2; while(gcd(e,phi)!=1) e++;
        long dd=modInverse(e,phi);
        long cipher=modPow(msg,e,n);    // C = M^e mod n
        long decrypted=modPow(cipher,dd,n); // M = C^d mod n
        out.println("p=" + p + " q=" + q + " n=" + n + " phi=" + phi);
        out.println("e=" + e + " d=" + dd);
        out.println("Message:   " + msg);
        out.println("Encrypted: " + cipher + " (M^e mod n)");
        out.println("Decrypted: " + decrypted + " (C^d mod n)");
        out.println("Verified:  " + (msg == decrypted));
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
