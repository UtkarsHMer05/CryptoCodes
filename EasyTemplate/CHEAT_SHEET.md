# 🔐 EasyTemplate - Exam Cheat Sheet

## 🧠 STEP 1: Memorize This Template (SAME for ALL programs)

### SERVER (Write this from memory first)
```java
import java.io.*;
import java.net.*;
public class Server {
    static void solve(String[] d, PrintWriter out) {
        // <<< ONLY THIS CHANGES >>>
    }
    public static void main(String[] a) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("Server on 3001");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        String[] d = in.readLine().split(",");
        solve(d, out);
        s.close(); ss.close();
    }
}
```

### CLIENT (Identical everywhere, only input changes)
```java
import java.io.*;
import java.net.*;
public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("INPUT_HERE");  // <<< ONLY THIS CHANGES >>>
        String l; while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
```

---

## 🧮 STEP 2: Just Write the solve() Function

| # | Program | Client Input | What solve() does |
|---|---------|-------------|-------------------|
| 01 | Caesar | `"HELLO,3"` | Shift letters by key |
| 02 | Playfair | `"HELLO,MONARCHY"` | 5x5 matrix + digraph rules |
| 03 | Vigenere | `"HELLO,KEY"` | Repeating key + shift |
| 04 | DES KeyGen | `"133457799BBCDFF1"` | PC-1, Left Shifts, PC-2 → 16 keys |
| 05 | DES Full | `"0123456789ABCDEF,133457799BBCDFF1"` | IP + 16 Feistel rounds + FP |
| 06 | AES SubBytes | `"00112233...EEFF"` | S-Box[row][col] lookup |
| 07 | AES ShiftRows | `"00112233...EEFF"` | Row i shifted left by i |
| 08 | AES MixColumns | `"00112233...EEFF"` | GF(2^8) matrix multiply |
| 09 | AES AddRoundKey | `"state,key"` | XOR state with key |
| 10 | AES KeyExpansion | `"000102...0E0F"` | RotWord→SubWord→XOR Rcon |
| 11 | RSA KeyGen | `"61,53"` | n=pq, phi, find e, d=e⁻¹ mod phi |
| 12 | RSA EncDec | `"61,53,65"` | C=M^e mod n, M=C^d mod n |
| 13 | DH Exchange | `"23,5,6"` | A=g^a mod p, shared=B^a mod p |
| 14 | DH MITM | `"23,5,6"` | Attacker intercepts & modifies |
| 15 | RSA Homo | `"7,3"` | D(E(m1)·E(m2)) = m1·m2 |
| 16 | SHA-512 | `"HELLO WORLD"` | MessageDigest SHA-512 |
| 17 | MD5 | `"HELLO WORLD"` | MessageDigest MD5 |
| 18 | DSS | `"IMPORTANT DOCUMENT"` | Sign=H^d mod n, Verify=S^e mod n |
| 19 | HMAC | `"msg,key"` | H(K⊕opad ‖ H(K⊕ipad ‖ msg)) |

---

## 📝 Key Helper Functions (reuse across programs)

```java
// GCD (RSA, DSS)
static long gcd(long a, long b) { while(b!=0){long t=b;b=a%b;a=t;} return a; }

// Modular Inverse (RSA, DSS)
static long modInverse(long a, long m) {
    long m0=m,x0=0,x1=1;
    while(a>1){long q=a/m,t=m;m=a%m;a=t;t=x0;x0=x1-q*x0;x1=t;}
    return x1<0?x1+m0:x1;
}

// Modular Exponentiation (RSA, DH, DSS)
static long modPow(long base, long exp, long mod) {
    long r=1;base%=mod;
    while(exp>0){if((exp&1)==1)r=(r*base)%mod;exp>>=1;base=(base*base)%mod;}
    return r;
}

// GF(2^8) Multiply (AES MixColumns)
static int gmul(int a, int b) {
    int r=0; for(int i=0;i<8;i++){if((b&1)!=0)r^=a;boolean hi=(a&0x80)!=0;a=(a<<1)&0xFF;if(hi)a^=0x1B;b>>=1;} return r;
}
```

## 🏃 How to Run
```bash
cd EasyTemplate/01_Caesar    # go to any folder
javac *.java                 # compile
java Server                  # terminal 1
java Client                  # terminal 2
```

## ✅ All 19 Programs Tested & Working!
