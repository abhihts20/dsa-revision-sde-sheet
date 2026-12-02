package patterns.t05_strings;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q03 Decode String                         PATTERN: stack for nested structure
 * (LeetCode 394)
 * =====================================================================================
 *
 * PROBLEM
 *   k[encoded] means encoded repeated k times; brackets can nest.
 *     "3[a]2[bc]" -> "aaabcbc"      "3[a2[c]]" -> "accaccacc"
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * NESTING means the innermost bracket must be resolved first, which is LIFO: a stack (or
 * recursion, which uses the call stack). On '[' save the current context (string built so
 * far + repeat count); on ']' finish the inner string and merge it into the saved context.
 *
 * | Approach                          | Time          | Space          |
 * |-----------------------------------|---------------|----------------|
 * | Recursion (descent parser)        | O(output)     | O(depth)       |
 * | Two stacks (iterative)            | O(output)     | O(depth + out) |
 * There's no slower "brute" worth writing; both are linear in the output size.
 * =====================================================================================
 */
public class Q03_DecodeString {

    // =================================================================================
    // * APPROACH 1 — Recursive descent
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "decode() reads until ']' or the end: letters are appended; digits form k; on '['
    // ?    I recursively decode the inner part (which consumes up to the matching ']') and
    // ?    append it k times. A shared index walks the string once."
    // =================================================================================
    private static int pos;

    static String recursive(String s) {
        pos = 0;
        return decode(s);
    }

    private static String decode(String s) {
        StringBuilder sb = new StringBuilder();
        int k = 0;
        while (pos < s.length()) {
            char c = s.charAt(pos++);
            if (Character.isDigit(c)) k = k * 10 + (c - '0');        // multi-digit counts
            else if (c == '[') {
                String inner = decode(s);                         // returns after the matching ']'
                sb.append(inner.repeat(k));
                k = 0;
            } else if (c == ']') return sb.toString();
            else sb.append(c);
        }
        return sb.toString();
    }

    // =================================================================================
    // * APPROACH 2 — Two stacks (counts and partial strings)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "cur is the string being built at the current depth, and k the pending number.
    // ?    '[' : push k and cur, then reset both (start a new inner context).
    // ?    ']' : pop the count and the previous string: cur = prev + cur * count.
    // ?    Letters append to cur. One pass."
    //
    // * DRY RUN ("3[a2[c]]")
    //   '3' k=3 ; '[' push(3, "") ; 'a' cur "a" ; '2' k=2 ; '[' push(2, "a") cur ""
    //   'c' cur "c" ; ']' pop -> "a" + "cc" = "acc" ; ']' pop -> "" + "acc"*3 = "accaccacc"
    // * COMPLEXITY: Time O(output length), Space O(output length).
    // =================================================================================
    static String iterative(String s) {
        Deque<Integer> counts = new ArrayDeque<>();
        Deque<StringBuilder> strs = new ArrayDeque<>();
        StringBuilder cur = new StringBuilder();
        int k = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) k = k * 10 + (c - '0');
            else if (c == '[') {
                counts.push(k);
                strs.push(cur);
                cur = new StringBuilder();
                k = 0;
            } else if (c == ']') {
                StringBuilder prev = strs.pop();
                prev.append(cur.toString().repeat(counts.pop()));
                cur = prev;
            } else cur.append(c);
        }
        return cur.toString();
    }

    public static void main(String[] args) {
        for (String s : new String[]{"3[a]2[bc]", "3[a2[c]]", "2[abc]3[cd]ef", "10[x]"})
            System.out.println(recursive(s) + " " + iterative(s));
    }
}
