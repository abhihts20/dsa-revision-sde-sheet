package patterns.t10_stackqueue;

import java.util.TreeSet;

/**
 * =====================================================================================
 * Q02 Remove Duplicate Letters              PATTERN: monotonic stack + lexicographic greedy
 * (LeetCode 316 / 1081)
 * =====================================================================================
 *
 * PROBLEM
 *   Remove duplicates so every letter appears once and the result is the lexicographically
 *   SMALLEST possible (it must stay a subsequence).
 *     "bcabc" -> "abc"      "cbacdcbc" -> "acdb"
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Lexicographically smallest subsequence" is the same family as Remove K Digits (#307):
 * keep an increasing stack, and pop a larger top when a smaller char comes, but here ONLY
 * if the popped letter appears again later (we must keep one copy of each letter). Skip
 * letters already in the stack.
 *
 * | Approach                                        | Time        | Space |
 * |-------------------------------------------------|-------------|-------|
 * | Greedy by picking the smallest valid next letter (repeated scans) | O(26 * 26 * n) | O(26) |
 * | Optimal: monotonic stack with last-occurrence   | O(n)        | O(26) |
 * =====================================================================================
 */
public class Q02_RemoveDuplicateLetters {

    // =================================================================================
    // * APPROACH 1 — Character-by-character greedy (recursive suffix)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The first character of the answer is the smallest letter c such that the suffix
    // ?    starting at c's first occurrence still contains every distinct letter. Choose it,
    // ?    remove all c's from that suffix, and recurse. Each step scans O(n), and there are
    // ?    at most 26 steps (with up to 26 candidates)."
    // =================================================================================
    static String greedy(String s) {
        if (s.isEmpty()) return "";
        TreeSet<Character> letters = new TreeSet<>();
        for (char c : s.toCharArray()) letters.add(c);
        for (char c : letters) {
            int pos = s.indexOf(c);
            String suffix = s.substring(pos);
            boolean allPresent = true;
            for (char d : letters) if (suffix.indexOf(d) < 0) { allPresent = false; break; }
            if (allPresent) return c + greedy(suffix.substring(1).replace(String.valueOf(c), ""));
        }
        return "";
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: monotonic stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "last[c] = the last index of c. I build the answer in a stack (StringBuilder) and
    // ?    inStack[] marks the letters already chosen. For each char c: if it's already in
    // ?    the stack, skip it. Otherwise, while the top is greater than c and the top letter
    // ?    appears again later (last[top] > i), pop it, since we can take it later in a
    // ?    better position. Then push c. O(n)."
    //
    // * DRY RUN ("cbacdcbc")
    //   c ; b pops c (c appears later) -> b ; a pops b -> a ; c -> ac ; d -> acd ;
    //   c in stack skip ; b: d > b but d doesn't appear later -> push -> acdb ; c skip -> "acdb"
    // * COMPLEXITY: Time O(n), Space O(26).
    // =================================================================================
    static String optimal(String s) {
        int[] last = new int[26];
        for (int i = 0; i < s.length(); i++) last[s.charAt(i) - 'a'] = i;
        boolean[] inStack = new boolean[26];
        StringBuilder st = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStack[c - 'a']) continue;
            while (st.length() > 0) {
                char top = st.charAt(st.length() - 1);
                if (top > c && last[top - 'a'] > i) {   // a smaller char can go first; top comes again later
                    st.deleteCharAt(st.length() - 1);
                    inStack[top - 'a'] = false;
                } else break;
            }
            st.append(c);
            inStack[c - 'a'] = true;
        }
        return st.toString();
    }

    public static void main(String[] args) {
        for (String s : new String[]{"bcabc", "cbacdcbc", "abacb"})
            System.out.print(greedy(s) + "/" + optimal(s) + " ");   // abc acdb abc
        System.out.println();
    }
}
