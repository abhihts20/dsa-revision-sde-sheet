package a2z.m05_binarysearch.faqs;

/**
 * =====================================================================================
 * #152 Book Allocation Problem
 * https://takeuforward.org/practice/dsa/book-allocation-problem
 * =====================================================================================
 *
 * PROBLEM
 *   Books (pages given in order) are split CONTIGUOUSLY among m students, each student
 *   getting at least one book. Minimise the maximum pages any student gets. Return -1
 *   if impossible (m > number of books).
 *     Input : pages = [10, 20, 30, 40], m = 2  ->  Output: 60   ([10,20,30] and [40])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recognise: "MINIMISE the MAXIMUM over contiguous partitions" -> binary search on
 *    the answer (the max pages limit).
 * 2. Range: [max(pages), sum(pages)]. Below max, the biggest book can't be assigned. At
 *    sum, one student takes everything.
 * 3. check(limit): greedily give books to the current student until the next book would
 *    exceed limit, then move to a new student. Count students.
 *    - students(limit) is non-increasing as limit grows.
 *    - Want the smallest limit with students(limit) <= m.
 * 4. Why "<= m" and not "== m"? "If fewer than m students suffice, I can always split
 *    some student's books further (each split keeps max <= limit) until exactly m
 *    students have books, since m <= n."
 * 5. Approaches at a glance:
 *    | Approach                    | Time                  | Space |
 *    |-----------------------------|-----------------------|-------|
 *    | Try every limit max..sum    | O((sum - max) * n)    | O(1)  |
 *    | Binary search on limit      | O(n * log(sum - max)) | O(1)  |
 * =====================================================================================
 */
public class P152_BookAllocation {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every limit from max to sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If m exceeds the number of books, it's impossible. Otherwise I try every page
    // ?    limit from the largest book to the total, greedily count students, and return
    // ?    the first limit needing at most m students."
    //
    // * DRY RUN (pages = [10, 20, 30, 40], m = 2)
    //   2 students <= 4 books, so the scan runs from max = 40 to sum = 100.
    //    lim | greedy allocation     | students needed | <= 2 ?
    //     40 | [10 20][30][40]       |        3        | no
    //     50 | [10 20][30][40]       |        3        | no
    //     59 | [10 20][30][40]       |        3        | no
    //     60 | [10 20 30][40]        |        2        | YES -> return 60
    //   Books must go to students in order, so a bigger limit can only merge adjacent
    //   books into one student's pile: students-needed falls as lim rises, never climbs.
    //
    // * COMPLEXITY: Time O((sum - max) * n), Space O(1).
    // =================================================================================
    static int allocateLinear(int[] pages, int m) {
        if (m > pages.length) return -1;
        int max = 0, sum = 0;
        for (int p : pages) { max = Math.max(max, p); sum += p; }
        for (int lim = max; lim <= sum; lim++) {
            if (studentsNeeded(pages, lim) <= m) return lim;
        }
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the page limit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First, if there are more students than books, return -1. The answer, the
    // ?    smallest possible maximum, lies between the largest book and the sum of all
    // ?    pages. For a candidate limit mid, I greedily allocate books in order: keep adding
    // ?    to the current student until the next book would exceed mid, then start a new
    // ?    student. If the number of students needed is at most m, mid is feasible, so I
    // ?    record it and try a smaller limit; else larger. O(n log(sum))."
    //
    // * DRY RUN (pages = [10, 20, 30, 40], m = 2)    range [40, 100]
    //   low high mid | greedy allocation          | students | <=2? | action
    //   40  100  70  | [10,20,30] [40]            |    2     | yes  | ans=70, high=69
    //   40   69  54  | [10,20] [30] [40]          |    3     | no   | low=55
    //   55   69  62  | [10,20,30] [40]            |    2     | yes  | ans=62, high=61
    //   55   61  58  | [10,20] [30] [40]          |    3     | no   | low=59
    //   59   61  60  | [10,20,30] [40]            |    2     | yes  | ans=60, high=59
    //   59   59  59  | [10,20] [30] [40]          |    3     | no   | low=60
    //   return 60
    //
    // * COMPLEXITY: Time O(n log(sum - max)), Space O(1).
    // =================================================================================
    static int allocate(int[] pages, int m) {
        if (m > pages.length) return -1;             // someone would get no book
        int low = 0, high = 0;
        for (int p : pages) { low = Math.max(low, p); high += p; }
        int ans = high;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (studentsNeeded(pages, mid) <= m) {
                ans = mid;                           // feasible; try a tighter limit
                high = mid - 1;
            } else {
                low = mid + 1;                       // too many students needed; relax limit
            }
        }
        return ans;
    }

    // Greedy: number of students needed if nobody may exceed 'limit' pages.
    private static int studentsNeeded(int[] pages, int limit) {
        int students = 1;
        long cur = 0;
        for (int p : pages) {
            if (cur + p > limit) {                   // current student is full
                students++;
                cur = p;
            } else {
                cur += p;
            }
        }
        return students;
    }

    public static void main(String[] args) {
        int[] a = {10, 20, 30, 40};
        System.out.println("Linear: " + allocateLinear(a, 2));                                // 60
        System.out.println("Binary: " + allocate(a, 2) + " " + allocate(new int[]{25, 46, 28, 49, 24}, 4) + " " + allocate(a, 5)); // 60 71 -1
    }
}
