package a2z.m06_strings;

import java.util.Map;

/**
 * =====================================================================================
 * #166 Roman to Integer
 * https://takeuforward.org/practice/dsa/roman-to-integer
 * =====================================================================================
 *
 * PROBLEM
 *   Convert a Roman numeral to an integer, handling subtractive pairs
 *   (IV=4, IX=9, XL=40, XC=90, CD=400, CM=900).
 *     Input : "MCMXCIV"  ->  Output: 1994   (M=1000, CM=900, XC=90, IV=4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Normally symbols are added. A symbol is SUBTRACTED exactly when a
 *    LARGER symbol follows it (I before V, X before C, ...)."
 * 2. Approaches at a glance:
 *    | Approach                           | Time | Space |
 *    |------------------------------------|------|-------|
 *    | Match 2-char pairs first           | O(n) | O(1)  |
 *    | Compare with next symbol (L->R)    | O(n) | O(1)  |
 *    | Right-to-left with "prev" value    | O(n) | O(1)  |
 * =====================================================================================
 */
public class P166_RomanToInteger {

    private static final Map<Character, Integer> VAL = Map.of(
            'I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000);

    // =================================================================================
    // * APPROACH 1 — Explicitly match subtractive pairs first
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "At each position I first check whether the next two characters form one of the
    // ?    six subtractive pairs. If so, I add its value and skip two characters; otherwise
    // ?    I add the single symbol's value. It's very explicit and easy to verify. O(n)."
    // * DRY RUN ("MCMXCIV"): M=1000 ; CM=900 ; XC=90 ; IV=4 -> 1994
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int romanPairs(String s) {
        Map<String, Integer> pairs = Map.of("IV", 4, "IX", 9, "XL", 40, "XC", 90, "CD", 400, "CM", 900);
        int total = 0, i = 0;
        while (i < s.length()) {
            if (i + 1 < s.length() && pairs.containsKey(s.substring(i, i + 2))) {
                total += pairs.get(s.substring(i, i + 2));   // subtractive pair
                i += 2;
            } else {
                total += VAL.get(s.charAt(i));                // single symbol
                i++;
            }
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: compare each symbol with the next one
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan left to right. If the current symbol's value is less than the next
    // ?    symbol's value, it's part of a subtractive pair, so I subtract it; otherwise I
    // ?    add it. The last symbol is always added. One pass, O(n) time, O(1) space."
    //
    // * DRY RUN ("MCMXCIV")
    //   i | sym | val | next val | op  | total
    //   0 |  M  | 1000|  100     |  +  | 1000
    //   1 |  C  | 100 |  1000    |  -  | 900
    //   2 |  M  | 1000|  10      |  +  | 1900
    //   3 |  X  | 10  |  100     |  -  | 1890
    //   4 |  C  | 100 |  1       |  +  | 1990
    //   5 |  I  | 1   |  5       |  -  | 1989
    //   6 |  V  | 5   |  (end)   |  +  | 1994
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int romanToInt(String s) {
        int total = 0;
        for (int i = 0; i < s.length(); i++) {
            int cur = VAL.get(s.charAt(i));
            if (i + 1 < s.length() && cur < VAL.get(s.charAt(i + 1))) {
                total -= cur;                        // smaller before larger -> subtract
            } else {
                total += cur;
            }
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 3 — Right-to-left with the previous value
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Equivalently, I can go right to left remembering the last value added: if the
    // ?    current value is smaller than it, subtract; otherwise add. Same O(n)."
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int romanRightToLeft(String s) {
        int total = 0, prev = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            int cur = VAL.get(s.charAt(i));
            if (cur < prev) total -= cur;
            else total += cur;
            prev = cur;
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println("Pairs        : " + romanPairs("MCMXCIV"));        // 1994
        System.out.println("Compare next : " + romanToInt("MCMXCIV"));        // 1994
        System.out.println("Right to left: " + romanRightToLeft("LVIII"));    // 58
    }
}
