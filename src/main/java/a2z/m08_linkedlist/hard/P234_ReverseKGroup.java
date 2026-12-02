package a2z.m08_linkedlist.hard;

/**
 * =====================================================================================
 * #234 Reverse LL in group of given size K
 * https://takeuforward.org/practice/dsa/reverse-ll-in-group-of-given-size-k
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse nodes in consecutive groups of k (relinking only). A final group with fewer
 *   than k nodes stays as is.
 *     Input : 1 -> 2 -> 3 -> 4 -> 5, k = 3  ->  Output: 3 -> 2 -> 1 -> 4 -> 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Building blocks: (a) find the k-th node from the current position, (b) reverse a
 *    sublist, (c) reconnect the reversed group to the previous group's tail and to the
 *    next group.
 * 2. Iterative plan (Striver):
 *      temp = head, prevLast = null
 *      loop: kth = k-th node from temp; if null -> attach leftover (prevLast.next = temp), stop
 *            nextNode = kth.next ; kth.next = null           (cut the group out)
 *            reverse(temp)  -> kth is the group's new head, temp is its new tail
 *            if temp was head: head = kth  else prevLast.next = kth
 *            prevLast = temp ; temp = nextNode
 * 3. Approaches at a glance:
 *    | Approach              | Time | Space          |
 *    |-----------------------|------|----------------|
 *    | Recursive per group   | O(n) | O(n/k) stack   |
 *    | Iterative (Striver)   | O(n) | O(1)           |
 * =====================================================================================
 */
public class P234_ReverseKGroup {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Recursive: reverse the first k, recurse on the rest
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I check that at least k nodes remain; if not, I return the head unchanged.
    // ?    Otherwise I reverse the first k nodes with the usual three-pointer loop. After
    // ?    that, the original head is the tail of this group, so I set head.next to the
    // ?    result of recursively processing the rest. The new head of the group, prev, is
    // ?    returned. O(n) time, O(n/k) recursion depth."
    //
    // * DRY RUN (1..5, k = 3): reverse [1,2,3] -> 3,2,1 ; 1.next = solve([4,5]) = 4,5 (fewer than k)
    // * COMPLEXITY: Time O(n), Space O(n/k) stack.
    // =================================================================================
    static Node reverseKGroupRecursive(Node head, int k) {
        Node check = head;
        for (int i = 0; i < k; i++) {
            if (check == null) return head;          // fewer than k nodes: leave as is
            check = check.next;
        }
        Node prev = null, cur = head;
        for (int i = 0; i < k; i++) {                // reverse exactly k nodes
            Node nx = cur.next;
            cur.next = prev;
            prev = cur;
            cur = nx;
        }
        head.next = reverseKGroupRecursive(cur, k);  // old head is now the group's tail
        return prev;                                 // new group head
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative with group cut, reverse and reconnect
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively I keep temp at the start of the current group and prevLast at the tail
    // ?    of the previous, already reversed, group. I find the k-th node from temp. If it
    // ?    doesn't exist, I attach the remaining nodes as they are and stop. Otherwise I
    // ?    save nextNode = kth.next, cut the group by setting kth.next = null, and reverse
    // ?    it. kth becomes the group's head and temp its tail. For the first group, head
    // ?    becomes kth; otherwise prevLast.next = kth. Then prevLast = temp and temp moves to
    // ?    nextNode. Each node is reversed once: O(n) time, O(1) space."
    //
    // * DRY RUN (1 -> 2 -> 3 -> 4 -> 5, k = 3)
    //   group 1: temp=1, kth=3, nextNode=4 ; cut ; reverse -> 3->2->1 ; head=3 ; prevLast=1 ; temp=4
    //   group 2: temp=4, kth = null (only 2 left) -> prevLast(1).next = 4 ; stop
    //   -> 3 -> 2 -> 1 -> 4 -> 5
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node reverseKGroup(Node head, int k) {
        Node temp = head, prevLast = null;
        while (temp != null) {
            Node kth = kthNode(temp, k);
            if (kth == null) {                       // incomplete last group
                if (prevLast != null) prevLast.next = temp;
                break;
            }
            Node nextNode = kth.next;                // start of the next group
            kth.next = null;                         // isolate this group
            reverse(temp);                           // kth is now first, temp is last
            if (temp == head) head = kth;            // first group gives the new head
            else prevLast.next = kth;                // connect previous group to this one
            prevLast = temp;
            temp = nextNode;
        }
        return head;
    }

    private static Node kthNode(Node t, int k) {
        for (int i = 1; t != null && i < k; i++) t = t.next;   // move k-1 steps
        return t;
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
        System.out.println("Recursive: " + str(reverseKGroupRecursive(build(1, 2, 3, 4, 5), 3)));   // 3 -> 2 -> 1 -> 4 -> 5
        System.out.println("Iterative: " + str(reverseKGroup(build(1, 2, 3, 4, 5), 3)));            // 3 -> 2 -> 1 -> 4 -> 5
        System.out.println("k=2      : " + str(reverseKGroup(build(1, 2, 3, 4, 5), 2)));            // 2 -> 1 -> 4 -> 3 -> 5
    }
}
