package a2z.m19_stringsadvanced;

/**
 * =====================================================================================
 * #500 Count and say
 * https://takeuforward.org/practice/dsa/count-and-say
 * =====================================================================================
 *
 * PROBLEM
 *   term(1) = "1"; each next term reads the previous one as run-length pairs.
 *     n = 5 -> "111221"   (1, 11, 21, 1211, 111221)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is pure simulation; no trick beats generating each term. Each step is run-length
 *  encoding: count consecutive equal digits and append count + digit.
 *  Recursive and iterative versions are both O(sum of term lengths), and the terms grow by
 *  ~30% each step (Conway's constant ~1.30)."
 * =====================================================================================
 */
public class P500_CountAndSay {

    // =================================================================================
    // * APPROACH 1 — Recursive
    // =================================================================================
    static String recursive(int n) {
        if (n == 1) return "1";
        return say(recursive(n - 1));
    }

    // =================================================================================
    // * APPROACH 2 — Iterative
    // =================================================================================
    // * DRY RUN: "1" -> one 1 -> "11" -> two 1s -> "21" -> one 2, one 1 -> "1211" -> "111221"
    // =================================================================================
    static String iterative(int n) {
        String cur = "1";
        for (int i = 2; i <= n; i++) cur = say(cur);
        return cur;
    }

    private static String say(String s) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            int j = i;
            while (j < s.length() && s.charAt(j) == s.charAt(i)) j++;   // extend the run
            sb.append(j - i).append(s.charAt(i));
            i = j;
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println(recursive(5) + " " + iterative(5));   // 111221 111221
    }
}
