// 18. Digital Signature Scheme (DSS) - Server | Input: "IMPORTANT DOCUMENT"
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
public class Server {
    static long gcd(long a,long b){while(b!=0){long t=b;b=a%b;a=t;}return a;}
    static long modInverse(long a,long m){long m0=m,x0=0,x1=1;while(a>1){long q=a/m,t=m;m=a%m;a=t;t=x0;x0=x1-q*x0;x1=t;}return x1<0?x1+m0:x1;}
    static long modPow(long base,long exp,long mod){long r=1;base%=mod;while(exp>0){if((exp&1)==1)r=(r*base)%mod;exp>>=1;base=(base*base)%mod;}return r;}
    static long hashMsg(String msg) throws Exception {
        byte[] h=MessageDigest.getInstance("SHA-512").digest(msg.getBytes());
        long v=0; for(int i=0;i<4;i++) v=(v<<8)|(h[i]&0xFF); return Math.abs(v);
    }
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) throws Exception {
        String msg = d[0];
        long p=61,q=53,n=p*q,phi=(p-1)*(q-1);
        long e=17, dd=modInverse(e,phi);
        long hash = hashMsg(msg) % n;
        long signature = modPow(hash, dd, n);  // Sign = Hash^d mod n
        long verified = modPow(signature, e, n); // Verify = Sig^e mod n
        out.println("Message: " + msg);
        out.println("Keys: e=" + e + " d=" + dd + " n=" + n);
        out.println("Hash(msg) mod n = " + hash);
        out.println("Signature = Hash^d mod n = " + signature);
        out.println("Verify = Sig^e mod n = " + verified);
        out.println("Valid: " + (verified == hash));
        out.println("DSS: Sign=private key, Verify=public key -> Non-repudiation!");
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
