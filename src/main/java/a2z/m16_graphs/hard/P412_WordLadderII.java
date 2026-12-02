package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * =====================================================================================
 * #412 Word ladder II
 * https://takeuforward.org/practice/dsa/word-ladder-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Return ALL shortest transformation sequences from start to target.
 *     "hit" -> "cog", [hot,dot,dog,lot,log,cog]
 *       -> [[hit,hot,dot,dog,cog],[hit,hot,lot,log,cog]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * Differences from Word Ladder I:
 *   - We need EVERY shortest path, so a word must stay available to all paths at the SAME
 *     level. Remove words from the set only after a whole level is processed.
 * BRUTE: BFS over PATHS (queue of lists). Simple, but paths can blow up memory.
 * OPTIMAL: BFS to compute each word's level (distance from start), then DFS BACKWARDS from
 *   the target, stepping only to words whose level is exactly one less. That visits only
 *   edges on shortest paths. (Standard interview-accepted approach.)
 * =====================================================================================
 */
public class P412_WordLadderII {

    // =================================================================================
    // * APPROACH 1 — BFS over paths, level-wise deletion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The queue holds whole sequences. For each level I track the words used in that
    // ?    level; after finishing the level I remove them from the set, so words can be shared
    // ?    within a level but not reused later (which would make a longer path). When a path
    // ?    ends at the target, I record it and stop after finishing that level. Memory can be
    // ?    large: exponential number of paths."
    //
    // * DRY RUN
    //   L1 [hit] ; L2 [hit,hot] ; L3 [..,dot], [..,lot] ; L4 [..,dog], [..,log]
    //   L5 [..,dog,cog], [..,log,cog] -> both reach cog -> answer 2 paths
    // =================================================================================
    static List<List<String>> laddersBfsPaths(String start, String target, List<String> wordList) {
        Set<String> set = new HashSet<>(wordList);
        List<List<String>> ans = new ArrayList<>();
        Queue<List<String>> q = new ArrayDeque<>();
        q.add(new ArrayList<>(List.of(start)));
        set.remove(start);
        while (!q.isEmpty() && ans.isEmpty()) {
            Set<String> usedThisLevel = new HashSet<>();
            for (int sz = q.size(); sz > 0; sz--) {
                List<String> path = q.poll();
                String last = path.get(path.size() - 1);
                if (last.equals(target)) { ans.add(path); continue; }
                char[] arr = last.toCharArray();
                for (int i = 0; i < arr.length; i++) {
                    char orig = arr[i];
                    for (char c = 'a'; c <= 'z'; c++) {
                        arr[i] = c;
                        String nw = new String(arr);
                        if (set.contains(nw)) {
                            List<String> np = new ArrayList<>(path);
                            np.add(nw);
                            q.add(np);
                            usedThisLevel.add(nw);
                        }
                    }
                    arr[i] = orig;
                }
            }
            set.removeAll(usedThisLevel);            // delete only after the full level
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: BFS levels + backtracking DFS from target
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First a plain BFS (like Ladder I) records level[word] = distance from start for
    // ?    every reachable word. If the target is unreached, return empty. Then I DFS from the
    // ?    TARGET backwards: from word w, I try all one-letter mutations and move only to words
    // ?    whose level is level[w] - 1. Those are exactly predecessors on shortest paths. When I
    // ?    reach start, I reverse the current path and record it. Going backwards from the
    // ?    target means I never explore dead ends that don't lead to it."
    //
    // * DRY RUN: levels hit1 hot2 dot3 lot3 dog4 log4 cog5
    //   dfs(cog): dog (4), log (4) ; dog -> dot (3) -> hot (2) -> hit (1) -> record
    //   log -> lot (3) -> hot -> hit -> record
    //
    // * COMPLEXITY: BFS O(N * L * 26 * L); DFS proportional to the number/length of output paths.
    // =================================================================================
    static List<List<String>> ladders(String start, String target, List<String> wordList) {
        Set<String> set = new HashSet<>(wordList);
        Map<String, Integer> level = new HashMap<>();
        Queue<String> q = new ArrayDeque<>();
        q.add(start);
        level.put(start, 1);
        set.remove(start);
        while (!q.isEmpty()) {
            String w = q.poll();
            if (w.equals(target)) break;
            char[] arr = w.toCharArray();
            for (int i = 0; i < arr.length; i++) {
                char orig = arr[i];
                for (char c = 'a'; c <= 'z'; c++) {
                    arr[i] = c;
                    String nw = new String(arr);
                    if (set.remove(nw)) {
                        level.put(nw, level.get(w) + 1);
                        q.add(nw);
                    }
                }
                arr[i] = orig;
            }
        }
        List<List<String>> ans = new ArrayList<>();
        if (!level.containsKey(target)) return ans;
        List<String> path = new ArrayList<>();
        path.add(target);
        backtrack(target, start, level, path, ans);
        return ans;
    }

    private static void backtrack(String w, String start, Map<String, Integer> level, List<String> path, List<List<String>> ans) {
        if (w.equals(start)) {
            List<String> p = new ArrayList<>(path);
            Collections.reverse(p);
            ans.add(p);
            return;
        }
        int lv = level.get(w);
        char[] arr = w.toCharArray();
        for (int i = 0; i < arr.length; i++) {
            char orig = arr[i];
            for (char c = 'a'; c <= 'z'; c++) {
                arr[i] = c;
                String prev = new String(arr);
                Integer pl = level.get(prev);
                if (pl != null && pl == lv - 1) {    // predecessor on a shortest path
                    path.add(prev);
                    backtrack(prev, start, level, path, ans);
                    path.remove(path.size() - 1);
                }
            }
            arr[i] = orig;
        }
    }

    public static void main(String[] args) {
        List<String> words = Arrays.asList("hot", "dot", "dog", "lot", "log", "cog");
        System.out.println(laddersBfsPaths("hit", "cog", words));
        System.out.println(ladders("hit", "cog", words));
    }
}
