package a2z.m15_heaps.faqs;

import java.util.ArrayDeque;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * =====================================================================================
 * #382 Task Scheduler
 * https://takeuforward.org/practice/dsa/task-scheduler
 * =====================================================================================
 *
 * PROBLEM
 *   Each task takes 1 unit; identical tasks need at least n units between them (idle
 *   allowed). Minimum total units to finish all tasks.
 *     ["A", "A", "B"], n = 2  ->  4   (A B idle A)
 *     ["A","A","A","B","B","B"], n = 2 -> 8 (A B _ A B _ A B)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Simulation (heap): "At each time step, run the available task with the MOST
 *    remaining copies (greedy: it's the hardest to fit later). A task that just ran goes
 *    into a cooldown queue with the time it becomes available again." O(T log 26).
 * 2. Optimal formula: let maxF = highest frequency, cnt = number of tasks with that
 *    frequency. The most frequent tasks form (maxF - 1) blocks of length (n + 1), plus a
 *    final block of cnt tasks:
 *        answer = max(len(tasks), (maxF - 1) * (n + 1) + cnt)
 *    The max() handles the case with enough variety that no idle time is needed. O(T).
 * =====================================================================================
 */
public class P382_TaskScheduler {

    // =================================================================================
    // * APPROACH 1 — Max-heap simulation with a cooldown queue
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count the tasks and put the counts in a max-heap. I simulate time: each unit, if
    // ?    the heap isn't empty, I run the task with the largest remaining count, decrement
    // ?    it, and if copies remain I put it in a cooldown queue with readyTime = now + n + 1.
    // ?    I also move tasks whose readyTime has arrived back into the heap. If the heap is
    // ?    empty but tasks are cooling down, that unit is idle. When both are empty, the
    // ?    current time is the answer."
    //
    // * DRY RUN (A, A, B ; n = 2)
    //   t=1: run A (A left 1, ready at 4)
    //   t=2: run B (done)
    //   t=3: idle
    //   t=4: A ready -> run A                       -> 4
    //
    // * COMPLEXITY: Time O(T log 26) = O(T), Space O(26).
    // =================================================================================
    static int leastIntervalSim(char[] tasks, int n) {
        int[] freq = new int[26];
        for (char c : tasks) freq[c - 'A']++;
        PriorityQueue<Integer> heap = new PriorityQueue<>((a, b) -> b - a);
        for (int f : freq) if (f > 0) heap.add(f);
        Queue<int[]> cooldown = new ArrayDeque<>();  // {remaining, readyTime}
        int time = 0;
        while (!heap.isEmpty() || !cooldown.isEmpty()) {
            time++;
            if (!cooldown.isEmpty() && cooldown.peek()[1] == time) heap.add(cooldown.poll()[0]);
            if (!heap.isEmpty()) {
                int rem = heap.poll() - 1;           // run the most frequent available task
                if (rem > 0) cooldown.add(new int[]{rem, time + n + 1});
            }                                        // else: idle unit
        }
        return time;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: counting formula
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The most frequent task decides the skeleton: if it appears maxF times, there are
    // ?    maxF - 1 gaps, each needing n other slots, so (maxF - 1) * (n + 1) slots plus the
    // ?    final occurrence. If several tasks share the max frequency, they all appear in the
    // ?    final row, so I add their count instead of 1. Other tasks fill the idle slots. If
    // ?    there are more tasks than slots, no idling is needed and the answer is the task
    // ?    count. So answer = max(tasks.length, (maxF - 1) * (n + 1) + cnt). O(T)."
    //
    // * DRY RUN (AAABBB, n = 2): maxF 3, cnt 2 -> (3-1)*3 + 2 = 8 ; max(6, 8) = 8
    // * DRY RUN (AAB, n = 2)   : maxF 2, cnt 1 -> (2-1)*3 + 1 = 4 ; max(3, 4) = 4
    //
    // * COMPLEXITY: Time O(T), Space O(26).
    // =================================================================================
    static int leastInterval(char[] tasks, int n) {
        int[] freq = new int[26];
        for (char c : tasks) freq[c - 'A']++;
        int maxF = 0, cnt = 0;
        for (int f : freq) {
            if (f > maxF) { maxF = f; cnt = 1; }
            else if (f == maxF) cnt++;
        }
        return Math.max(tasks.length, (maxF - 1) * (n + 1) + cnt);
    }

    public static void main(String[] args) {
        char[] a = {'A', 'A', 'B'}, b = "AAABBB".toCharArray(), c = "ABCDE".toCharArray();
        System.out.println(leastIntervalSim(a, 2) + " " + leastInterval(a, 2));   // 4 4
        System.out.println(leastIntervalSim(b, 2) + " " + leastInterval(b, 2));   // 8 8
        System.out.println(leastIntervalSim(c, 2) + " " + leastInterval(c, 2));   // 5 5
    }
}
