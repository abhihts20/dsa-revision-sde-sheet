package patterns.t17_stringalgorithms;

/**
 * =====================================================================================
 * PATTERN GUIDE — STRING ALGORITHMS (KMP, Z, rolling hash)
 * =====================================================================================
 *
 * | # | Tool                         | What it gives                                      | Use for                       |
 * |---|------------------------------|----------------------------------------------------|-------------------------------|
 * | 1 | KMP prefix function (LPS)    | lps[i] = longest proper prefix of s[0..i] that is  | pattern search O(n+m), period |
 * |   |                              | also a suffix                                      | / repetition, borders         |
 * | 2 | Z-function                   | z[i] = longest substring at i matching a prefix    | search via P + '$' + T        |
 * | 3 | Rolling (polynomial) hash    | O(1) hash of any substring after O(n) prep         | compare substrings in O(1),   |
 * |   |                              |                                                    | duplicates, + binary search on length |
 * | 4 | Binary search + hashing      | "longest substring with property P" when P is      | longest duplicate substring,  |
 * |   |                              | monotone in the length                             | longest common substring      |
 *
 * PERIODICITY FACT (very useful): let p = n - lps[n-1]. If n % p == 0, s is a repetition of
 * its prefix of length p (the smallest period). Otherwise s isn't a whole repetition.
 *
 * HASHING HYGIENE: use a large prime modulus (1e9+7) or two moduli / unsigned 64-bit
 * overflow, a random-ish base, and VERIFY matches if false positives would be fatal.
 *
 * WHERE THESE APPEAR IN THE SHEET: #502 Rabin-Karp, #503 Z, #504 KMP, #505 shortest
 *   palindrome, #506 longest happy prefix.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Repeated Substring Pattern       -> KMP periodicity
 *   Q02 Repeated DNA Sequences           -> rolling hash / bit encoding over a fixed window
 *   Q03 Longest Duplicate Substring      -> binary search on length + rolling hash
 * =====================================================================================
 */
public class PatternGuide {

    static int[] lps(String s) {
        int[] lps = new int[s.length()];
        for (int i = 1, len = 0; i < s.length(); ) {
            if (s.charAt(i) == s.charAt(len)) lps[i++] = ++len;
            else if (len > 0) len = lps[len - 1];     // fall back to a shorter border
            else lps[i++] = 0;
        }
        return lps;
    }

    static int[] z(String s) {
        int n = s.length();
        int[] z = new int[n];
        for (int i = 1, l = 0, r = 0; i < n; i++) {
            if (i < r) z[i] = Math.min(r - i, z[i - l]);
            while (i + z[i] < n && s.charAt(z[i]) == s.charAt(i + z[i])) z[i]++;
            if (i + z[i] > r) { l = i; r = i + z[i]; }
        }
        return z;
    }

    /**
     * Polynomial prefix hashes, so any substring's hash is O(1) after O(n) preparation.
     *   H[i] = hash of the first i characters, treating the string as a base-B number:
     *          H[i] = s[0]*B^(i-1) + s[1]*B^(i-2) + ... + s[i-1]      (mod M), H[0] = 0
     *   P[k] = B^k (mod M), the powers of the base.
     * For the substring s[l..r-1] (half-open [l, r), length r - l):
     *   hash(l, r) = H[r] - H[l] * P[r - l]   (mod M)
     * Why: H[r] contains the unwanted prefix s[0..l-1] shifted left by (r - l) digits,
     * i.e. multiplied by B^(r-l). H[l] is that prefix unshifted, so H[l] * P[r-l] is
     * exactly the part to subtract, like 12345 - 12 * 1000 = 345 in base 10.
     * EXAMPLE (base 10 for readability, s = "12345"): H = [0, 1, 12, 123, 1234, 12345],
     *   hash(2, 5) = "345" = H[5] - H[2] * 10^3 = 12345 - 12000 = 345.
     * The final "+ M) % M" keeps the result non-negative after the subtraction.
     */
    static final class Hasher {
        static final long M = 1_000_000_007L, B = 131;
        final long[] H, P;

        Hasher(String s) {
            int n = s.length();
            H = new long[n + 1];
            P = new long[n + 1];
            P[0] = 1;
            for (int i = 0; i < n; i++) {
                H[i + 1] = (H[i] * B + s.charAt(i)) % M;
                P[i + 1] = P[i] * B % M;
            }
        }

        long hash(int l, int r) {                     // the substring [l, r)
            return ((H[r] - H[l] * P[r - l]) % M + M) % M;
        }
    }

    public static void main(String[] args) {
        System.out.println(java.util.Arrays.toString(lps("abab")));                 // [0, 0, 1, 2]
        System.out.println(java.util.Arrays.toString(z("aabxaab")));                // [0, 1, 0, 0, 3, 1, 0]
        Hasher h = new Hasher("abcabc");
        System.out.println(h.hash(0, 3) == h.hash(3, 6));                          // true
    }
}
