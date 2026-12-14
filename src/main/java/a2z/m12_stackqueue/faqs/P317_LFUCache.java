package a2z.m12_stackqueue.faqs;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * =====================================================================================
 * #317 LFU Cache
 * https://takeuforward.org/practice/dsa/lfu-cache
 * =====================================================================================
 *
 * PROBLEM
 *   Least Frequently Used cache with get and put. When full, evict the key with the
 *   lowest use count; among ties, the least recently used one.
 *     capacity 2: put(1,1), put(2,2), get(1), put(3,3), get(2), get(3)
 *     -> [null, null, 1, null, -1, 3]   (key 2 has freq 1 < key 1's freq 2 -> evicted)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: store (value, freq, lastUsedTime) per key and scan all keys to
 *    evict: O(n) eviction. Optimal O(1): group keys by frequency, each group ordered by
 *    recency, plus a minFreq pointer."
 * 2. Data structures (optimal):
 *    - vals  : key -> value
 *    - freq  : key -> its use count
 *    - groups: freq -> LinkedHashSet of keys (insertion order = recency order; the first
 *              element is the least recent in that frequency group)
 *    - minFreq: the smallest frequency currently present
 * 3. Rules:
 *    - touch(key): move key from groups[f] to groups[f+1]; if groups[f] became empty and
 *      f == minFreq, then minFreq++.
 *    - put new key when full: evict the FIRST key of groups[minFreq]. Insert the new key
 *      with freq 1 and set minFreq = 1.
 * 4. Approaches at a glance:
 *    | Approach                         | get  | put  |
 *    |----------------------------------|------|------|
 *    | Scan for min (freq, time)        | O(1) | O(n) |
 *    | Frequency buckets + minFreq      | O(1) | O(1) |
 * =====================================================================================
 */
public class P317_LFUCache {

    // =================================================================================
    // * APPROACH 1 — BRUTE: track freq & last-used time, scan to evict
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I store each key's value, use count and last-access timestamp. get updates count
    // ?    and time. When full, put scans all keys for the smallest count, breaking ties by
    // ?    the oldest timestamp, and evicts it. Eviction is O(n)."
    //
    // * DRY RUN (capacity 2; put(1,1), put(2,2), get(1), put(3,3), get(2), get(3))
    //   Each entry is {value, freq, lastUsed}, and time ticks up on every access so
    //   ties on frequency can be broken by recency.
    //   operation | data {key: [val, freq, lastUsed]} | time | returns
    //   put(1, 1) | {1: [1, 1, 1]}                    |  1   |
    //   put(2, 2) | {1: [1, 1, 1], 2: [2, 1, 2]}      |  2   |
    //   get(1)    | 1 -> [1, 2, 3]                    |  3   | 1
    //   put(3, 3) | full, so scan for the worst entry:
    //             |   key 1: freq 2          -> not the lowest
    //             |   key 2: freq 1, time 2  -> lowest frequency, evict it
    //             | {1: [1, 2, 3], 3: [3, 1, 4]}      |  4   |
    //   get(2)    | absent                            |      | -1
    //   get(3)    | 3 -> [3, 2, 5]                    |  5   | 3
    //   -> 1, -1, 3. Key 1 survived because get(1) raised its frequency to 2, which is
    //   the difference from LRU: here the count decides first, and recency only settles
    //   ties (the condition d[1] < worst[1] || (d[1] == worst[1] && d[2] < worst[2])).
    //   The eviction scan walks every entry, making put O(capacity); the real solution
    //   keeps per-frequency buckets of keys so the minimum frequency is known in O(1).
    //
    // =================================================================================
    static class LFUBrute {
        private final int cap;
        private int time = 0;
        private final Map<Integer, int[]> data = new HashMap<>();   // key -> {value, freq, lastUsed}

        LFUBrute(int cap) { this.cap = cap; }

        int get(int key) {
            int[] d = data.get(key);
            if (d == null) return -1;
            d[1]++;
            d[2] = ++time;
            return d[0];
        }

        void put(int key, int value) {
            if (cap == 0) return;
            if (data.containsKey(key)) {
                int[] d = data.get(key);
                d[0] = value;
                d[1]++;
                d[2] = ++time;
                return;
            }
            if (data.size() == cap) {
                int victim = -1;
                int[] worst = null;
                for (Map.Entry<Integer, int[]> e : data.entrySet()) {
                    int[] d = e.getValue();
                    if (worst == null || d[1] < worst[1] || (d[1] == worst[1] && d[2] < worst[2])) {
                        worst = d;
                        victim = e.getKey();
                    }
                }
                data.remove(victim);
            }
            data.put(key, new int[]{value, 1, ++time});
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: frequency buckets (LinkedHashSet) + minFreq
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For O(1) operations, I group keys by their frequency. Each group is a
    // ?    LinkedHashSet, so it keeps insertion order, and its first element is the least
    // ?    recently used key with that frequency. I also track minFreq. On a get or update, I
    // ?    move the key from its frequency bucket to the next one; if the old bucket becomes
    // ?    empty and it was minFreq, minFreq increases by one. To evict, I take the first key
    // ?    from the minFreq bucket, the least frequent and among those least recent. A new
    // ?    key always starts with frequency 1, so minFreq resets to 1. Every operation is
    // ?    O(1) amortised."
    //
    // * DRY RUN (capacity 2)
    //   put(1,1): groups {1:[1]} min=1
    //   put(2,2): groups {1:[1,2]} min=1
    //   get(1)  : 1 -> freq 2 : groups {1:[2], 2:[1]} min=1 -> returns 1
    //   put(3,3): full -> evict first of groups[1] = 2 ; insert 3 -> {1:[3], 2:[1]} min=1
    //   get(2)  : -1
    //   get(3)  : 3 -> freq 2 : {2:[1,3]} min=2 -> returns 3
    // =================================================================================
    static class LFUCache {
        private final int cap;
        private int minFreq = 0;
        private final Map<Integer, Integer> vals = new HashMap<>();
        private final Map<Integer, Integer> freq = new HashMap<>();
        private final Map<Integer, LinkedHashSet<Integer>> groups = new HashMap<>();

        LFUCache(int cap) { this.cap = cap; }

        int get(int key) {
            if (!vals.containsKey(key)) return -1;
            touch(key);
            return vals.get(key);
        }

        void put(int key, int value) {
            if (cap == 0) return;
            if (vals.containsKey(key)) {             // update existing key
                vals.put(key, value);
                touch(key);
                return;
            }
            if (vals.size() == cap) {                // evict LFU (LRU among ties)
                int victim = groups.get(minFreq).iterator().next();
                groups.get(minFreq).remove(victim);
                vals.remove(victim);
                freq.remove(victim);
            }
            vals.put(key, value);
            freq.put(key, 1);
            groups.computeIfAbsent(1, f -> new LinkedHashSet<>()).add(key);
            minFreq = 1;                             // a brand-new key has the lowest freq
        }

        private void touch(int key) {                // increase key's frequency by one
            int f = freq.get(key);
            freq.put(key, f + 1);
            groups.get(f).remove(key);
            if (f == minFreq && groups.get(f).isEmpty()) minFreq++;
            groups.computeIfAbsent(f + 1, x -> new LinkedHashSet<>()).add(key);   // most recent in new bucket
        }
    }

    public static void main(String[] args) {
        LFUBrute b = new LFUBrute(2);
        b.put(1, 1); b.put(2, 2);
        System.out.print(b.get(1) + " ");
        b.put(3, 3);
        System.out.println(b.get(2) + " " + b.get(3));   // 1 -1 3

        LFUCache c = new LFUCache(2);
        c.put(1, 1); c.put(2, 2);
        System.out.print(c.get(1) + " ");
        c.put(3, 3);
        System.out.print(c.get(2) + " " + c.get(3) + " ");
        c.put(4, 4);                                    // freq: 1->2, 3->2 ; tie -> evict LRU (1)
        System.out.println(c.get(1) + " " + c.get(3) + " " + c.get(4));   // 1 -1 3 -1 3 4
    }
}
