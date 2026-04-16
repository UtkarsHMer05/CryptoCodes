// 15. RSA Homomorphic Property - Server | Input: "7,3"
import java.io.*;
import java.net.*;
public class Server {
    static long gcd(long a,long b){while(b!=0){long t=b;b=a%b;a=t;}return a;}
    static long modInverse(long a,long m){long m0=m,x0=0,x1=1;while(a>1){long q=a/m,t=m;m=a%m;a=t;t=x0;x0=x1-q*x0;x1=t;}return x1<0?x1+m0:x1;}
    static long modPow(long base,long exp,long mod){long r=1;base%=mod;while(exp>0){if((exp&1)==1)r=(r*base)%mod;exp>>=1;base=(base*base)%mod;}return r;}
    // ====== SOLVE ======
    static void solve(String[] d, PrintWriter out) {
        long m1=Long.parseLong(d[0]), m2=Long.parseLong(d[1]);
        long p=61,q=53,n=p*q,phi=(p-1)*(q-1);
        long e=17, dd=modInverse(e,phi);
        long c1=modPow(m1,e,n), c2=modPow(m2,e,n);
        long cProd=(c1*c2)%n;
        long decProd=modPow(cProd,dd,n);
        long expected=(m1*m2)%n;
        out.println("Keys: e=" + e + " d=" + dd + " n=" + n);
        out.println("m1=" + m1 + " -> E(m1)=" + c1);
        out.println("m2=" + m2 + " -> E(m2)=" + c2);
        out.println("E(m1)*E(m2) mod n = " + cProd);
        out.println("D(E(m1)*E(m2)) = " + decProd);
        out.println("m1*m2 mod n = " + expected);
        out.println("Homomorphic: " + (decProd==expected));
        out.println("Security: Attacker can manipulate ciphertexts without decrypting!");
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
