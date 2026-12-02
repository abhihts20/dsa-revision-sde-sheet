package a2z.m01_beginner.basicstrings;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #71 Sort Characters by Frequency
 * https://takeuforward.org/practice/dsa/sort-characters-by-frequency
 * =====================================================================================
 *
 * PROBLEM
 *   Return the DISTINCT characters of s ordered by decreasing frequency; characters with
 *   equal frequency ordered alphabetically.
 *     "banana" -> [a, n, b]    (a:3, n:2, b:1)
 *     "tree"   -> [e, r, t]    (e:2, r:1, t:1 -> r before t)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Lowercase only?" "Return distinct chars (not the expanded string)?"
 * 2. Progression: "Count, then sort the distinct characters with a comparator
 *    (frequency desc, then char asc). Or bucket sort by frequency, since frequencies
 *    are bounded by n."
 * 3. KEY INSIGHT (bucket sort): "Frequencies are integers in [1, n], so I can index
 *    buckets by frequency instead of comparison-sorting."
 * 4. Approaches at a glance (k = distinct chars <= 26):
 *    | Approach              | Time            | Space |
 *    |-----------------------|-----------------|-------|
 *    | Count + comparator    | O(n + k log k)  | O(k)  |
 *    | Count + bucket sort   | O(n + k)        | O(n)  |
 * =====================================================================================
 */
public class P071_SortCharactersByFrequency {

    // =================================================================================
    // * APPROACH 1 — Count, then sort with a custom comparator
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count each character in a 26-size array. Then I collect the characters that
    // ?    appear and sort them with a comparator: higher frequency first, and for equal
    // ?    frequency the alphabetically smaller first. Counting is O(n) and sorting at
    // ?    most 26 items is tiny."
    //
    // * DRY RUN ("banana"): freq a=3, b=1, n=2 -> sort -> a(3), n(2), b(1)
    // * COMPLEXITY: Time O(n + k log k), Space O(k).
    // =================================================================================
    static List<Character> sortBySorting(String s) {
        int[] freq = new int[26];
        for (char c : s.toCharArray()) freq[c - 'a']++;
        List<Character> chars = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            if (freq[i] > 0) chars.add((char) ('a' + i));
        }
        chars.sort((x, y) -> freq[x - 'a'] != freq[y - 'a']
                ? freq[y - 'a'] - freq[x - 'a']     // higher frequency first
                : x - y);                           // tie -> alphabetical
        return chars;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: bucket sort by frequency
    // =================================================================================
    // ? INTUITION
    // ?   bucket[f] holds characters whose frequency is exactly f. Insert characters in
    // ?   a..z order, so each bucket is already alphabetical. Walk buckets from n down to 1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since a frequency is between 1 and n, I can bucket sort. I create n+1 buckets;
    // ?    bucket f stores characters with frequency f. I fill them by iterating a to z, so
    // ?    ties are already alphabetical within each bucket. Then I read buckets from the
    // ?    highest frequency down. O(n) time, no comparison sort."
    //
    // * DRY RUN ("banana", n = 6)
    //   bucket[3] = [a], bucket[2] = [n], bucket[1] = [b]
    //   read f = 6..1 -> [a, n, b]
    //
    // * COMPLEXITY: Time O(n + 26), Space O(n) buckets.
    // =================================================================================
    static List<Character> sortByBuckets(String s) {
        int n = s.length();
        int[] freq = new int[26];
        for (char c : s.toCharArray()) freq[c - 'a']++;
        List<List<Character>> bucket = new ArrayList<>();
        for (int i = 0; i <= n; i++) bucket.add(new ArrayList<>());
        for (int i = 0; i < 26; i++) {
            if (freq[i] > 0) bucket.get(freq[i]).add((char) ('a' + i));  // a..z order inside
        }
        List<Character> res = new ArrayList<>();
        for (int f = n; f >= 1; f--) res.addAll(bucket.get(f));          // high frequency first
        return res;
    }

    public static void main(String[] args) {
        System.out.println("Comparator: " + sortBySorting("banana")); // [a, n, b]
        System.out.println("Buckets   : " + sortByBuckets("banana")); // [a, n, b]
        System.out.println("Buckets   : " + sortByBuckets("tree"));   // [e, r, t]
    }
}
