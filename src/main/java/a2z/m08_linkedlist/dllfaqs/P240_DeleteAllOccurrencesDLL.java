package a2z.m08_linkedlist.dllfaqs;

/**
 * =====================================================================================
 * #240 Delete all occurrences of a key in DLL
 * https://takeuforward.org/practice/dsa/delete-all-occurrences-of-a-key-in-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Delete every node whose value equals target and return the head.
 *     Input : 2 <-> 2 <-> 10 <-> 8 <-> 2, target = 2  ->  Output: 10 <-> 8
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. One pass: for each matching node, unlink using its own prev/next (O(1) per delete,
 *    the DLL advantage). If it was the head, move head forward.
 * 2. Gotcha: save `next` BEFORE unlinking, since the node's pointers get cleared.
 * 3. Approaches at a glance:
 *    | Approach                    | Time | Space |
 *    |-----------------------------|------|-------|
 *    | Build a new list of keepers | O(n) | O(n)  |
 *    | In-place unlinking          | O(n) | O(1)  |
 * =====================================================================================
 */
public class P240_DeleteAllOccurrencesDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Build a fresh list of non-matching values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The simplest approach creates a new DLL containing only nodes whose value isn't
    // ?    the target. O(n) time but O(n) extra space."
    //
    // * DRY RUN (list = 2 <-> 2 <-> 10 <-> 8 <-> 2, target = 2)
    //    t  | t.val == 2 ? | action                | new list so far
    //    2  | yes          | skipped               | (empty)
    //    2  | yes          | skipped               | (empty)
    //   10  | no           | fresh node, newHead   | 10
    //    8  | no           | fresh node, linked    | 10 <-> 8
    //    2  | yes          | skipped               | 10 <-> 8
    //   -> 10 <-> 8, with prev wired on each append (n.prev = tail) so the copy is a
    //   genuine doubly linked list and not just a forward chain.
    //   The cost is that it allocates a whole second list and leaves the original
    //   intact, where the in-place version only re-points two fields per deletion.
    //   An all-matching input returns null, which is the correct empty list.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static Node deleteAllCopy(Node head, int target) {
        Node newHead = null, tail = null;
        for (Node t = head; t != null; t = t.next) {
            if (t.val == target) continue;
            Node n = new Node(t.val);
            if (newHead == null) newHead = n;
            else { tail.next = n; n.prev = tail; }
            tail = n;
        }
        return newHead;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: unlink matches in place
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk with temp. When temp matches, I first save nextNode = temp.next. If temp
    // ?    is the head, the head moves to nextNode. Then I link temp.prev and nextNode to
    // ?    each other, guarding against nulls at either end, and clear temp's own pointers.
    // ?    I continue from nextNode. Each deletion is O(1) because the node knows both
    // ?    neighbours, so the whole pass is O(n) with O(1) extra space."
    //
    // * DRY RUN (2 <-> 2 <-> 10 <-> 8 <-> 2, target 2)
    //   2 (head) -> head = 2' ; 2' (head) -> head = 10 ; 10 keep ; 8 keep ;
    //   2 (tail) -> 8.next = null      -> 10 <-> 8
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node deleteAll(Node head, int target) {
        Node temp = head;
        while (temp != null) {
            Node nextNode = temp.next;               // save before unlinking
            if (temp.val == target) {
                if (temp == head) head = nextNode;   // deleting the head
                Node back = temp.prev;
                if (back != null) back.next = nextNode;
                if (nextNode != null) nextNode.prev = back;
                temp.next = temp.prev = null;
            }
            temp = nextNode;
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
        System.out.println("Copy    : " + str(deleteAllCopy(build(2, 2, 10, 8, 2), 2)));   // 10 <-> 8
        System.out.println("In place: " + str(deleteAll(build(2, 2, 10, 8, 2), 2)));       // 10 <-> 8
    }
}
