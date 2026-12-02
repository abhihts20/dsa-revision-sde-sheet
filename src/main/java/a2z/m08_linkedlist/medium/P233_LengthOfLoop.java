package a2z.m08_linkedlist.medium;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #233 Length of loop in LL
 * https://takeuforward.org/practice/dsa/length-of-loop-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Return the number of nodes in the cycle, or 0 if there is none.
 *     3 -> 2 -> 0 -> -4, with -4 linking back to 2  ->  3   (2, 0, -4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "HashMap from node to the step at which it was first visited; when I
 *    revisit a node, cycle length = currentStep - firstStep. O(n) space. Floyd: once
 *    slow and fast meet (inside the loop), keep one fixed and walk the other around
 *    until it returns, counting steps. O(1) space."
 * 2. Approaches at a glance:
 *    | Approach                 | Time | Space |
 *    |--------------------------|------|-------|
 *    | HashMap node -> step     | O(n) | O(n)  |
 *    | Floyd + count one lap    | O(n) | O(1)  |
 * =====================================================================================
 */
public class P233_LengthOfLoop {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — HashMap: node -> time of first visit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the list with a step counter and record each node's first visit time in a
    // ?    map. When I hit a node already in the map, I've gone around the loop once, so the
    // ?    loop length is the current step minus the step when I first saw that node."
    //
    // * DRY RUN: 3@0, 2@1, 0@2, -4@3, then 2 again at step 4 -> 4 - 1 = 3
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int loopLengthHash(Node head) {
        Map<Node, Integer> firstSeen = new HashMap<>();
        int step = 0;
        for (Node t = head; t != null; t = t.next, step++) {
            Integer prev = firstSeen.putIfAbsent(t, step);
            if (prev != null) return step - prev;    // came back to t
        }
        return 0;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Floyd meeting point, then count one lap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I run the tortoise and hare. If they meet, the meeting node is on the cycle. From
    // ?    there I move one pointer around the cycle, counting steps until it gets back to the
    // ?    meeting node; that count is the loop length. If fast reaches null, there's no loop
    // ?    and I return 0. O(n) time, O(1) space."
    //
    // * DRY RUN: meet at -4 ; walk: 2 (1), 0 (2), -4 (3) -> back -> length 3
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int loopLength(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {                      // inside the cycle
                int len = 1;
                for (Node t = slow.next; t != slow; t = t.next) len++;   // one full lap
                return len;
            }
        }
        return 0;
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
        System.out.println("Hash : " + loopLengthHash(cyc));                                    // 3
        System.out.println("Floyd: " + loopLength(cyc) + " " + loopLength(buildWithCycle(-1, 1, 2, 3))); // 3 0
    }
}
