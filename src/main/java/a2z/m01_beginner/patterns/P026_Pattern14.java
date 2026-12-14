package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #26 Pattern 14 — Letter triangle A..
 * https://takeuforward.org/practice/dsa/pattern-14
 * =====================================================================================
 *
 * PROBLEM
 *   Row i contains the first i letters of the alphabet.
 *     n = 3  ->  A
 *                AB
 *                ABC
 *
 * KEY TRICK: chars are numbers. (char) ('A' + k) is the k-th letter (0-based), and a
 *            char can be a loop variable: for (char ch = 'A'; ch <= 'C'; ch++).
 *
 * ROW TABLE (0-based i): row i prints 'A' .. 'A'+i  (i+1 letters)
 * =====================================================================================
 */
public class P026_Pattern14 {

    // =================================================================================
    // * APPROACH 1 — char as the loop variable
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same shape as Pattern 3, but letters instead of numbers. In Java, chars are
    // ?    numeric, so I can loop a char from 'A' up to 'A' + i for row i. O(n^2) time,
    // ?    O(1) space."
    //
    // * DRY RUN (n = 3): i=0 -> A ; i=1 -> A B ; i=2 -> A B C
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printChars(int n) {
        for (int i = 0; i < n; i++) {
            for (char ch = 'A'; ch <= 'A' + i; ch++) {      // letters A..(A+i)
                System.out.print(ch);
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Incremental row (row i = row i-1 + next letter)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row is the previous one with the next letter appended, so I keep one
    // ?    StringBuilder and append (char)('A' + i) each row."
    //
    // * DRY RUN (n = 5)
    //   (char)('A' + i) turns the loop counter into a letter: 'A' + 0 = 'A',
    //   'A' + 1 = 'B', and so on, because the letters sit consecutively in ASCII.
    //    i | letter appended | row     | printed
    //    0 |      'A'        | "A"     | A
    //    1 |      'B'        | "AB"    | AB
    //    2 |      'C'        | "ABC"   | ABC
    //    3 |      'D'        | "ABCD"  | ABCD
    //    4 |      'E'        | "ABCDE" | ABCDE
    //   The row is never rebuilt: each line is the previous line plus one letter.
    //
    // * COMPLEXITY: Time O(n^2) output, Space O(n).
    // =================================================================================
    static void printIncremental(int n) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < n; i++) {
            row.append((char) ('A' + i));           // i-th letter
            System.out.println(row);
        }
    }

    public static void main(String[] args) {
        printChars(5);
        System.out.println("--");
        printIncremental(5);
    }
}
