package a2z.m08_linkedlist.medium;

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #231 Detect a loop in LL
 * https://takeuforward.org/practice/dsa/detect-a-loop-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if following next pointers ever revisits a node (the list has a cycle).
 *     3 -> 2 -> 0 -> -4, with -4 linking back to 2  ->  true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "HashSet of visited NODES: O(n) time and space. Floyd's tortoise and
 *    hare: O(n) time, O(1) space."
 * 2. KEY INSIGHT (Floyd): "If there's a cycle, once both pointers are inside it, fast
 *    gains ONE node on slow every step (the gap shrinks by 1), so it must catch slow
 *    within one lap. If there's no cycle, fast reaches null."
 * 3. Approaches at a glance:
 *    | Approach          | Time | Space |
 *    |-------------------|------|-------|
 *    | HashSet of nodes  | O(n) | O(n)  |
 *    | Floyd's algorithm | O(n) | O(1)  |
 * =====================================================================================
 */
public class P231_DetectLoop {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — HashSet of visited nodes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the list storing each node reference in a set. If I reach a node already
    // ?    in the set, there's a loop; if I reach null, there isn't. Note that I store nodes,
    // ?    not values, since values can repeat. O(n) time and space."
    //
    // * DRY RUN (list = 3 -> 2 -> 0 -> -4, with -4.next pointing back at the node 2)
    //    t  | seen before      | seen.add(t) | action
    //    3  | {}               | true (new)  | keep walking
    //    2  | {3}              | true (new)  | keep walking
    //    0  | {3, 2}           | true (new)  | keep walking
    //   -4  | {3, 2, 0}        | true (new)  | keep walking -> next is the node 2 again
    //    2  | {3, 2, 0, -4}    | FALSE       | already seen -> return true
    //   add() returning false is the whole detection: it reports "was already present"
    //   without a second lookup. On a list with no loop the walk simply reaches null
    //   and returns false (1 -> 2 -> 3 adds three nodes and stops).
    //   The cost is an O(n) set; Floyd's two pointers decide the same question in O(1).
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean hasLoopHash(Node head) {
        Set<Node> seen = new HashSet<>();
        for (Node t = head; t != null; t = t.next) {
            if (!seen.add(t)) return true;           // add() returns false if already present
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Floyd's tortoise & hare
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Slow moves one step and fast moves two. If fast or fast.next becomes null, the
    // ?    list ends, so there's no loop. If there's a loop, both pointers eventually enter
    // ?    it, and from then on the distance between them shrinks by exactly one each step,
    // ?    so they must meet. When slow == fast, I return true. O(n) time, O(1) space."
    //
    // * DRY RUN (3 -> 2 -> 0 -> -4 -> back to 2)
    //   step | slow | fast
    //    0   |  3   |  3
    //    1   |  2   |  0
    //    2   |  0   |  2
    //    3   | -4   | -4   -> meet -> true
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean hasLoop(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) return true;           // fast lapped slow inside the cycle
        }
        return false;                                // fast fell off the end
    }

    // Builds a list and links the tail back to the node at index pos (pos = -1: no cycle).
    static Node buildWithCycle(int pos, int... vals) {
        Node dummy = new Node(0), t = dummy, entry = null;
        for (int i = 0; i < vals.length; i++) {
            t.next = new Node(vals[i]);
            t = t.next;
            if (i == pos) entry = t;
        }
        if (pos >= 0) t.next = entry;                // create the loop
        return dummy.next;
    }

    public static void main(String[] args) {
        Node cyc = buildWithCycle(1, 3, 2, 0, -4);
        Node lin = buildWithCycle(-1, 1, 2, 3);
        System.out.println("Hash : " + hasLoopHash(cyc) + " " + hasLoopHash(lin));   // true false
        System.out.println("Floyd: " + hasLoop(cyc) + " " + hasLoop(lin));           // true false
    }
}
