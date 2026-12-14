package a2z.m12_stackqueue.implementation;

/**
 * =====================================================================================
 * #289 Implement Stack using Arrays
 * https://takeuforward.org/practice/dsa/implement-stack-using-arrays
 * =====================================================================================
 *
 * PROBLEM
 *   Implement a LIFO stack backed by an array: push(x), pop(), top(), isEmpty().
 *     push(2), push(7), top(), pop(), isEmpty()  ->  [null, null, 7, 7, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Core idea: "A stack only touches ONE end. Keep an index `top` pointing to the last
 *    filled slot (-1 when empty). push writes at ++top, pop reads at top--."
 * 2. Two variants:
 *    - Fixed capacity: simplest; overflow when full.
 *    - Dynamic (doubling) array: when full, allocate 2x and copy. Amortised O(1) push,
 *      which is how ArrayList / ArrayDeque grow.
 * 3. Complexity: push/pop/top/isEmpty all O(1) (amortised O(1) push for the dynamic one).
 * =====================================================================================
 */
public class P289_StackUsingArray {

    // =================================================================================
    // * APPROACH 1 — Fixed-capacity array stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep an int array and an index top starting at -1. push increments top and
    // ?    stores x there, throwing if the array is full. pop returns arr[top] and decrements
    // ?    top. top() returns arr[top] without changing it. isEmpty checks top == -1. Every
    // ?    operation is O(1)."
    //
    // * DRY RUN: push 2 -> [2], top=0 ; push 7 -> [2,7], top=1 ; top() = 7 ; pop() = 7, top=0 ;
    //          isEmpty -> false
    // =================================================================================
    static class FixedStack {
        private final int[] arr;
        private int top = -1;                        // index of the top element

        FixedStack(int capacity) { arr = new int[capacity]; }

        void push(int x) {
            if (top == arr.length - 1) throw new IllegalStateException("stack overflow");
            arr[++top] = x;                          // move up, then write
        }

        int pop() {
            if (isEmpty()) throw new IllegalStateException("stack underflow");
            return arr[top--];                       // read, then move down
        }

        int top() {
            if (isEmpty()) throw new IllegalStateException("empty stack");
            return arr[top];
        }

        boolean isEmpty() { return top == -1; }
    }

    // =================================================================================
    // * APPROACH 2 — Dynamic array stack (doubling)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To remove the capacity limit, when the array is full I allocate one twice as large
    // ?    and copy. A copy costs O(n), but it happens only after n cheap pushes, so the
    // ?    amortised cost per push stays O(1). That's the standard dynamic-array argument."
    //
    // * DRY RUN (a fresh DynamicStack, capacity 2, then push 1..5 and pop)
    //   operation | size == arr.length ? | capacity after | arr          | size
    //   push(1)   | 0 == 2 ? no          |       2        | [1, _]       |  1
    //   push(2)   | 1 == 2 ? no          |       2        | [1, 2]       |  2
    //   push(3)   | 2 == 2 ? YES -> grow |       4        | [1, 2, 3, _] |  3
    //   push(4)   | 3 == 4 ? no          |       4        | [1,2,3,4]    |  4
    //   push(5)   | 4 == 4 ? YES -> grow |       8        | [1,2,3,4,5,...] | 5
    //   pop()     | returns arr[--size] = arr[4] = 5      |              |  4
    //   top()     | returns arr[size - 1] = arr[3] = 4    |              |  4
    //   Doubling, rather than growing by one, is what keeps push O(1) on average: the
    //   5 pushes above triggered only 2 copies, and in general n pushes copy at most
    //   1 + 2 + 4 + ... + n < 2n elements in total.
    //   pop() leaves the old value in the array; nothing reads past size, so it is
    //   unreachable rather than deleted.
    //
    // =================================================================================
    static class DynamicStack {
        private int[] arr = new int[2];
        private int size = 0;

        void push(int x) {
            if (size == arr.length) arr = java.util.Arrays.copyOf(arr, arr.length * 2);   // grow
            arr[size++] = x;
        }

        int pop() {
            if (size == 0) throw new IllegalStateException("stack underflow");
            return arr[--size];
        }

        int top() {
            if (size == 0) throw new IllegalStateException("empty stack");
            return arr[size - 1];
        }

        boolean isEmpty() { return size == 0; }
    }

    public static void main(String[] args) {
        FixedStack s = new FixedStack(10);
        s.push(2);
        s.push(7);
        System.out.println(s.top() + " " + s.pop() + " " + s.isEmpty());   // 7 7 false
        DynamicStack d = new DynamicStack();
        for (int i = 1; i <= 5; i++) d.push(i);                            // grows past capacity 2
        System.out.println(d.pop() + " " + d.top() + " " + d.isEmpty());   // 5 4 false
    }
}
