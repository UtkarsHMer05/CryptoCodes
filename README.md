# 🔐 Cryptography Lab Programs - Quick Reference

> **All codes: Java, Client-Server, Port 3001, From Scratch (no crypto libs unless stated)**
> **How to run:** `javac *.java` then `java Server` (terminal 1) → `java Client` (terminal 2)

---

## 📁 Folder Structure (41 files total)

| # | Lab | Folder | Server | Client |
|---|-----|--------|--------|--------|
| **1a** | Caesar Cipher | `Lab1_Caesar/` | `CaesarServer` | `CaesarClient` |
| **1b** | Playfair Cipher | `Lab1_Playfair/` | `PlayfairServer` | `PlayfairClient` |
| **1c** | Vigenere Cipher | `Lab1_Vigenere/` | `VigenereServer` | `VigenereClient` |
| **2a** | DES Key Generation | `Lab2_DES_KeyGen/` | `DESKeyGenServer` | `DESKeyGenClient` |
| **2b** | DES Full Enc/Dec | `Lab2_DES_Full/` | `DESServer` | `DESClient` |
| **3a** | AES SubBytes | `Lab3_AES_SubBytes/` | `AESSubBytesServer` | `AESSubBytesClient` |
| **3b** | AES ShiftRows | `Lab3_AES_ShiftRows/` | `AESShiftRowsServer` | `AESShiftRowsClient` |
| **3c** | AES MixColumns | `Lab3_AES_MixColumns/` | `AESMixColServer` | `AESMixColClient` |
| **3d** | AES AddRoundKey | `Lab3_AES_AddRoundKey/` | `AESAddKeyServer` | `AESAddKeyClient` |
| **3e** | AES Key Expansion | `Lab3_AES_KeyExpansion/` | `AESKeyExpServer` | `AESKeyExpClient` |
| **3f** | AES Full Enc/Dec | `Lab3_AES_Full/` | `AESFullServer` | `AESFullClient` |
| **4a** | RSA Key Generation | `Lab4_RSA_KeyGen/` | `RSAKeyGenServer` | `RSAKeyGenClient` |
| **4b** | RSA Enc/Dec | `Lab4_RSA_EncDec/` | `RSAEncDecServer` | `RSAEncDecClient` |
| **5a** | DH Key Exchange | `Lab5_DH_KeyExchange/` | `DHServer` | `DHClient` |
| **5b** | DH MITM Attack | `Lab5_DH_MITM/` | `DHMITMBob` → `DHMITMAttacker` → `DHMITMAlice` |
| **6** | RSA Homomorphic | `Lab6_RSA_Homomorphic/` | `RSAHomoServer` | `RSAHomoClient` |
| **7a** | SHA-512 | `Lab7_SHA512/` | `SHA512Server` | `SHA512Client` |
| **7b** | MD5 | `Lab7_MD5/` | `MD5Server` | `MD5Client` |
| **7c** | Digital Signature | `Lab7_DSS/` | `DSSServer` | `DSSClient` |
| **8** | HMAC-SHA512 | `Lab8_HMAC/` | `HMACServer` | `HMACClient` |

---

## 🧠 Key Formulas to Remember

### Caesar: `E = (P + K) % 26` | `D = (C + 26 - K) % 26`
### Playfair: 5x5 matrix, digraphs → Same Row/Same Col/Rectangle rules
### Vigenere: `E = (P + K) % 26` with repeating key
### RSA: `C = M^e mod n` | `M = C^d mod n` | `d = e^(-1) mod phi`
### DH: `A = g^a mod p` | `Shared = B^a mod p = A^b mod p`
### Homomorphic: `D(E(m1) * E(m2) mod n) = m1 * m2 mod n`
### HMAC: `H(K⊕opad || H(K⊕ipad || msg))` where ipad=0x36, opad=0x5C
### DSS: Sign = `Hash^d mod n` | Verify = `Sig^e mod n == Hash`

---

## 🔑 Socket Template (Memorize This!)

**Server pattern:**
```java
ServerSocket ss = new ServerSocket(3001);
Socket s = ss.accept();
BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
PrintWriter out = new PrintWriter(s.getOutputStream(), true);
String data = in.readLine();  // receive
out.println("result");         // send
s.close(); ss.close();
```

**Client pattern:**
```java
Socket s = new Socket("localhost", 3001);
PrintWriter out = new PrintWriter(s.getOutputStream(), true);
BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
out.println("data");           // send
String line = in.readLine();   // receive
s.close();
```

---

## ✅ All Tested & Verified Working
- Caesar: HELLO → KHOOR → HELLO ✓
- RSA: msg=65 → enc=1317 → dec=65 ✓
- AES: Matches NIST test vector ✓
- DH: Both sides compute shared secret = 18 ✓
- Homomorphic: D(E(7)*E(3)) = 21 = 7*3 ✓
- DSS: Signature verified ✓
- HMAC: Integrity + tamper detection ✓
