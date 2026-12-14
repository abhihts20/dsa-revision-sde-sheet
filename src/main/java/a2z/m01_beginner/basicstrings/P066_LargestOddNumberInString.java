package a2z.m01_beginner.basicstrings;

/**
 * =====================================================================================
 * #66 Largest Odd Number in a String
 * https://takeuforward.org/practice/dsa/largest-odd-number-in-a-string
 * =====================================================================================
 *
 * PROBLEM
 *   Given a numeric string, return the largest odd number that is a substring (without
 *   leading zeros), or "" if none exists.
 *     "0472"    -> "47"
 *     "0214638" -> "21463"
 *     "2468"    -> ""
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Can the string be huge (no parsing to int/long)?" (Yes, so compare as
 *    strings, by length then lexicographically.) "Leading zeros must be stripped?"
 *
 * 2. Two observations that make it O(n) (say both):
 *    (a) "A number is odd iff its LAST digit is odd."
 *    (b) "Without leading zeros, a LONGER number is always larger."
 *    => Start as far left as possible and end at the RIGHTMOST odd digit, then strip
 *       leading zeros.
 *
 * 3. Approaches at a glance:
 *    | Approach               | Time   | Space |
 *    |------------------------|--------|-------|
 *    | All substrings         | O(n^3) | O(n)  |
 *    | Last odd digit + trim  | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P066_LargestOddNumberInString {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every substring
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I enumerate every substring s[i..j]. If its last digit is odd, I strip leading
    // ?    zeros and compare it with the best so far, longer first and then
    // ?    lexicographically for equal lengths. That's O(n^2) substrings with O(n) work
    // ?    each: O(n^3)."
    //
    // * DRY RUN (s = "0472")
    //   Substrings ending on an EVEN digit are skipped outright, so only j = 1 (the
    //   digit '4'... even, skipped) and j = 2 ('7', odd) can produce a candidate.
    //    i | j | substring | ends odd ? | after stripping zeros | best
    //    0 | 0 |   "0"     | 0 is even  |          —            |  ""
    //    0 | 1 |  "04"     | 4 is even  |          —            |  ""
    //    0 | 2 | "047"     | 7 is ODD   |        "47"           | "47"
    //    0 | 3 | "0472"    | 2 is even  |          —            | "47"
    //    1 | 2 |  "47"     | 7 is ODD   |        "47"           | "47" (no change)
    //    2 | 2 |   "7"     | 7 is ODD   |         "7"           | "47" (shorter)
    //   -> "47". Every one of the O(n^2) substrings is materialised and stripped, each
    //   an O(n) copy. The answer is always a PREFIX ending at the last odd digit, so
    //   one right-to-left scan finds it instead.
    //
    // * COMPLEXITY: Time O(n^3), Space O(n).
    // =================================================================================
    static String largestOddBrute(String s) {
        String best = "";
        for (int i = 0; i < s.length(); i++) {
            for (int j = i; j < s.length(); j++) {
                if ((s.charAt(j) - '0') % 2 == 0) continue;          // must end with an odd digit
                String sub = stripLeadingZeros(s.substring(i, j + 1));
                if (sub.length() > best.length()
                        || (sub.length() == best.length() && sub.compareTo(best) > 0)) {
                    best = sub;
                }
            }
        }
        return best;
    }

    private static String stripLeadingZeros(String t) {
        int k = 0;
        while (k < t.length() - 1 && t.charAt(k) == '0') k++;
        return t.substring(k);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: last odd digit + skip leading zeros
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Two facts: a number is odd only if its last digit is odd, and a longer number
    // ?    without leading zeros is always bigger. So the best substring ends at the
    // ?    rightmost odd digit and starts as far left as possible. I scan from the right
    // ?    to find that last odd digit; if there isn't one, I return an empty string. Then
    // ?    I skip leading zeros from the left and return the substring between. O(n) time,
    // ?    O(1) extra space."
    //
    // * DRY RUN ("0214638")
    //   scan from right: '8' even, '3' odd -> end = 5
    //   skip zeros from left: s[0]='0' -> start = 1
    //   answer = s[1..5] = "21463"
    //
    // * COMPLEXITY: Time O(n), Space O(1) (besides the output).
    // ! EDGE CASES: no odd digit -> ""; all zeros then an odd digit "0005" -> "5".
    // =================================================================================
    static String largestOdd(String s) {
        int end = -1;
        for (int i = s.length() - 1; i >= 0; i--) {             // rightmost odd digit
            if ((s.charAt(i) - '0') % 2 == 1) {
                end = i;
                break;
            }
        }
        if (end == -1) return "";                                // no odd digit at all
        int start = 0;
        while (start <= end && s.charAt(start) == '0') start++;  // skip leading zeros
        return s.substring(start, end + 1);
    }

    public static void main(String[] args) {
        for (String s : new String[]{"0472", "5347", "0214638", "2468"}) {
            System.out.println(s + " -> brute='" + largestOddBrute(s) + "' optimal='" + largestOdd(s) + "'");
        }
    }
}
