package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #150 Painter's Partition
 * https://takeuforward.org/practice/dsa/painters-partition
 * =====================================================================================
 *
 * PROBLEM
 *   A painters each paint a CONTIGUOUS block of boards (C[] = board lengths). Painting
 *   1 unit takes B time; painters work in parallel. Minimise the total time and return
 *   it modulo 10000003.
 *     Input : A = 2, B = 1, C = [10, 20, 30, 40]  ->  Output: 60   ([10,20,30] and [40])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Reduce it: "Time = B * (largest block length any painter gets). So minimise the
 *    maximum block sum when splitting C into at most A contiguous parts. That's exactly
 *    Book Allocation / Split Array Largest Sum. Multiply by B at the end and take mod."
 * 2. Answer range for the max block: [max(C), sum(C)].
 * 3. Monotonic: "If a max block of L is feasible with A painters, any larger L is too."
 * 4. Feasibility: greedy count of painters needed for limit L.
 * 5. Mod caution: "Apply the modulo only to the FINAL time. Never compare modded
 *    values during the binary search."
 * 6. Approaches at a glance:
 *    | Approach                  | Time                  | Space |
 *    |---------------------------|-----------------------|-------|
 *    | Try every limit max..sum  | O((sum - max) * n)    | O(1)  |
 *    | Binary search on limit    | O(n * log(sum - max)) | O(1)  |
 * =====================================================================================
 */
public class P150_PaintersPartition {

    static final long MOD = 10000003L;

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every possible maximum block length
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I try each maximum block length from max(C) to sum(C). For each, I count how many
    // ?    painters a greedy split needs; the first limit needing at most A painters is the
    // ?    answer. Then I multiply by B and take the modulo."
    //
    // * DRY RUN (A = 2 painters, B = 1 unit of time per unit of board, C = [10, 20, 30, 40])
    //   The scan runs from max = 40 to sum = 100.
    //    lim | greedy split          | painters needed | <= 2 ?
    //     40 | [10 20][30][40]       |        3        | no
    //     50 | [10 20][30][40]       |        3        | no
    //     59 | [10 20][30][40]       |        3        | no
    //     60 | [10 20 30][40]        |        2        | YES
    //   -> answer = (60 % MOD) * (1 % MOD) % MOD = 60.
    //   Note how little changes between 40 and 59: the brute force re-walks the whole
    //   board 20 times to learn nothing, which is what binary search skips.
    //
    // * COMPLEXITY: Time O((sum - max) * n), Space O(1).
    // =================================================================================
    static long paintLinear(int a, int b, int[] c) {
        long max = 0, sum = 0;
        for (int x : c) { max = Math.max(max, x); sum += x; }
        for (long lim = max; lim <= sum; lim++) {
            if (paintersNeeded(c, lim) <= a) return (lim % MOD) * (b % MOD) % MOD;
        }
        return (sum % MOD) * (b % MOD) % MOD;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the maximum block length
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Because painters work in parallel, the total time is B times the longest
    // ?    contiguous block a painter gets. So I minimise that maximum block sum. The answer
    // ?    is between max(C) and sum(C). For a limit mid, I greedily assign boards to the
    // ?    current painter until the next board would exceed mid, then bring in a new
    // ?    painter. If at most A painters are needed, mid is feasible and I try smaller.
    // ?    O(n log(sum)). At the end I multiply by B and take the modulo."
    //
    // * DRY RUN (A = 2, C = [10, 20, 30, 40])    range [40, 100]
    //   low high mid | greedy blocks              | painters | <=2? | action
    //   40  100  70  | [10,20,30] [40]            |    2     | yes  | ans=70, high=69
    //   40   69  54  | [10,20] [30] [40]          |    3     | no   | low=55
    //   55   69  62  | [10,20,30] [40]            |    2     | yes  | ans=62, high=61
    //   55   61  58  | [10,20] [30] [40]          |    3     | no   | low=59
    //   59   61  60  | [10,20,30] [40]            |    2     | yes  | ans=60, high=59
    //   59   59  59  | [10,20] [30] [40]          |    3     | no   | low=60
    //   answer 60 * B(1) = 60
    //
    // * COMPLEXITY: Time O(n log(sum - max)), Space O(1).
    // =================================================================================
    static long paint(int a, int b, int[] c) {
        long low = 0, high = 0;
        for (int x : c) { low = Math.max(low, x); high += x; }
        long ans = high;
        while (low <= high) {
            long mid = low + (high - low) / 2;
            if (paintersNeeded(c, mid) <= a) {
                ans = mid;                           // feasible limit; try smaller
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return (ans % MOD) * (b % MOD) % MOD;        // modulo only on the final answer
    }

    // Greedy: how many painters are needed if no painter may exceed 'limit' total length?
    private static int paintersNeeded(int[] c, long limit) {
        int painters = 1;
        long cur = 0;
        for (int len : c) {
            if (cur + len > limit) {                 // current painter is full
                painters++;
                cur = len;
            } else {
                cur += len;
            }
        }
        return painters;
    }

    public static void main(String[] args) {
        int[] c = {10, 20, 30, 40};
        System.out.println("Linear: " + paintLinear(2, 1, c));   // 60
        System.out.println("Binary: " + paint(2, 1, c) + " " + paint(2, 5, new int[]{1, 10})); // 60 50
    }
}
