package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #21 Pattern 9 — Diamond (pyramid + inverted pyramid)
 * https://takeuforward.org/practice/dsa/pattern-9
 * =====================================================================================
 *
 * PROBLEM
 *   Print Pattern 7 followed by Pattern 8; the widest row appears twice.
 *     n = 2  ->   *
 *                ***
 *                ***
 *                 *
 *
 * KEY IDEA: "Decompose a complex pattern into patterns you already know."
 *
 * ROW TABLE (n = 2): rows 0..3 -> level = 1, 2, 2, 1 ; spaces = n - level ; stars = 2*level - 1
 * =====================================================================================
 */
public class P021_Pattern9 {

    // =================================================================================
    // * APPROACH 1 — Compose two known patterns
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This is just the pyramid from Pattern 7 stacked on the inverted pyramid from
    // ?    Pattern 8. I reuse both loops one after the other. 2n rows, each up to 2n-1
    // ?    wide: O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 2)
    //   upper: i=1 -> " *", i=2 -> "***"
    //   lower: i=0 -> "***", i=1 -> " *"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printComposed(int n) {
        for (int i = 1; i <= n; i++) {                              // upper half (Pattern 7)
            for (int s = 0; s < n - i; s++) System.out.print(" ");
            for (int k = 0; k < 2 * i - 1; k++) System.out.print("*");
            System.out.println();
        }
        for (int i = 0; i < n; i++) {                               // lower half (Pattern 8)
            for (int s = 0; s < i; s++) System.out.print(" ");
            for (int k = 0; k < 2 * (n - i) - 1; k++) System.out.print("*");
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — One loop over 2n rows with a mirrored "level"
    // =================================================================================
    // ? INTUITION
    // ?   level = r < n ? r + 1 : 2n - r  gives 1, 2, ..., n, n, ..., 2, 1.
    // ?   Then spaces = n - level and stars = 2*level - 1 for every row.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can also use a single loop over 2n rows. I compute a 'level' that climbs from
    // ?    1 to n and then mirrors back down. Spaces and stars both come from that level
    // ?    with Pattern 7's formulas. This mirrored-index trick works for any symmetric
    // ?    pattern."
    //
    // * DRY RUN (n = 2): r=0 level 1 " *" ; r=1 level 2 "***" ; r=2 level 2 "***" ; r=3 level 1 " *"
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printSingleLoop(int n) {
        StringBuilder out = new StringBuilder();
        for (int r = 0; r < 2 * n; r++) {
            int level = r < n ? r + 1 : 2 * n - r;  // 1..n then n..1
            out.append(" ".repeat(n - level)).append("*".repeat(2 * level - 1)).append('\n');
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printComposed(3);
        System.out.println("--");
        printSingleLoop(3);
    }
}
