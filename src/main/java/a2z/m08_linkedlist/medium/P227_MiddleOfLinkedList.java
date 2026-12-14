package a2z.m08_linkedlist.medium;

/**
 * =====================================================================================
 * #227 Find Middle of Linked List
 * https://takeuforward.org/practice/dsa/find-middle-of-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   Return the middle node (the SECOND middle when the length is even).
 *     Input : 1 -> 2 -> 3 -> 4  ->  Output: node 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Count n, then walk n/2 steps: two passes. Tortoise & hare: slow moves
 *    1, fast moves 2; when fast reaches the end, slow is at the middle. One pass."
 * 2. KEY INSIGHT: "fast covers twice the distance of slow, so when fast has covered the
 *    whole list, slow has covered half."
 * 3. Loop condition decides which middle you get:
 *      while (fast != null && fast.next != null) -> SECOND middle for even n
 *      while (fast.next != null && fast.next.next != null) -> FIRST middle
 * 4. Approaches at a glance:
 *    | Approach              | Time  | Space |
 *    |-----------------------|-------|-------|
 *    | Count + walk n/2      | O(1.5n)| O(1) |
 *    | Tortoise & hare       | O(n/2)| O(1)  |
 * =====================================================================================
 */
public class P227_MiddleOfLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Count length, walk n/2 steps
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count the nodes, n, then move n/2 steps from the head. For n = 4 that's 2 steps,
    // ?    landing on the 3rd node, the second middle as required. Two passes."
    //
    // * DRY RUN (list = 1 -> 2 -> 3 -> 4)
    //   First pass counts n = 4. Then the walk takes n / 2 = 2 steps:
    //    i | t before | t after
    //    0 | node 1   | node 2
    //    1 | node 2   | node 3
    //   -> node 3, the SECOND middle, which is what the problem asks for on an even
    //   length. (n = 5 gives n / 2 = 2 steps from node 1, landing on node 3 again —
    //   the single true middle.)
    //   Two passes over the list; the hare-and-tortoise version gets the same node in
    //   one, which is the only reason to prefer it.
    //
    // * COMPLEXITY: Time O(n + n/2), Space O(1).
    // =================================================================================
    static Node middleCount(Node head) {
        int n = 0;
        for (Node t = head; t != null; t = t.next) n++;
        Node t = head;
        for (int i = 0; i < n / 2; i++) t = t.next;
        return t;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: tortoise & hare (slow/fast pointers)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start slow and fast at the head. In each step slow moves one node and fast moves
    // ?    two. When fast reaches the end, meaning it's null or on the last node, slow is at
    // ?    the middle. Looping while fast and fast.next aren't null gives the second middle
    // ?    for even lengths. One pass, O(1) space."
    //
    // * DRY RUN (1 -> 2 -> 3 -> 4)
    //   slow=1 fast=1 -> slow=2 fast=3 -> slow=3 fast=null -> stop -> 3
    // * DRY RUN (1 -> 2 -> 3 -> 4 -> 5): slow 1,2,3 ; fast 1,3,5 (fast.next null) -> 3
    //
    // * COMPLEXITY: Time O(n/2), Space O(1).
    // =================================================================================
    static Node middle(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;                        // 1 step
            fast = fast.next.next;                   // 2 steps
        }
        return slow;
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
        System.out.println("Count : " + middleCount(build(1, 2, 3, 4)).val);          // 3
        System.out.println("Hare  : " + middle(build(1, 2, 3, 4)).val + " " + middle(build(1, 2, 3, 4, 5)).val); // 3 3
    }
}
