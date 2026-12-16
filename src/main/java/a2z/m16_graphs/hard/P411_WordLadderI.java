package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * =====================================================================================
 * #411 Word ladder I
 * https://takeuforward.org/practice/dsa/word-ladder-i
 * =====================================================================================
 *
 * PROBLEM
 *   Change one letter at a time, with every intermediate word in wordList. Return the number
 *   of WORDS in the shortest sequence from start to target (0 if impossible).
 *     "hit" -> "cog", [hot,dot,dog,lot,log,cog]  ->  5  (hit, hot, dot, dog, cog)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Implicit graph: words are vertices, and an edge joins words differing in one letter.
 *  All edges cost 1, so shortest = BFS.
 *  Neighbour generation:
 *    (a) compare against every word: O(N * L) per word, O(N^2 * L) total;
 *    (b) for each position try 'a'..'z' and check a HashSet: O(26 * L) per word (times L
 *        for building strings), which is much better when N is large.
 *  Remove words from the set when enqueued so each word is visited once.
 *  Optimisation: bidirectional BFS from both ends, always expanding the smaller frontier."
 * =====================================================================================
 */
public class P411_WordLadderI {

    // =================================================================================
    // * APPROACH 1 — BFS, neighbours by comparing with every word
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "BFS over words; for each popped word, scan the whole list for
    // ?   unvisited words at distance 1. O(N^2 * L)."
    //
    // * DRY RUN (start "hit", target "cog", words {hot, dot, dog, lot, log, cog})
    //   Standard BFS by levels, but neighbours are found by comparing the current word
    //   against EVERY unused word in the list and keeping those differing in exactly one
    //   character.
    //    step | dequeued        | newly reached
    //      1  | hit             | hot
    //      2  | hot             | dot, lot
    //      3  | dot, lot        | dog, log
    //      4  | dog, log        | cog
    //      5  | cog             | target -> return 5
    //   -> 5, the chain hit -> hot -> dot -> dog -> cog (one of several of that length).
    //   `used` is marked when a word is ENQUEUED, not when dequeued, so a word reached
    //   by two different parents in the same level is only queued once.
    //   The cost is the neighbour search: every dequeued word scans the whole list, so
    //   this is O(N^2 * L) for N words of length L. The alternative generates the 25*L
    //   one-character variants of each word and looks them up in a HashSet, which is
    //   O(N * L * 26) — better whenever the word list is long, which it usually is.
    //
    // =================================================================================
    static int ladderCompare(String start, String target, List<String> words) {
        boolean[] used = new boolean[words.size()];
        Queue<String> q = new ArrayDeque<>();
        q.add(start);
        int steps = 1;
        while (!q.isEmpty()) {
            for (int sz = q.size(); sz > 0; sz--) {
                String w = q.poll();
                if (w.equals(target)) return steps;
                for (int i = 0; i < words.size(); i++) {
                    if (!used[i] && oneDiff(w, words.get(i))) {
                        used[i] = true;
                        q.add(words.get(i));
                    }
                }
            }
            steps++;
        }
        return 0;
    }

    private static boolean oneDiff(String a, String b) {
        if (a.length() != b.length()) return false;
        int diff = 0;
        for (int i = 0; i < a.length(); i++) if (a.charAt(i) != b.charAt(i) && ++diff > 1) return false;
        return diff == 1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: BFS with 26-letter mutation + HashSet
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put wordList in a HashSet and BFS from start with (word, steps). For each popped
    // ?    word, at every position I try all 26 letters; if the new word is in the set, I
    // ?    remove it from the set (acts as visited) and enqueue it with steps + 1. The first
    // ?    time I pop the target, its steps is the answer. O(N * L * 26 * L) time with string
    // ?    building, O(N * L) space."
    //
    // * DRY RUN
    //   (hit,1) -> hot (2) ; (hot,2) -> dot, lot (3) ; (dot,3) -> dog (4) ; (lot,3) -> log (4)
    //   (dog,4) -> cog (5) ; pop cog -> 5
    //
    // ! EDGE CASES: target not in wordList -> 0 ; start == target -> 1 (by this definition).
    // * COMPLEXITY: Time O(N * L^2 * 26), Space O(N * L).
    // =================================================================================
    static int ladder(String start, String target, List<String> wordList) {
        Set<String> set = new HashSet<>(wordList);
        Queue<String> q = new ArrayDeque<>();
        q.add(start);
        set.remove(start);
        int steps = 1;
        while (!q.isEmpty()) {
            for (int sz = q.size(); sz > 0; sz--) {  // process one BFS level
                String w = q.poll();
                if (w.equals(target)) return steps;
                char[] arr = w.toCharArray();
                for (int i = 0; i < arr.length; i++) {
                    char orig = arr[i];
                    for (char c = 'a'; c <= 'z'; c++) {
                        arr[i] = c;
                        String nw = new String(arr);
                        if (set.remove(nw)) q.add(nw);   // in dictionary & unvisited
                    }
                    arr[i] = orig;
                }
            }
            steps++;
        }
        return 0;
    }

    public static void main(String[] args) {
        List<String> words = Arrays.asList("hot", "dot", "dog", "lot", "log", "cog");
        System.out.println(ladderCompare("hit", "cog", words) + " " + ladder("hit", "cog", words));   // 5 5
    }
}
