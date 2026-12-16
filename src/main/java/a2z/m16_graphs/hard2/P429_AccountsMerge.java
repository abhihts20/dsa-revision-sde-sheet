package a2z.m16_graphs.hard2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * #429 Accounts merge
 * https://takeuforward.org/practice/dsa/accounts-merge
 * =====================================================================================
 *
 * PROBLEM
 *   Each account is [name, emails...]. Merge accounts sharing any email; return
 *   [name, sorted emails...] for each merged account.
 *     [["Ann","a@x.com","b@x.com"],["Ann","b@x.com","c@x.com"],["Bob","d@x.com"]]
 *       -> [["Ann","a@x.com","b@x.com","c@x.com"],["Bob","d@x.com"]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Accounts are nodes; two accounts are connected if they share an email. Merged accounts
 *  are the connected components. Note: the same NAME doesn't imply the same person.
 *  DSU over account indices: map each email to the first account that owned it; when a
 *  later account has a seen email, union the two accounts. Then group emails by root
 *  account and sort.
 *  Alternative: build an email graph and DFS. Both are dominated by sorting:
 *  O(N*K log(N*K))."
 * =====================================================================================
 */
public class P429_AccountsMerge {

    // =================================================================================
    // * APPROACH 1 — DFS over an email graph
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I connect each account's first email to all its other emails (a star is enough for
    // ?    connectivity) and remember email -> name. Then DFS from each unvisited email to
    // ?    collect its component, sort it, and prepend the name."
    //
    // * DRY RUN (accounts = [["Ann","a@x.com","b@x.com"], ["Ann","b@x.com","c@x.com"],
    //            ["Bob","d@x.com"]])
    //   Each account links its FIRST email to every other email it lists, so one account
    //   becomes a star rather than a clique — enough to connect them, with fewer edges.
    //    account        | edges added
    //    Ann (a, b)     | a <-> b
    //    Ann (b, c)     | b <-> c
    //    Bob (d)        | none — a single email has nothing to link to
    //   graph: a - b - c, and d alone. owner maps every email to its account name.
    //   Then one DFS per unvisited email:
    //    start | component    | sorted, with owner prepended
    //      a   | a, b, c      | [Ann, a@x.com, b@x.com, c@x.com]
    //      d   | d            | [Bob, d@x.com]
    //   -> both groups, sorted by name.
    //   The two Ann accounts merge because they SHARE b@x.com; two people with the same
    //   name and no shared email would stay separate, which is exactly why the union is
    //   over emails and the name is only carried along for output.
    //   Note g.computeIfAbsent runs for every email, including Bob's single one — without
    //   it, an account with one email would never appear in the graph at all and would
    //   be dropped from the result.
    //
    // =================================================================================
    static List<List<String>> mergeDfs(List<List<String>> accounts) {
        Map<String, List<String>> g = new HashMap<>();
        Map<String, String> owner = new HashMap<>();
        for (List<String> acc : accounts) {
            String first = acc.get(1);
            for (int i = 1; i < acc.size(); i++) {
                String e = acc.get(i);
                g.computeIfAbsent(e, k -> new ArrayList<>());
                owner.put(e, acc.get(0));
                if (i > 1) { g.get(first).add(e); g.get(e).add(first); }
            }
        }
        Map<String, Boolean> seen = new HashMap<>();
        List<List<String>> res = new ArrayList<>();
        for (String e : g.keySet()) {
            if (seen.containsKey(e)) continue;
            List<String> comp = new ArrayList<>();
            dfs(e, g, seen, comp);
            Collections.sort(comp);
            comp.add(0, owner.get(e));
            res.add(comp);
        }
        res.sort((a, b) -> a.get(0).compareTo(b.get(0)));   // deterministic output
        return res;
    }

    private static void dfs(String e, Map<String, List<String>> g, Map<String, Boolean> seen, List<String> comp) {
        seen.put(e, true);
        comp.add(e);
        for (String nb : g.get(e)) if (!seen.containsKey(nb)) dfs(nb, g, seen, comp);
    }

    // =================================================================================
    // * APPROACH 2 — DSU over account indices
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "DSU of size N (accounts). Walk every email: if it's new, map email -> account i; if
    // ?    already mapped to account j, union(i, j). Then, for each email, append it to the
    // ?    bucket of find(owner account). Finally, for each non-empty bucket, sort and prepend
    // ?    the root account's name.
    // ?    O(N*K α(N)) for unions plus sorting."
    //
    // * DRY RUN: a->0, b->0 ; account 1: b seen (0) -> union(1,0) ; c->1 ; d->2
    //   buckets: root 0: [a, b, c] ; root 2: [d] -> Ann [a,b,c], Bob [d]
    // * COMPLEXITY: Time O(N*K log(N*K)), Space O(N*K).
    // =================================================================================
    static List<List<String>> merge(List<List<String>> accounts) {
        int n = accounts.size();
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        Map<String, Integer> emailToAcc = new HashMap<>();
        for (int i = 0; i < n; i++) {
            for (int j = 1; j < accounts.get(i).size(); j++) {
                String e = accounts.get(i).get(j);
                Integer prev = emailToAcc.putIfAbsent(e, i);
                if (prev != null) p[find(p, i)] = find(p, prev);   // same person
            }
        }
        List<List<String>> buckets = new ArrayList<>();
        for (int i = 0; i < n; i++) buckets.add(new ArrayList<>());
        for (Map.Entry<String, Integer> en : emailToAcc.entrySet()) buckets.get(find(p, en.getValue())).add(en.getKey());
        List<List<String>> res = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (buckets.get(i).isEmpty()) continue;
            List<String> list = buckets.get(i);
            Collections.sort(list);
            list.add(0, accounts.get(i).get(0));
            res.add(list);
        }
        return res;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    public static void main(String[] args) {
        List<List<String>> acc = List.of(List.of("Ann", "a@x.com", "b@x.com"), List.of("Ann", "b@x.com", "c@x.com"), List.of("Bob", "d@x.com"));
        System.out.println(mergeDfs(acc));
        System.out.println(merge(acc));
    }
}
