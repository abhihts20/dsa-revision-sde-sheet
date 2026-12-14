package a2z.m08_linkedlist.medium;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #229 Check if LL is palindrome or not
 * https://takeuforward.org/practice/dsa/check-if-ll-is-palindrome-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if the list's values read the same forwards and backwards.
 *     Input : 1 -> 2 -> 2 -> 1  ->  Output: true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Stack: push all values, then compare while walking again, O(n)
 *    space. Optimal: find the middle, reverse the SECOND half in place, compare the two
 *    halves, then reverse it back to restore the list. O(n) time, O(1) space."
 * 2. KEY INSIGHT: "A singly list can't be read backwards. Reversing half of it lets me
 *    walk both halves forward in lockstep."
 * 3. Good practice to mention: restore the list afterwards; callers don't expect mutation.
 * 4. Approaches at a glance:
 *    | Approach                           | Time | Space |
 *    |------------------------------------|------|-------|
 *    | Stack of values                    | O(2n)| O(n)  |
 *    | Reverse second half + compare      | O(n) | O(1)  |
 * =====================================================================================
 */
public class P229_PalindromeLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Stack of all values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Pushing all values onto a stack gives them in reverse. Walking the list again
    // ?    while popping compares the first value with the last, the second with the
    // ?    second-last, and so on. Any mismatch means it's not a palindrome. O(n) time and
    // ?    O(n) space."
    //
    // * DRY RUN (list = 1 -> 2 -> 2 -> 1)
    //   First pass pushes every value, leaving the list reversed on the stack:
    //     stack (top first) = [1, 2, 2, 1]
    //   Second pass walks forward and pops, i.e. compares front against back:
    //    node.val | st.pop() | equal ?
    //       1     |    1     | yes
    //       2     |    2     | yes
    //       2     |    2     | yes
    //       1     |    1     | yes
    //   -> true. Note the second half re-checks the comparisons the first half already
    //   made (position 1 against 4, then 4 against 1), so it does twice the necessary
    //   work AND holds an O(n) stack. (1 -> 2 -> 3: first pop is 3 against 1 -> false.)
    //
    // * COMPLEXITY: Time O(2n), Space O(n).
    // =================================================================================
    static boolean isPalindromeStack(Node head) {
        Deque<Integer> st = new ArrayDeque<>();
        for (Node t = head; t != null; t = t.next) st.push(t.val);
        for (Node t = head; t != null; t = t.next) {
            if (t.val != st.pop()) return false;
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: reverse the second half in place
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I find the end of the first half with slow/fast pointers, stopping at the
    // ?    FIRST middle. Then I reverse the list after it, the second half. Now I compare
    // ?    node by node from the head and from the reversed half's head; the second half is
    // ?    never longer, so I stop when it ends. Any mismatch means false. Before returning,
    // ?    I reverse the second half back and reattach it, so the list is unchanged. O(n)
    // ?    time, O(1) extra space."
    //
    // * DRY RUN (1 -> 2 -> 2 -> 1)
    //   first middle: slow = 2 (index 1)
    //   reverse after it: 2 -> 1 becomes 1 -> 2   (second = 1)
    //   compare: 1 vs 1 ✓, 2 vs 2 ✓ -> true ; restore the list
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean isPalindrome(Node head) {
        if (head == null || head.next == null) return true;
        Node slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) {   // slow -> FIRST middle
            slow = slow.next;
            fast = fast.next.next;
        }
        Node second = reverse(slow.next);            // reversed second half
        Node p1 = head, p2 = second;
        boolean ok = true;
        while (p2 != null) {
            if (p1.val != p2.val) { ok = false; break; }
            p1 = p1.next;
            p2 = p2.next;
        }
        slow.next = reverse(second);                 // restore original order
        return ok;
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
        Node a = build(1, 2, 2, 1);
        System.out.println("Stack  : " + isPalindromeStack(a) + " " + isPalindromeStack(build(1, 2, 3)));   // true false
        System.out.println("Reverse: " + isPalindrome(a) + " " + isPalindrome(build(1, 2, 3, 2, 1)) + " " + isPalindrome(build(1, 2))); // true true false
        System.out.println("Restored: " + str(a));                                                          // 1 -> 2 -> 2 -> 1
    }
}
