package a2z.m08_linkedlist.medium;

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #232 Find the starting point in LL
 * https://takeuforward.org/practice/dsa/find-the-starting-point-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   If the list has a cycle, return the node where the cycle starts; else null.
 *     3 -> 2 -> 0 -> -4, with -4 linking back to 2  ->  node 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "HashSet: the first node seen twice is the start, O(n) space. Floyd:
 *    after slow and fast meet, reset slow to head and move both one step at a time.
 *    They meet at the cycle start. O(1) space."
 * 2. WHY Floyd's second phase works (the proof interviewers ask for):
 *      L = distance head -> cycle start, C = cycle length,
 *      d = distance from cycle start to the meeting point (along the cycle).
 *      When they meet: slow travelled L + d, fast travelled L + d + kC (k laps more).
 *      fast = 2 * slow  =>  L + d + kC = 2(L + d)  =>  L = kC - d.
 *      So walking L steps from the meeting point (= kC - d) lands exactly at the cycle
 *      start, and walking L steps from head also lands at the cycle start. They meet there.
 * 3. Approaches at a glance:
 *    | Approach        | Time | Space |
 *    |-----------------|------|-------|
 *    | HashSet         | O(n) | O(n)  |
 *    | Floyd 2-phase   | O(n) | O(1)  |
 * =====================================================================================
 */
public class P232_StartOfLoop {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — HashSet: first repeated node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "While walking, the first node I see a second time is where the loop begins,
    // ?    since that's the first node reachable from two directions. A HashSet of
    // ?    references finds it. O(n) time and space."
    //
    // * DRY RUN (list = 3 -> 2 -> 0 -> -4, with -4.next pointing back at the node 2)
    //    t  | seen.add(t) | action
    //    3  | true        | keep walking
    //    2  | true        | keep walking
    //    0  | true        | keep walking
    //   -4  | true        | keep walking -> next is the node 2 again
    //    2  | FALSE       | return THIS node
    //   -> the node holding 2, which is where the loop begins.
    //   The first node that fails to be added is necessarily the entry point: every
    //   node before it was visited once, and the walk can only revisit a node by
    //   arriving through the back edge. Floyd's algorithm reaches the same node with
    //   O(1) memory, but this version is the one to reach for if asked to explain WHY.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static Node startHash(Node head) {
        Set<Node> seen = new HashSet<>();
        for (Node t = head; t != null; t = t.next) {
            if (!seen.add(t)) return t;
        }
        return null;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Floyd's algorithm, two phases
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Phase one is the usual tortoise and hare to find a meeting point inside the
    // ?    cycle; if fast hits null, there's no cycle. In phase two I move slow back to the
    // ?    head and advance slow and fast one step at a time; where they meet is the start
    // ?    of the cycle. The math: if L is the distance to the cycle start and d the
    // ?    distance from the start to the meeting point, then L = kC - d. Walking L steps
    // ?    from the head and from the meeting point both arrive at the start together.
    // ?    O(n) time, O(1) space."
    //
    // * DRY RUN (3 -> 2 -> 0 -> -4 -> back to 2)    L = 1, C = 3
    //   phase 1 meet at -4 (see #231)
    //   phase 2: slow=3, fast=-4 -> slow=2, fast=2 -> meet -> start = node 2 ✓
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node startOfLoop(Node head) {
        Node slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {                      // phase 1: inside the cycle
                slow = head;                         // phase 2: restart slow from head
                while (slow != fast) {
                    slow = slow.next;                // both move 1 step now
                    fast = fast.next;
                }
                return slow;                         // cycle entry
            }
        }
        return null;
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
        System.out.println("Hash : " + startHash(cyc).val);                                  // 2
        System.out.println("Floyd: " + startOfLoop(cyc).val + " / no loop -> " + startOfLoop(buildWithCycle(-1, 1, 2))); // 2 / null
    }
}
