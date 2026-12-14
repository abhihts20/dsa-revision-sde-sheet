package a2z.m08_linkedlist.dllfaqs;

/**
 * =====================================================================================
 * #241 Remove duplicates from sorted DLL
 * https://takeuforward.org/practice/dsa/remove-duplicated-from-sorted-dll
 * =====================================================================================
 *
 * PROBLEM
 *   In a SORTED DLL, remove repeated values so each value appears once.
 *     Input : 1 <-> 1 <-> 1 <-> 2 <-> 3 <-> 3  ->  Output: 1 <-> 2 <-> 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Sorted means duplicates are adjacent. For each node, skip forward past
 * all nodes with the same value (nextDistinct), then link node <-> nextDistinct in both
 * directions." Time O(n), Space O(1). (A HashSet works for unsorted lists, O(n) space.)
 * =====================================================================================
 */
public class P241_RemoveDuplicatesSortedDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — HashSet of seen values (works even if unsorted)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the list with a set of seen values. A node whose value is already in the
    // ?    set is unlinked using its prev and next. O(n) time, O(n) space. It ignores
    // ?    sortedness."
    //
    // * DRY RUN (list = 1 <-> 1 <-> 1 <-> 2 <-> 3 <-> 3)
    //   nx is read BEFORE any unlinking, so the walk still has somewhere to go after
    //   the current node is spliced out.
    //    t | seen before   | seen.add(t.val) | action
    //    1 | {}            | true (new)      | keep
    //    1 | {1}           | FALSE           | unlink: prev.next = nx, nx.prev = prev
    //    1 | {1}           | FALSE           | unlink
    //    2 | {1}           | true (new)      | keep
    //    3 | {1, 2}        | true (new)      | keep
    //    3 | {1, 2, 3}     | FALSE           | unlink
    //   -> 1 <-> 2 <-> 3.
    //   t.prev is dereferenced without a null check, which is safe only because the
    //   FIRST node can never be a duplicate — the set is empty when it is visited, so
    //   any node that fails add() must have a predecessor. Worth saying out loud, as
    //   it is exactly the kind of line an interviewer probes.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static Node removeDupHash(Node head) {
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        Node t = head;
        while (t != null) {
            Node nx = t.next;
            if (!seen.add(t.val)) {                  // duplicate -> unlink
                t.prev.next = nx;                    // prev exists: the first copy came earlier
                if (nx != null) nx.prev = t.prev;
            }
            t = nx;
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: skip runs of equal values (uses sortedness)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the list is sorted, equal values are consecutive. For the current node I
    // ?    move a pointer forward while it has the same value, which finds the next distinct
    // ?    node. I link current.next to it and, if it exists, its prev back to current. Then
    // ?    I move current to that node. Every node is visited once: O(n) time, O(1) space."
    //
    // * DRY RUN (1 <-> 1 <-> 1 <-> 2 <-> 3 <-> 3)
    //   cur=1: skip 1,1 -> nextDistinct=2 ; link 1 <-> 2
    //   cur=2: next is 3 (distinct)      ; link 2 <-> 3
    //   cur=3: skip 3 -> null            ; 3.next = null
    //   -> 1 <-> 2 <-> 3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node removeDuplicates(Node head) {
        Node cur = head;
        while (cur != null) {
            Node nextDistinct = cur.next;
            while (nextDistinct != null && nextDistinct.val == cur.val) nextDistinct = nextDistinct.next;
            cur.next = nextDistinct;                 // skip the whole run of duplicates
            if (nextDistinct != null) nextDistinct.prev = cur;
            cur = nextDistinct;
        }
        return head;
    }

    // Builds a DLL from an array (used by main).
    static Node build(int... vals) {
        Node head = null, tail = null;
        for (int v : vals) {
            Node n = new Node(v);
            if (head == null) head = n;
            else { tail.next = n; n.prev = tail; }
            tail = n;
        }
        return head;
    }

    // Prints forward and verifies prev links by walking backward from the tail.
    static String str(Node h) {
        if (h == null) return "(empty)";
        StringBuilder sb = new StringBuilder();
        Node t = h, last = null;
        for (; t != null; last = t, t = t.next) sb.append(t.val).append(t.next != null ? " <-> " : "");
        StringBuilder back = new StringBuilder();
        for (Node b = last; b != null; b = b.prev) back.append(b.val).append(b.prev != null ? "," : "");
        return sb + "   (backward: " + back + ")";
    }

    public static void main(String[] args) {
        System.out.println("HashSet: " + str(removeDupHash(build(1, 1, 1, 2, 3, 3))));      // 1 <-> 2 <-> 3
        System.out.println("Sorted : " + str(removeDuplicates(build(1, 1, 1, 2, 3, 3))));   // 1 <-> 2 <-> 3
    }
}
