/*
============================================
  UNIVERSAL BASE TEMPLATE - MEMORIZE THIS!
============================================

SERVER (same for ALL programs):
-------------------------------------------------
import java.io.*;
import java.net.*;

public class Server {
    static void solve(String[] d, PrintWriter out) {
        // <<< YOUR LOGIC HERE >>>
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
-------------------------------------------------

CLIENT (same for ALL programs):
-------------------------------------------------
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] a) throws Exception {
        Socket s = new Socket("localhost", 3001);
        PrintWriter out = new PrintWriter(s.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        out.println("input1,input2");  // <<< CHANGE ONLY THIS LINE >>>
        String l;
        while ((l = in.readLine()) != null) System.out.println(l);
        s.close();
    }
}
-------------------------------------------------

FOR EXAM: Write template from memory, then only write the solve() function!
*/
