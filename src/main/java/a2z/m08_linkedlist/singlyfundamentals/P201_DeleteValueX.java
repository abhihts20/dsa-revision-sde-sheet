package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #201 Delete the element with value X
 * https://takeuforward.org/practice/dsa/delete-the-element-with-value-x
 * =====================================================================================
 *
 * PROBLEM
 *   Delete the FIRST node whose value is X and return the head.
 *     Input : 4 -> 7 -> 1, X = 7  ->  Output: 4 -> 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Same mechanics as deleting the k-th node, but the stopping condition is a VALUE
 *    match instead of a COUNT.
 * 2. Special case: head holds X -> return head.next (or use a dummy node).
 * 3. Approaches at a glance:
 *    | Approach                 | Time | Space |
 *    |--------------------------|------|-------|
 *    | Track prev while walking | O(n) | O(1)  |
 *    | Dummy node               | O(n) | O(1)  |
 * =====================================================================================
 */
public class P201_DeleteValueX {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Walk with prev; bypass the first match
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the head itself has value X, I return head.next. Otherwise I walk with prev
    // ?    and temp; when temp.val equals X, I link prev.next to temp.next and stop, since
    // ?    only the first occurrence is removed. If X isn't present, the list is unchanged.
    // ?    O(n) time, O(1) space."
    //
    // * DRY RUN (4 -> 7 -> 1, X = 7)
    //   head 4 != 7 ; prev=4, temp=7 matches -> 4.next = 1 -> 4 -> 1
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node deleteValue(Node head, int x) {
        if (head == null) return null;
        if (head.val == x) return head.next;         // the head is the match
        Node prev = head, temp = head.next;
        while (temp != null) {
            if (temp.val == x) {
                prev.next = temp.next;               // unlink temp
                break;                               // only the first occurrence
            }
            prev = temp;
            temp = temp.next;
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Dummy node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With a dummy node in front, every real node has a predecessor, so I can look one
    // ?    step ahead from prev: while prev.next isn't the target, advance; then splice it
    // ?    out. No special head case."
    //
    // * DRY RUN (list = 4 -> 7 -> 1, X = 7)
    //   dummy -> 4 -> 7 -> 1, and prev starts at dummy.
    //   prev    | prev.next | prev.next.val == 7 ? | action
    //   dummy   |     4     | 4 != 7               | prev = node 4
    //   node 4  |     7     | MATCH                | loop stops here
    //   prev.next = prev.next.next -> 4.next = 1
    //   -> 4 -> 1, returned as dummy.next.
    //   If X were 4, prev would still be dummy and the same line would set
    //   dummy.next = node 7 — the head changes with no extra code. If X is absent the
    //   walk ends with prev.next == null and the list is returned untouched.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node deleteValueDummy(Node head, int x) {
        Node dummy = new Node(0);
        dummy.next = head;
        Node prev = dummy;
        while (prev.next != null && prev.next.val != x) prev = prev.next;
        if (prev.next != null) prev.next = prev.next.next;   // splice out the match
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
        System.out.println("Prev : " + str(deleteValue(build(4, 7, 1), 7)));        // 4 -> 1
        System.out.println("Dummy: " + str(deleteValueDummy(build(4, 7, 1), 4)));   // 7 -> 1
    }
}
