package a2z.m06_strings;

/**
 * =====================================================================================
 * #167 String to Integer (atoi)
 * https://takeuforward.org/practice/dsa/string-to-integer-atoi
 * =====================================================================================
 *
 * PROBLEM
 *   Implement atoi: skip leading spaces, read an optional '+'/'-', read digits until a
 *   non-digit, and clamp to the 32-bit signed range [-2^31, 2^31 - 1].
 *     "   -42abc"  -> -42
 *     "4193 with"  -> 4193
 *     "-91283472332" -> -2147483648 (clamped)
 *     "words 987"  -> 0
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. This is a SPEC-FOLLOWING problem. List the steps before coding:
 *    (1) skip spaces, (2) sign, (3) digits, (4) stop at the first non-digit,
 *    (5) overflow clamping, (6) empty or no digits -> 0.
 * 2. The interview focus is OVERFLOW. Two ways:
 *    - accumulate in a long and clamp as soon as it exceeds the int range;
 *    - stay in int and check BEFORE multiplying:
 *        if res > MAX/10 || (res == MAX/10 && digit > 7) -> clamp
 * 3. Approaches at a glance:
 *    | Approach                        | Time | Space |
 *    |---------------------------------|------|-------|
 *    | Iterative with long accumulator | O(n) | O(1)  |
 *    | Iterative, int + pre-check      | O(n) | O(1)  |
 *    | Recursive (Striver's recursion) | O(n) | O(n)  |
 * =====================================================================================
 */
public class P167_StringToIntegerAtoi {

    // =================================================================================
    // * APPROACH 1 — Iterative with a long accumulator
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk an index i. First I skip spaces. Then if I see '+' or '-', I record the
    // ?    sign. Then while the character is a digit, I do result = result * 10 + digit in a
    // ?    long. As soon as sign * result goes beyond the int range, I return the clamped
    // ?    bound immediately, which also prevents the long itself from overflowing on very
    // ?    long inputs. At the first non-digit I stop. O(n) time, O(1) space."
    //
    // * DRY RUN ("   -42abc")
    //   skip 3 spaces -> i=3 ; '-' -> sign=-1, i=4
    //   '4' -> res=4 ; '2' -> res=42 ; 'a' not digit -> stop -> -42
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int myAtoiLong(String s) {
        int i = 0, n = s.length(), sign = 1;
        while (i < n && s.charAt(i) == ' ') i++;              // 1. leading spaces
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) {
            sign = s.charAt(i) == '-' ? -1 : 1;               // 2. optional sign
            i++;
        }
        long res = 0;
        while (i < n && Character.isDigit(s.charAt(i))) {     // 3. digits
            res = res * 10 + (s.charAt(i) - '0');
            if (sign * res > Integer.MAX_VALUE) return Integer.MAX_VALUE;   // 5. clamp high
            if (sign * res < Integer.MIN_VALUE) return Integer.MIN_VALUE;   //    clamp low
            i++;
        }
        return (int) (sign * res);                            // 4/6. stop at non-digit
    }

    // =================================================================================
    // * APPROACH 2 — Iterative, int only, overflow checked BEFORE it happens
    // =================================================================================
    // ? INTUITION
    // ?   res * 10 + digit overflows int iff res > MAX/10, or res == MAX/10 and digit > 7
    // ?   (MAX = 2147483647 ends in 7). For negatives the limit is 8, but clamping both
    // ?   signs at "digit > 7" is still correct: -214748364*10 - 8 = MIN exactly, and we
    // ?   return MIN anyway when clamping a negative.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I'm not allowed a 64-bit type, I check before multiplying: if result is
    // ?    already greater than MAX/10, or equal to MAX/10 with the next digit above 7,
    // ?    the next step would overflow, so I return MAX or MIN based on the sign. Same
    // ?    O(n), and it never overflows."
    //
    // * DRY RUN ("-91283472332")
    //   ... res = 912834723, next digit 3 : res > 214748364 -> overflow -> return MIN
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int myAtoi(String s) {
        int i = 0, n = s.length(), sign = 1, res = 0;
        while (i < n && s.charAt(i) == ' ') i++;
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) {
            sign = s.charAt(i) == '-' ? -1 : 1;
            i++;
        }
        while (i < n && Character.isDigit(s.charAt(i))) {
            int d = s.charAt(i) - '0';
            if (res > Integer.MAX_VALUE / 10 || (res == Integer.MAX_VALUE / 10 && d > 7)) {
                return sign == 1 ? Integer.MAX_VALUE : Integer.MIN_VALUE;  // would overflow
            }
            res = res * 10 + d;
            i++;
        }
        return sign * res;
    }

    // =================================================================================
    // * APPROACH 3 — Recursive digit accumulation (Striver lists atoi under recursion)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After handling spaces and sign iteratively, the digit loop can be written
    // ?    recursively: helper(i, acc) returns acc if s[i] isn't a digit, otherwise recurses
    // ?    with acc*10 + digit, clamping on overflow. Same logic, O(n) stack."
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static int myAtoiRecursive(String s) {
        int i = 0, n = s.length(), sign = 1;
        while (i < n && s.charAt(i) == ' ') i++;
        if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) {
            sign = s.charAt(i) == '-' ? -1 : 1;
            i++;
        }
        return (int) digits(s, i, 0, sign);
    }

    private static long digits(String s, int i, long acc, int sign) {
        if (i == s.length() || !Character.isDigit(s.charAt(i))) return sign * acc;   // base case
        acc = acc * 10 + (s.charAt(i) - '0');
        if (sign * acc > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (sign * acc < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        return digits(s, i + 1, acc, sign);
    }

    public static void main(String[] args) {
        String[] tests = {"   -42abc", "4193 with words", "-91283472332", "words 987", "+2147483648", ""};
        for (String t : tests) {
            System.out.println("'" + t + "' -> long=" + myAtoiLong(t) + " int=" + myAtoi(t) + " rec=" + myAtoiRecursive(t));
        }
    }
}
