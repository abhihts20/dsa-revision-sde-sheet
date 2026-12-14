package a2z.m12_stackqueue.faqs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * #316 LRU Cache
 * https://takeuforward.org/practice/dsa/lru-cache
 * =====================================================================================
 *
 * PROBLEM
 *   Design a Least Recently Used cache: get(key) and put(key, value) in O(1). When over
 *   capacity, evict the least recently used key.
 *     capacity 2: put(1,1), put(2,2), get(1), put(3,3), get(2), get(3)
 *     -> [null, null, 1, null, -1, 3]   (put(3) evicts key 2, the LRU after get(1))
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW (a very common design question)
 * -------------------------------------------------------------------------------------
 * 1. Requirements -> data structures:
 *    - O(1) lookup by key                          -> HashMap<key, node>
 *    - O(1) "move to most recent" & "remove oldest" -> DOUBLY linked list ordered by
 *                                                      recency (a node can unlink itself
 *                                                      in O(1) because it knows prev)
 * 2. Convention: head side = most recently used, tail side = least recently used.
 *    Dummy head/tail sentinels remove all null checks.
 * 3. Operations:
 *    get(k): miss -> -1. hit -> move node to front, return value.
 *    put(k,v): exists -> update value, move to front.
 *              new -> if full, remove tail.prev (LRU) from list AND map; insert at front.
 * 4. Approaches at a glance:
 *    | Approach                         | get     | put     |
 *    |----------------------------------|---------|---------|
 *    | List of keys (move on access)    | O(n)    | O(n)    |
 *    | HashMap + doubly linked list     | O(1)    | O(1)    |
 *    | LinkedHashMap(accessOrder=true)  | O(1)    | O(1)    |  (library shortcut)
 * =====================================================================================
 */
public class P316_LRUCache {

    // =================================================================================
    // * APPROACH 1 — BRUTE: HashMap for values + ArrayList for recency order
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A simple version keeps values in a HashMap and the recency order in a list.
    // ?    Every access removes the key from the list and appends it at the end, and eviction
    // ?    removes the first element. List removal by value is O(n), so each operation is
    // ?    O(n). The fix is to make removal O(1) with a doubly linked list."
    //
    // * DRY RUN (capacity 2; put(1,1), put(2,2), get(1), put(3,3), get(2), get(3))
    //   order is a plain list with the least recently used at the FRONT.
    //   operation | map            | order (front = LRU) | returns
    //   put(1, 1) | {1:1}          | [1]                 |
    //   put(2, 2) | {1:1, 2:2}     | [1, 2]              |
    //   get(1)    | unchanged      | [2, 1]              | 1   <- 1 moves to the back
    //   put(3, 3) | size == cap, so evict order.remove(0) = 2
    //             | {1:1, 3:3}     | [1, 3]              |
    //   get(2)    | not in map     | [1, 3]              | -1  <- 2 was evicted
    //   get(3)    | unchanged      | [1, 3]              | 3
    //   Correct, and the reason get(1) mattered: it saved key 1 from eviction by making
    //   2 the least recent.
    //   The problem is order.remove(Integer.valueOf(key)) and order.remove(0) — both
    //   O(n) list shifts, so get and put are O(n) where the question demands O(1).
    //   A doubly linked list unlinks a node in O(1), which is what fixes it.
    //
    // =================================================================================
    static class LRUBrute {
        private final int cap;
        private final Map<Integer, Integer> map = new HashMap<>();
        private final List<Integer> order = new ArrayList<>();   // front = least recent

        LRUBrute(int cap) { this.cap = cap; }

        int get(int key) {
            if (!map.containsKey(key)) return -1;
            order.remove(Integer.valueOf(key));      // O(n)
            order.add(key);                          // now most recent
            return map.get(key);
        }

        void put(int key, int value) {
            if (map.containsKey(key)) {
                order.remove(Integer.valueOf(key));
            } else if (map.size() == cap) {
                int lru = order.remove(0);           // evict least recent
                map.remove(lru);
            }
            map.put(key, value);
            order.add(key);
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: HashMap + doubly linked list with sentinels
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I combine a HashMap from key to node with a doubly linked list ordered by recency,
    // ?    using dummy head and tail nodes. The node right after head is the most recent and
    // ?    the node right before tail is the least recent. get looks up the node; if found, I
    // ?    unlink it and re-insert it after head in O(1), then return its value. put updates
    // ?    and moves an existing node; for a new key, if the cache is full, I remove the node
    // ?    before tail from both the list and the map, then insert the new node after head
    // ?    and into the map. Every step is O(1)."
    //
    // * DRY RUN (capacity 2)
    //   put(1,1): list H<->1<->T
    //   put(2,2): H<->2<->1<->T
    //   get(1)  : move 1 to front -> H<->1<->2<->T ; return 1
    //   put(3,3): full -> evict tail.prev = 2 -> H<->3<->1<->T
    //   get(2)  : -1
    //   get(3)  : move 3 front -> 3
    // =================================================================================
    static class LRUCache {
        private static class Node {
            int key, val;
            Node prev, next;
            Node(int k, int v) { key = k; val = v; }
        }

        private final int cap;
        private final Map<Integer, Node> map = new HashMap<>();
        private final Node head = new Node(0, 0), tail = new Node(0, 0);   // sentinels

        LRUCache(int cap) {
            this.cap = cap;
            head.next = tail;
            tail.prev = head;
        }

        int get(int key) {
            Node node = map.get(key);
            if (node == null) return -1;
            remove(node);                            // re-insert as most recent
            insertFront(node);
            return node.val;
        }

        void put(int key, int value) {
            Node node = map.get(key);
            if (node != null) {                      // existing key: update + mark recent
                node.val = value;
                remove(node);
                insertFront(node);
                return;
            }
            if (map.size() == cap) {                 // evict least recently used
                Node lru = tail.prev;
                remove(lru);
                map.remove(lru.key);
            }
            Node fresh = new Node(key, value);
            insertFront(fresh);
            map.put(key, fresh);
        }

        private void remove(Node n) {                // O(1) unlink
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        private void insertFront(Node n) {           // O(1) insert right after head
            n.next = head.next;
            n.prev = head;
            head.next.prev = n;
            head.next = n;
        }
    }

    // =================================================================================
    // * APPROACH 3 — Library: LinkedHashMap with accessOrder = true
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In Java, LinkedHashMap with access order maintains exactly this structure
    // ?    internally, and overriding removeEldestEntry evicts automatically. I'd mention it,
    // ?    but interviewers usually want the manual version."
    //
    // * DRY RUN (capacity 2; put(1,1), put(2,2), getVal(1), put(3,3), getVal(2))
    //   super(16, 0.75f, true) is the whole trick: the third argument is accessOrder,
    //   which makes LinkedHashMap reorder on every get as well as every put, so its
    //   iteration order IS least-recently-used first.
    //   operation  | map in access order | removeEldestEntry asked ? | returns
    //   put(1, 1)  | {1:1}               | size 1 > 2 ? no           |
    //   put(2, 2)  | {1:1, 2:2}          | size 2 > 2 ? no           |
    //   getVal(1)  | {2:2, 1:1}          | (not a put)               | 1
    //   put(3, 3)  | {2:2, 1:1, 3:3}     | size 3 > 2 ? YES          |
    //              | -> eldest is 2, removed: {1:1, 3:3}             |
    //   getVal(2)  | unchanged           |                           | -1
    //   Same answers as the hand-written version, in about ten lines. Worth knowing,
    //   but say up front that it is the library answer — an interviewer asking for an
    //   LRU cache almost always wants the hash-map-plus-doubly-linked-list design, and
    //   this one hides exactly the part they are testing.
    //
    // =================================================================================
    static class LRULibrary extends LinkedHashMap<Integer, Integer> {
        private final int cap;

        LRULibrary(int cap) {
            super(16, 0.75f, true);                  // accessOrder = true
            this.cap = cap;
        }

        int getVal(int key) { return getOrDefault(key, -1); }

        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
            return size() > cap;
        }
    }

    public static void main(String[] args) {
        LRUBrute b = new LRUBrute(2);
        b.put(1, 1); b.put(2, 2);
        System.out.print(b.get(1) + " ");
        b.put(3, 3);
        System.out.println(b.get(2) + " " + b.get(3));     // 1 -1 3

        LRUCache c = new LRUCache(2);
        c.put(1, 1); c.put(2, 2);
        System.out.print(c.get(1) + " ");
        c.put(3, 3);
        System.out.println(c.get(2) + " " + c.get(3));     // 1 -1 3

        LRULibrary l = new LRULibrary(2);
        l.put(1, 1); l.put(2, 2);
        System.out.print(l.getVal(1) + " ");
        l.put(3, 3);
        System.out.println(l.getVal(2) + " " + l.getVal(3)); // 1 -1 3
    }
}
