package a2z.m07_recursion.hard;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #185 Letter Combinations of a Phone Number
 * https://takeuforward.org/practice/dsa/letter-combinations-of-a-phone-number
 * =====================================================================================
 *
 * PROBLEM
 *   Digits 2-9; return all letter combinations they could represent on a keypad.
 *     Input : "27"  ->  ["ap","aq","ar","as","bp","bq","br","bs","cp","cq","cr","cs"]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. It's a Cartesian product: each digit independently contributes one of its 3-4
 *    letters. #answers = product of letter counts (<= 4^n).
 * 2. Approaches: recursion/backtracking (one level per digit) or iterative BFS (extend
 *    every partial string by each letter of the next digit). Both O(4^n * n), which is
 *    the output size.
 * 3. Edge case: empty input -> empty list (not [""]).
 * 4. Approaches at a glance:
 *    | Approach             | Time        | Space          |
 *    |----------------------|-------------|----------------|
 *    | Backtracking         | O(4^n * n)  | O(n) recursion |
 *    | Iterative (BFS-like) | O(4^n * n)  | O(4^n) queue   |
 * =====================================================================================
 */
public class P185_LetterCombinationsPhone {

    private static final String[] KEYS = {"", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"};

    // =================================================================================
    // * APPROACH 1 — Backtracking, one recursion level per digit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Level i of the recursion handles digit i. I loop over that digit's letters,
    // ?    append one, recurse to the next digit, then remove it. When I've placed a letter
    // ?    for every digit, I record the string. The recursion tree has one leaf per answer,
    // ?    so the time is O(4^n * n) including building each string."
    //
    // * DRY RUN ("27")
    //   level 0 ('2' -> abc): 'a' -> level 1 ('7' -> pqrs): ap aq ar as
    //                         'b' -> bp bq br bs
    //                         'c' -> cp cq cr cs
    //
    // * COMPLEXITY: Time O(4^n * n), Space O(n) recursion (+ output).
    // =================================================================================
    static List<String> letterCombinations(String digits) {
        List<String> res = new ArrayList<>();
        if (digits.isEmpty()) return res;
        backtrack(digits, 0, new StringBuilder(), res);
        return res;
    }

    private static void backtrack(String digits, int i, StringBuilder cur, List<String> res) {
        if (i == digits.length()) {
            res.add(cur.toString());                 // one letter chosen for every digit
            return;
        }
        for (char ch : KEYS[digits.charAt(i) - '0'].toCharArray()) {
            cur.append(ch);                          // choose
            backtrack(digits, i + 1, cur, res);      // explore
            cur.deleteCharAt(cur.length() - 1);      // un-choose
        }
    }

    // =================================================================================
    // * APPROACH 2 — Iterative build-up
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, I start with a list containing the empty string. For each digit, I
    // ?    replace the list with every existing string extended by each of that digit's
    // ?    letters. After all digits, the list holds all combinations."
    //
    // * DRY RUN ("27"): [""] -> [a,b,c] -> [ap,aq,ar,as,bp,...,cs]
    // * COMPLEXITY: Time O(4^n * n), Space O(4^n).
    // =================================================================================
    static List<String> letterCombinationsIterative(String digits) {
        List<String> res = new ArrayList<>();
        if (digits.isEmpty()) return res;
        res.add("");
        for (char d : digits.toCharArray()) {
            List<String> next = new ArrayList<>();
            for (String prefix : res) {
                for (char ch : KEYS[d - '0'].toCharArray()) next.add(prefix + ch);
            }
            res = next;
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println("Backtracking: " + letterCombinations("27"));
        System.out.println("Iterative   : " + letterCombinationsIterative("27"));
    }
}
