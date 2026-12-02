package a2z.m10_greedy;

/**
 * =====================================================================================
 * #260 Lemonade Change
 * https://takeuforward.org/practice/dsa/lemonade-change
 * =====================================================================================
 *
 * PROBLEM
 *   Lemonade costs $5. Customers pay with $5, $10 or $20, in order; you start with no
 *   change. Return true if you can give everyone correct change.
 *     [5, 5, 10, 10, 20]  ->  false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Only $5 and $10 bills are useful as change ($20s are never given back).
 * 2. KEY GREEDY CHOICE: "For a $20 (need $15 change), prefer one $10 + one $5 over three
 *    $5s. $5 bills are more versatile (they're needed for both $10 and $20 customers),
 *    so keep them when possible."
 * Complexity: Time O(n), Space O(1).
 * =====================================================================================
 */
public class P260_LemonadeChange {

    // =================================================================================
    // * APPROACH — count $5 and $10 bills, greedy change for $20 (optimal)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I track how many $5 and $10 bills I have. For a $5, I just take it. For a $10, I
    // ?    need to give back a $5, and if I have none, I fail. For a $20, I need $15: I
    // ?    prefer one $10 plus one $5, since $5s are more flexible; otherwise three $5s;
    // ?    otherwise I fail. One pass, O(n) time, O(1) space."
    //
    // * DRY RUN ([5, 5, 10, 10, 20])
    //   bill | action                 | fives tens
    //    5   | keep                   |   1    0
    //    5   | keep                   |   2    0
    //   10   | give 5                 |   1    1
    //   10   | give 5                 |   0    2
    //   20   | need 10+5: no 5; 5+5+5: no -> false
    //
    // WHY GREEDY IS SAFE
    //   A $10 can only serve $20 customers, while a $5 serves both $10 and $20 customers.
    //   Spending a $10 when possible never reduces future options.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean lemonadeChange(int[] bills) {
        int fives = 0, tens = 0;
        for (int b : bills) {
            if (b == 5) {
                fives++;
            } else if (b == 10) {
                if (fives == 0) return false;        // can't return $5
                fives--;
                tens++;
            } else {                                 // $20 -> return $15
                if (tens > 0 && fives > 0) {         // prefer 10 + 5 (keep the flexible fives)
                    tens--;
                    fives--;
                } else if (fives >= 3) {
                    fives -= 3;
                } else {
                    return false;
                }
            }
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println(lemonadeChange(new int[]{5, 5, 10, 10, 20}) + " " + lemonadeChange(new int[]{5, 5, 5, 10, 20})); // false true
    }
}
