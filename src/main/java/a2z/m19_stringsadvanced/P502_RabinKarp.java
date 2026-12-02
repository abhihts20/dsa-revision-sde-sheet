package a2z.m19_stringsadvanced;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #502 Rabin Karp Algorithm   (+ #501 Hashing in strings theory)
 * https://takeuforward.org/practice/dsa/rabin-karp-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   All starting indices where pattern occurs in text.
 *     text = "aaaa", pattern = "aa"  ->  [0, 1, 2]
 *
 * -------------------------------------------------------------------------------------
 * STRING HASHING THEORY (#501)
 * -------------------------------------------------------------------------------------
 *   Polynomial hash of a string s of length m (characters s0, s1, ..., s(m-1), each used
 *   as its numeric code): treat the string as an m-digit number in base B:
 *       H(s) = s0*B^(m-1) + s1*B^(m-2) + ... + s(m-1)   (mod M)
 *   with base B (e.g. 31 or 256) and a large prime M (1e9+7) to keep the numbers small.
 *   The leftmost character carries the highest power, exactly like decimal digits:
 *   in base 10, "345" = 3*10^2 + 4*10^1 + 5.
 *
 *   ROLLING: if H is the hash of the current window and we slide one step right,
 *   dropping its first character s_out and appending the new character s_in, then
 *       H' = (H - s_out * B^(m-1)) * B + s_in         (mod M), O(1)
 *   Step 1 removes s_out's contribution (it sat at the highest power B^(m-1)).
 *   Step 2 multiplies by B, which promotes every remaining character one power up.
 *   Step 3 adds the new last character at power B^0.
 *   Example in base 10 with m = 3: window "345" (H = 345), next char 6:
 *       (345 - 3*100) * 10 + 6 = 45 * 10 + 6 = 456 = hash of "456".
 *   Collisions: different strings with the same hash. Mitigate with double hashing (two
 *   moduli), or by verifying the characters on a hash match.
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: compare the pattern at every position: O(n*m).
 * RABIN-KARP: compare HASHES (O(1) per window thanks to rolling), and verify characters
 *   only on a hash hit. Expected O(n + m); worst case O(n*m) with adversarial collisions.
 * =====================================================================================
 */
public class P502_RabinKarp {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static List<Integer> brute(String t, String p) {
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i + p.length() <= t.length(); i++)
            if (t.startsWith(p, i)) res.add(i);
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — Rabin-Karp with a rolling hash + verification
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Compute hash(pattern) and the hash of the first window. Precompute
    // ?    high = B^(m-1) mod M. Slide: if the hashes match, verify the chars (avoids false
    // ?    positives); then remove the outgoing char's contribution, multiply by B, and add
    // ?    the incoming char. Everything mod M, adding M to stay non-negative.
    // ?    O(n + m) expected."
    //
    // * DRY RUN ("aaaa", "aa"): hash("aa") = h ; windows "aa","aa","aa" all equal h -> verify -> [0,1,2]
    // =================================================================================
    static List<Integer> rabinKarp(String t, String p) {
        final long B = 256, M = 1_000_000_007L;
        int n = t.length(), m = p.length();
        List<Integer> res = new ArrayList<>();
        if (m > n) return res;
        long hp = 0, ht = 0, high = 1;
        for (int i = 0; i < m - 1; i++) high = high * B % M;   // B^(m-1)
        for (int i = 0; i < m; i++) {
            hp = (hp * B + p.charAt(i)) % M;
            ht = (ht * B + t.charAt(i)) % M;
        }
        for (int i = 0; i + m <= n; i++) {
            if (hp == ht && t.regionMatches(i, p, 0, m)) res.add(i);   // verify on a hit
            if (i + m < n) {
                ht = (ht - t.charAt(i) * high % M + M) % M;            // drop the outgoing char
                ht = (ht * B + t.charAt(i + m)) % M;                   // add the incoming char
            }
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println(brute("aaaa", "aa") + " " + rabinKarp("aaaa", "aa"));                 // [0, 1, 2] x2
        System.out.println(brute("ababcababc", "abc") + " " + rabinKarp("ababcababc", "abc"));   // [2, 7] x2
    }
}
