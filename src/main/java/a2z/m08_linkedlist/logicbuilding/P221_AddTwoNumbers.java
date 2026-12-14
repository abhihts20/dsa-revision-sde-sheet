package a2z.m08_linkedlist.logicbuilding;

/**
 * =====================================================================================
 * #221 Add two numbers in Linked List
 * https://takeuforward.org/practice/dsa/add-two-numbers-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Two lists store non-negative integers with digits in REVERSE order (ones digit
 *   first). Return their sum as a list, also reversed.
 *     Input : 2 -> 4 -> 3  (342),  5 -> 6 -> 4  (465)
 *     Output: 7 -> 0 -> 8  (807)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why NOT convert to integers: "The numbers can have hundreds of digits and overflow
 *    a long. Simulate grade-school addition instead."
 * 2. KEY INSIGHT: "Reverse order is a gift: the heads are the ONES digits, exactly where
 *    addition starts. Walk both lists together carrying the carry."
 * 3. Details: lists may differ in length; a final carry creates an extra node
 *    (99 + 1 = 100). A dummy head avoids special-casing the first node.
 * 4. Approaches at a glance:
 *    | Approach                      | Time          | Space        |
 *    |-------------------------------|---------------|--------------|
 *    | Convert to numbers (BROKEN)   | O(n+m)        | overflow!    |
 *    | Digit-by-digit with carry     | O(max(n,m))   | O(max(n,m)) result |
 * =====================================================================================
 */
public class P221_AddTwoNumbers {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — (Anti-pattern) convert to numbers — shown to explain why it fails
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A first thought is to rebuild both numbers, add them, and convert back. That
    // ?    breaks as soon as a list has more than about 18 digits, since a long overflows.
    // ?    So I'll add digit by digit instead, which works for any length."
    //
    // * DRY RUN (a = 2 -> 4 -> 3 is 342, b = 5 -> 6 -> 4 is 465)
    //   Both lists store digits least-significant first, so toNumber reads them back
    //   into plain integers: 342 and 465. x = 342 + 465 = 807.
    //    x before | x % 10 -> node | x /= 10
    //      807    |       7        |   80
    //       80    |       0        |    8
    //        8    |       8        |    0 -> loop ends
    //   -> 7 -> 0 -> 8, the right answer for THIS input.
    //   Why it is still an anti-pattern: the problem allows lists of 100 digits, and
    //   342-digit sums do not fit in a long at all (long tops out around 9.2e18, i.e.
    //   19 digits), so this silently overflows the moment the input is realistic. The
    //   digit-wise walk has no such ceiling.
    //
    // * COMPLEXITY: Time O(n+m) but WRONG for long inputs.
    // =================================================================================
    static Node addViaNumbers(Node a, Node b) {
        long x = toNumber(a) + toNumber(b);
        Node dummy = new Node(0), t = dummy;
        if (x == 0) return new Node(0);
        while (x > 0) {
            t.next = new Node((int) (x % 10));
            t = t.next;
            x /= 10;
        }
        return dummy.next;
    }

    private static long toNumber(Node h) {
        long num = 0, place = 1;
        for (Node t = h; t != null; t = t.next, place *= 10) num += t.val * place;
        return num;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: elementary-school addition with carry
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk both lists at the same time with a carry starting at 0. At each step the
    // ?    sum is carry plus the current digits, treating a missing digit as 0 if one list
    // ?    is shorter. I append sum % 10 as a new node and carry sum / 10 forward. I keep
    // ?    going while either list has nodes or the carry is non-zero, which handles a final
    // ?    carry like 5 + 5 = 10. A dummy head makes appending uniform. O(max(n, m)) time."
    //
    // * DRY RUN (2->4->3) + (5->6->4)
    //   step | d1 d2 carry | sum | node | carry'
    //    1   | 2  5   0    |  7  |  7   |  0
    //    2   | 4  6   0    | 10  |  0   |  1
    //    3   | 3  4   1    |  8  |  8   |  0
    //   -> 7 -> 0 -> 8
    //
    // * COMPLEXITY: Time O(max(n, m)), Space O(max(n, m)) for the result (O(1) extra).
    // =================================================================================
    static Node addTwoNumbers(Node l1, Node l2) {
        Node dummy = new Node(-1), tail = dummy;
        int carry = 0;
        while (l1 != null || l2 != null || carry != 0) {
            int sum = carry;
            if (l1 != null) { sum += l1.val; l1 = l1.next; }
            if (l2 != null) { sum += l2.val; l2 = l2.next; }
            tail.next = new Node(sum % 10);          // current digit
            tail = tail.next;
            carry = sum / 10;                        // carry to the next place
        }
        return dummy.next;
    }

    static Node build(int... vals) {
        Node dummy = new Node(0), t = dummy;
        for (int v : vals) { t.next = new Node(v); t = t.next; }
        return dummy.next;
    }

    static String str(Node h) {
        StringBuilder sb = new StringBuilder();
        for (Node t = h; t != null; t = t.next) sb.append(t.val).append(t.next != null ? " -> " : "");
        return sb.length() == 0 ? "(empty)" : sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("Via numbers: " + str(addViaNumbers(build(2, 4, 3), build(5, 6, 4))));   // 7 -> 0 -> 8
        System.out.println("Digit-wise : " + str(addTwoNumbers(build(2, 4, 3), build(5, 6, 4))));   // 7 -> 0 -> 8
        System.out.println("Carry out  : " + str(addTwoNumbers(build(9, 9), build(1))));             // 0 -> 0 -> 1
    }
}
