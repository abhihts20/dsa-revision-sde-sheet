package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #213 Delete Kth Element of Doubly Linked List
 * https://takeuforward.org/practice/dsa/delete-kth-element-of-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Remove the k-th node (1-based) and return the head.
 *     Input : 7 <-> 3 <-> 5 <-> 1, k = 3  ->  Output: 7 <-> 3 <-> 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Walk to the k-th node (call it target). Let back = target.prev, front = target.next.
 * 2. FOUR cases (say them; this is what the interviewer checks):
 *      back == null && front == null -> only node     -> return null
 *      back == null                  -> it's the head  -> front.prev = null, head = front
 *      front == null                 -> it's the tail  -> back.next = null
 *      otherwise                     -> middle node    -> back.next = front, front.prev = back
 * 3. Complexity: Time O(k), Space O(1).
 * =====================================================================================
 */
public class P213_DeleteKthDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — locate the k-th node, then handle the 4 cases
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk to the k-th node. Then I look at its neighbours. If both are null, it's
    // ?    the only node and the list becomes empty. If there's no previous node, it's the
    // ?    head: the next node becomes the head and its prev is cleared. If there's no next
    // ?    node, it's the tail: the previous node's next is cleared. Otherwise I connect
    // ?    the previous and next nodes to each other. Finally I clear the removed node's
    // ?    own pointers. O(k) time."
    //
    // * DRY RUN (7 <-> 3 <-> 5 <-> 1, k = 3)
    //   target = 5, back = 3, front = 1 -> middle case -> 3.next = 1, 1.prev = 3
    //   -> 7 <-> 3 <-> 1
    //
    // * COMPLEXITY: Time O(k), Space O(1).
    // =================================================================================
    static Node deleteKth(Node head, int k) {
        Node target = head;
        for (int cnt = 1; target != null && cnt < k; cnt++) target = target.next;
        if (target == null) return head;             // k larger than the length
        Node back = target.prev, front = target.next;
        if (back == null && front == null) return null;          // single node
        if (back == null) {                                      // deleting the head
            front.prev = null;
            target.next = null;
            return front;
        }
        if (front == null) {                                     // deleting the tail
            back.next = null;
            target.prev = null;
            return head;
        }
        back.next = front;                                       // deleting a middle node
        front.prev = back;
        target.next = target.prev = null;
        return head;
    }

    // Builds a DLL from an array (used by main and by #211 itself).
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
        System.out.println(str(deleteKth(build(7, 3, 5, 1), 3)));   // 7 <-> 3 <-> 1
        System.out.println(str(deleteKth(build(7, 3, 5, 1), 1)));   // 3 <-> 5 <-> 1
        System.out.println(str(deleteKth(build(7, 3, 5, 1), 4)));   // 7 <-> 3 <-> 5
    }
}
