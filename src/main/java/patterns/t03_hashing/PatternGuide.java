package patterns.t03_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * PATTERN GUIDE — HASHING
 * =====================================================================================
 *
 * A HashMap/HashSet turns "search for something I've seen before" from O(n) into O(1)
 * expected. Almost every hashing pattern is: "while scanning left to right, store what I
 * need so that a FUTURE element can find its partner in O(1)."
 *
 * | # | Pattern                          | Signal                                                  |
 * |---|----------------------------------|---------------------------------------------------------|
 * | 1 | Complement lookup                | pair with sum/diff/xor = target ; "two sum" family      |
 * | 2 | Canonical key grouping           | group anagrams / shifted strings / same pattern         |
 * | 3 | Prefix-sum (or xor) + hashmap    | COUNT/LONGEST subarrays with sum = K, sum % K == 0,     |
 * |   |                                  | equal 0s and 1s, works WITH negative numbers            |
 * | 4 | Frequency counting               | majority, top-k, anagram checks, "at most k distinct"   |
 * | 5 | Pair-split ("meet in the middle")| sums of 4 arrays / 4 elements: hash all pairs of half   |
 *
 * PREFIX-SUM MAP RULE OF THUMB
 *   sum(l+1..r) = K  <=>  pre[r] - pre[l] = K  <=>  pre[l] = pre[r] - K
 *   - COUNT subarrays : map prefix -> number of times seen ; seed map {0: 1}
 *   - LONGEST subarray: map prefix -> FIRST index seen   ; seed map {0: -1}
 *   - divisible by K  : key = ((pre % K) + K) % K   (normalise negatives!)
 *
 * WHERE THESE APPEAR IN THE SHEET: #111 Two Sum, #125-#129 (prefix maps), #70/#71
 *   frequency, #102/#117 majority.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Group Anagrams                    -> canonical key
 *   Q02 Contiguous Array (equal 0s & 1s)  -> prefix sum, longest
 *   Q03 Subarray Sums Divisible by K      -> prefix mod, count
 *   Q04 4Sum II                           -> pair split
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // PATTERN 1 — COMPLEMENT LOOKUP
    // =================================================================================
    // TEMPLATE: for each x: if seen contains (target - x) -> found ; then add x.
    //   Checking BEFORE inserting prevents pairing an element with itself.
    // COMPLEXITY: O(n) expected time, O(n) space.
    // =================================================================================
    static int[] twoSum(int[] a, int target) {
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < a.length; i++) {
            Integer j = seen.get(target - a[i]);
            if (j != null) return new int[]{j, i};
            seen.put(a[i], i);
        }
        return new int[]{-1, -1};
    }

    // =================================================================================
    // PATTERN 2 — CANONICAL KEY
    // =================================================================================
    // Map every item to a KEY that is identical for items in the same group:
    //   anagrams -> sorted chars or a 26-count string ; shifted strings -> differences
    //   between consecutive chars ; "same pattern" -> first-occurrence index sequence.
    // =================================================================================
    static String countKey(String s) {
        int[] c = new int[26];
        for (char ch : s.toCharArray()) c[ch - 'a']++;
        StringBuilder sb = new StringBuilder();
        for (int x : c) sb.append(x).append('#');     // '#' separates counts like 1,11 vs 11,1
        return sb.toString();
    }

    // =================================================================================
    // PATTERN 3 — PREFIX SUM + HASHMAP (count subarrays with sum K)
    // =================================================================================
    // WHY IT WORKS: each subarray ending at r with sum K corresponds to one earlier prefix
    //   equal to pre[r] - K. Counting those prefixes counts the subarrays.
    // WHY NOT A SLIDING WINDOW? Negative numbers break monotonicity; this works for any sign.
    // COMPLEXITY: O(n) expected.
    // =================================================================================
    static int countSubarraysWithSum(int[] a, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        freq.put(0, 1);                               // the empty prefix
        int pre = 0, count = 0;
        for (int x : a) {
            pre += x;
            count += freq.getOrDefault(pre - k, 0);  // earlier prefixes that complete a sum-K subarray
            freq.merge(pre, 1, Integer::sum);
        }
        return count;
    }

    // =================================================================================
    // PATTERN 4 — FREQUENCY COUNTING
    // =================================================================================
    // Use int[26]/int[128] for characters (faster than a map), or a HashMap for general
    // values. "Difference of counts" checks anagrams in one array.
    // =================================================================================
    static boolean isAnagram(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] c = new int[26];
        for (int i = 0; i < a.length(); i++) { c[a.charAt(i) - 'a']++; c[b.charAt(i) - 'a']--; }
        for (int x : c) if (x != 0) return false;
        return true;
    }

    // =================================================================================
    // PATTERN 5 — PAIR SPLIT (meet in the middle)
    // =================================================================================
    // For "a + b + c + d = 0" across 4 lists: hash all a+b sums (n^2), then look up
    // -(c+d) for every c, d (n^2). O(n^2) instead of O(n^4). See Q04.
    // =================================================================================

    public static void main(String[] args) {
        int[] r = twoSum(new int[]{2, 7, 11, 15}, 9);
        System.out.println(r[0] + "," + r[1]);                                        // 0,1
        System.out.println(countKey("eat").equals(countKey("tea")));                  // true
        System.out.println(countSubarraysWithSum(new int[]{1, -1, 1, 1}, 1));         // 5
        System.out.println(isAnagram("listen", "silent"));                            // true
    }
}
