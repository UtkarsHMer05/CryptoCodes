// Lab 8: HMAC with SHA-512 - Server
// HMAC = Hash(Key XOR opad || Hash(Key XOR ipad || message))
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Arrays;

public class HMACServer {
    static final int BLOCK_SIZE = 128; // SHA-512 block size in bytes

    static byte[] sha512(byte[] input) throws Exception {
        return MessageDigest.getInstance("SHA-512").digest(input);
    }

    // Concatenate two byte arrays
    static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    // XOR byte array with a pad byte
    static byte[] xorPad(byte[] key, byte pad) {
        byte[] result = new byte[key.length];
        for (int i = 0; i < key.length; i++)
            result[i] = (byte)(key[i] ^ pad);
        return result;
    }

    static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02X", b));
        return sb.toString();
    }

    // HMAC-SHA512 implementation
    static byte[] hmacSHA512(byte[] key, byte[] message) throws Exception {
        // Step 1: If key > block size, hash it. If shorter, pad with zeros.
        if (key.length > BLOCK_SIZE) {
            key = sha512(key);
            System.out.println("Key hashed (too long): " + toHex(key));
        }
        if (key.length < BLOCK_SIZE) {
            key = Arrays.copyOf(key, BLOCK_SIZE); // pad with zeros
            System.out.println("Key padded to " + BLOCK_SIZE + " bytes");
        }

        // Step 2: ipad = key XOR 0x36, opad = key XOR 0x5C
        byte[] ipad = xorPad(key, (byte)0x36);
        byte[] opad = xorPad(key, (byte)0x5C);
        System.out.println("ipad (key XOR 0x36): " + toHex(ipad).substring(0, 32) + "...");
        System.out.println("opad (key XOR 0x5C): " + toHex(opad).substring(0, 32) + "...");

        // Step 3: innerHash = SHA-512(ipad || message)
        byte[] innerHash = sha512(concat(ipad, message));
        System.out.println("Inner Hash = SHA512(ipad || msg): " + toHex(innerHash));

        // Step 4: HMAC = SHA-512(opad || innerHash)
        byte[] hmac = sha512(concat(opad, innerHash));
        System.out.println("HMAC = SHA512(opad || innerHash): " + toHex(hmac));

        return hmac;
    }

    public static void main(String[] args) throws Exception {
        ServerSocket ss = new ServerSocket(3001);
        System.out.println("HMAC-SHA512 Server on port 3001...");
        Socket s = ss.accept();
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);

        String message = in.readLine();
        String keyStr = in.readLine();
        System.out.println("Message: " + message + " | Key: " + keyStr);

        System.out.println("\n--- HMAC Generation ---");
        byte[] hmac = hmacSHA512(keyStr.getBytes(), message.getBytes());
        String hmacHex = toHex(hmac);

        // Verify: recompute and compare
        System.out.println("\n--- HMAC Verification ---");
        byte[] hmac2 = hmacSHA512(keyStr.getBytes(), message.getBytes());
        boolean valid = Arrays.equals(hmac, hmac2);
        System.out.println("Verification: " + valid);

        // Tampered message verification
        byte[] hmacTampered = hmacSHA512(keyStr.getBytes(), (message + "X").getBytes());
        boolean tamperDetected = !Arrays.equals(hmac, hmacTampered);
        System.out.println("Tamper detected: " + tamperDetected);

        out.println("Message: " + message);
        out.println("HMAC-SHA512: " + hmacHex);
        out.println("Verified: " + valid);
        out.println("Tamper detection: " + tamperDetected);
        out.println("HMAC ensures INTEGRITY (message not altered) and AUTHENTICITY (only key holder can create)");
        out.println("Formula: HMAC = H(K xor opad || H(K xor ipad || message))");

        s.close(); ss.close();
    }
}
