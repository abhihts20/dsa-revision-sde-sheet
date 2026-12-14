package a2z.m08_linkedlist.logicbuilding;

/**
 * =====================================================================================
 * #223 Sort a Linked List of 0's 1's and 2's
 * https://takeuforward.org/practice/dsa/sort-a-ll-of-0's-1's-and-2's
 * =====================================================================================
 *
 * PROBLEM
 *   Sort a list containing only 0s, 1s and 2s by RELINKING nodes (no new nodes).
 *     Input : 2 -> 1 -> 0 -> 2 -> 0  ->  Output: 0 -> 0 -> 1 -> 2 -> 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Counting: count 0s/1s/2s and overwrite values, two passes, but that
 *    changes data, which the problem disallows. Optimal: three dummy-headed chains
 *    (zeros, ones, twos); move each node to its chain, then connect zeros -> ones ->
 *    twos. One pass, O(1) extra."
 * 2. Gotcha: "When joining, if the ones chain is empty, zeros must link directly to twos.
 *    And the twos tail's next must be set to null to cut any old link."
 * 3. Approaches at a glance:
 *    | Approach                        | Time | Space | Relinks? |
 *    |---------------------------------|------|-------|----------|
 *    | Count & overwrite values        | O(2n)| O(1)  | no       |
 *    | Three dummy chains              | O(n) | O(1)  | yes      |
 * =====================================================================================
 */
public class P223_Sort012LinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Count and overwrite data
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count the zeros, ones and twos in one pass, then overwrite the node values in a
    // ?    second pass. O(n) time and O(1) space, but it modifies data rather than links,
    // ?    which the problem asks to avoid."
    //
    // * DRY RUN (list = 2 -> 1 -> 0 -> 2 -> 0)
    //   First pass counts: cnt[0] = 2, cnt[1] = 1, cnt[2] = 2.
    //   Second pass overwrites the values in place, in order:
    //    v | c | t lands on node | writes
    //    0 | 0 | node 1          | 0
    //    0 | 1 | node 2          | 0
    //    1 | 0 | node 3          | 1
    //    2 | 0 | node 4          | 2
    //    2 | 1 | node 5          | 2
    //   -> 0 -> 0 -> 1 -> 2 -> 2, with every next pointer untouched.
    //   That is the catch worth saying out loud: this rewrites DATA, not links. If the
    //   nodes carry anything besides val, or the interviewer wants the original nodes
    //   rearranged, only the relinking approach qualifies.
    //
    // * COMPLEXITY: Time O(2n), Space O(1).
    // =================================================================================
    static Node sortByCounting(Node head) {
        int[] cnt = new int[3];
        for (Node t = head; t != null; t = t.next) cnt[t.val]++;
        Node t = head;
        for (int v = 0; v < 3; v++) {
            for (int c = 0; c < cnt[v]; c++) { t.val = v; t = t.next; }
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: three dummy-headed chains
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I create three dummy heads for zeros, ones and twos, with a tail pointer for each.
    // ?    Walking the list once, I append each node to the tail of its chain. Then I connect
    // ?    the chains: the zeros' tail points to the first one, or to the first two if there
    // ?    are no ones; the ones' tail points to the first two; and the twos' tail points to
    // ?    null. The answer starts at zeroDummy.next. One pass, O(1) extra space, and only
    // ?    links change."
    //
    // * DRY RUN (2 -> 1 -> 0 -> 2 -> 0)
    //   2 -> twos: [2]      ; 1 -> ones: [1]   ; 0 -> zeros: [0]
    //   2 -> twos: [2,2]    ; 0 -> zeros: [0,0]
    //   join: zeros [0,0] -> ones [1] -> twos [2,2] -> null
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node sortRelink(Node head) {
        Node zeroD = new Node(-1), oneD = new Node(-1), twoD = new Node(-1);
        Node zero = zeroD, one = oneD, two = twoD;   // tails of each chain
        for (Node t = head; t != null; t = t.next) {
            if (t.val == 0) { zero.next = t; zero = t; }
            else if (t.val == 1) { one.next = t; one = t; }
            else { two.next = t; two = t; }
        }
        zero.next = (oneD.next != null) ? oneD.next : twoD.next;  // skip an empty ones-chain
        one.next = twoD.next;
        two.next = null;                             // terminate the list
        return zeroD.next;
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
        System.out.println("Counting: " + str(sortByCounting(build(2, 1, 0, 2, 0))));   // 0 -> 0 -> 1 -> 2 -> 2
        System.out.println("Relink  : " + str(sortRelink(build(2, 1, 0, 2, 0))));       // 0 -> 0 -> 1 -> 2 -> 2
        System.out.println("No ones : " + str(sortRelink(build(2, 0, 2))));             // 0 -> 2 -> 2
    }
}
