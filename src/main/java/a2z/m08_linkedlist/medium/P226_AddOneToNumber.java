package a2z.m08_linkedlist.medium;

/**
 * =====================================================================================
 * #226 Add one to a number represented by LL
 * https://takeuforward.org/practice/dsa/add-one-to-a-number-represented-by-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Digits are stored from MOST to least significant. Add 1 and return the list.
 *     Input : 9 -> 9  ->  Output: 1 -> 0 -> 0
 *     Input : 1 -> 2 -> 9 -> Output: 1 -> 3 -> 0
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The issue: "Addition starts at the LAST digit, but the list only goes forward."
 * 2. Progression: "Reverse the list, add 1 with carry, reverse back: three passes,
 *    O(1) space. Recursion reaches the tail first and returns the carry upward: one
 *    pass, O(n) stack."
 * 3. Final carry: if the carry survives past the head (all 9s), prepend a new node 1.
 * 4. Approaches at a glance:
 *    | Approach                    | Time | Space        |
 *    |-----------------------------|------|--------------|
 *    | Reverse, add, reverse back  | O(3n)| O(1)         |
 *    | Recursion (carry upward)    | O(n) | O(n) stack   |
 * =====================================================================================
 */
public class P226_AddOneToNumber {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Reverse, add with carry, reverse back
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I reverse the list so the least significant digit comes first. Then I walk with
    // ?    carry = 1: each digit becomes (digit + carry) % 10 and carry becomes the quotient.
    // ?    I can stop early once the carry is 0. If the carry remains after the last digit,
    // ?    I append a node 1. Finally I reverse back. Three linear passes, O(1) extra space."
    //
    // * DRY RUN (9 -> 9): reverse 9 -> 9 ; 9+1=10 -> 0 carry 1 ; 9+1=10 -> 0 carry 1 ;
    //   append 1 -> 0 -> 0 -> 1 ; reverse -> 1 -> 0 -> 0
    //
    // * COMPLEXITY: Time O(3n), Space O(1).
    // =================================================================================
    static Node addOneReverse(Node head) {
        head = reverse(head);
        Node t = head, last = null;
        int carry = 1;
        while (t != null && carry > 0) {
            int sum = t.val + carry;
            t.val = sum % 10;
            carry = sum / 10;
            last = t;
            t = t.next;
        }
        if (carry > 0) last.next = new Node(carry);  // all digits were 9
        return reverse(head);
    }

    private static Node reverse(Node head) {
        Node prev = null;
        while (head != null) {
            Node nx = head.next;
            head.next = prev;
            prev = head;
            head = nx;
        }
        return prev;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (one pass): recursion returns the carry
    // =================================================================================
    // ? INTUITION
    // ?   addCarry(node) = carry produced by adding 1 to the number formed from node to the
    // ?   end. Base: null returns 1 (the "+1" injected at the end). Each node adds the
    // ?   carry returned from the rest, keeps the digit, and returns its own carry upward.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With recursion I can process from the last digit backward without reversing. The
    // ?    helper returns the carry: for null it returns 1, which is the 1 being added. Each
    // ?    node adds the carry from its right side, stores sum % 10, and returns sum / 10.
    // ?    If the head returns a carry of 1, I create a new head node with value 1. One
    // ?    pass, O(n) recursion stack."
    //
    // * DRY RUN (1 -> 2 -> 9)
    //   carry(null) = 1
    //   node 9: 9+1 = 10 -> 0, return 1
    //   node 2: 2+1 = 3  -> 3, return 0
    //   node 1: 1+0 = 1  -> 1, return 0     -> 1 -> 3 -> 0
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static Node addOne(Node head) {
        int carry = addCarry(head);
        if (carry == 1) {                            // e.g. 999 + 1 = 1000
            Node node = new Node(1);
            node.next = head;
            return node;
        }
        return head;
    }

    private static int addCarry(Node node) {
        if (node == null) return 1;                  // the "+1"
        int sum = node.val + addCarry(node.next);
        node.val = sum % 10;
        return sum / 10;                             // carry for the node on the left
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
        System.out.println("Reverse  : " + str(addOneReverse(build(9, 9))) + " | " + str(addOneReverse(build(1, 2, 9)))); // 1->0->0 | 1->3->0
        System.out.println("Recursion: " + str(addOne(build(9, 9))) + " | " + str(addOne(build(1, 2, 9))));               // 1->0->0 | 1->3->0
    }
}
