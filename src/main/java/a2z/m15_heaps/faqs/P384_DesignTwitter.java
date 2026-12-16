package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * =====================================================================================
 * #384 Design Twitter
 * https://takeuforward.org/practice/dsa/design-twitter
 * =====================================================================================
 *
 * PROBLEM
 *   postTweet(user, tweet), getNewsFeed(user) -> 10 most recent tweet ids from the user and
 *   people they follow, follow(a, b), unfollow(a, b).
 *     postTweet(1,5), follow(1,2), postTweet(2,6), getNewsFeed(1) -> [6,5],
 *     unfollow(1,2), getNewsFeed(1) -> [5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. State:
 *    - global timestamp counter (increments per tweet) for recency
 *    - tweets: user -> list of (time, tweetId), appended in time order
 *    - following: user -> set of followees (a user always sees their own tweets)
 * 2. getNewsFeed approaches:
 *    - Brute: gather ALL tweets of the user + followees, sort by time, take 10:
 *      O(T log T).
 *    - Optimal: k-way merge with a max-heap seeded with each relevant user's LATEST
 *      tweet; pop 10 times, each time pushing that user's previous tweet:
 *      O(F + 10 log F) for F followees.
 * =====================================================================================
 */
public class P384_DesignTwitter {

    static class Twitter {
        private int time = 0;
        private final Map<Integer, List<int[]>> tweets = new HashMap<>();      // user -> [(time, id)]
        private final Map<Integer, Set<Integer>> following = new HashMap<>();

        void postTweet(int user, int tweetId) {
            tweets.computeIfAbsent(user, u -> new ArrayList<>()).add(new int[]{time++, tweetId});
        }

        void follow(int a, int b) {
            if (a != b) following.computeIfAbsent(a, u -> new HashSet<>()).add(b);
        }

        void unfollow(int a, int b) {
            Set<Integer> s = following.get(a);
            if (s != null) s.remove(b);
        }

        private Set<Integer> sources(int user) {
            Set<Integer> s = new HashSet<>(following.getOrDefault(user, Set.of()));
            s.add(user);                             // own tweets are always in the feed
            return s;
        }

        // =============================================================================
        // * APPROACH 1 — Gather everything, sort by time
        // =============================================================================
        // ? INTERVIEW SCRIPT (say this)
        // ?   "For the feed, I collect every tweet from the user and their followees, sort by
        // ?    timestamp descending, and take the first 10. Simple, but O(T log T) in the total
        // ?    number of tweets, even though I only need 10."
        //
        // * DRY RUN (user 1 posts tweet 5, follows user 2; user 2 posts tweet 6;
        //            then getNewsFeedBrute(1))
        //   sources(1) is user 1 plus everyone they follow, so {1, 2}.
        //    step    | detail
        //    gather  | user 1's tweets [(time 0, id 5)], user 2's [(time 1, id 6)]
        //            | all = [(0,5), (1,6)]
        //    sort    | descending by time -> [(1,6), (0,5)]
        //    take 10 | only 2 exist -> ids [6, 5]
        //   -> [6, 5], newest first.
        //   The cost is that it gathers EVERY tweet from every followee before discarding all
        //   but 10. A user following 1000 accounts with 1000 tweets each sorts a million
        //   entries to return ten.
        //   The k-way merge version seeds a max-heap with just the newest tweet from each
        //   followee and pops ten times, each pop pushing that followee's next tweet — so it
        //   touches O(followees + 10 log followees) entries regardless of how much history
        //   exists. Each list is already in time order, which is the property that makes it
        //   work.
        //
        // =============================================================================
        List<Integer> getNewsFeedBrute(int user) {
            List<int[]> all = new ArrayList<>();
            for (int u : sources(user)) all.addAll(tweets.getOrDefault(u, List.of()));
            all.sort((x, y) -> y[0] - x[0]);
            List<Integer> res = new ArrayList<>();
            for (int i = 0; i < Math.min(10, all.size()); i++) res.add(all.get(i)[1]);
            return res;
        }

        // =============================================================================
        // * APPROACH 2 — OPTIMAL: k-way merge with a max-heap
        // =============================================================================
        // ? INTERVIEW SCRIPT (say this)
        // ?   "Each user's tweet list is already in time order. To get the 10 most recent
        // ?    overall, I merge these lists from their ends using a max-heap keyed by
        // ?    timestamp. I seed the heap with each source user's latest tweet. Each time I pop
        // ?    the newest, add it to the feed, and push that user's previous tweet. After 10
        // ?    pops, or when the heap is empty, I'm done. That's O(F log F) for F sources
        // ?    instead of touching every tweet."
        //
        // * DRY RUN: user 1 follows 2. tweets: user1 [(0,5)], user2 [(1,6)]
        //   heap {(1,6),(0,5)} -> pop 6, pop 5 -> [6, 5]
        // =============================================================================
        List<Integer> getNewsFeed(int user) {
            PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[0] - x[0]);   // {time, id, user, index}
            for (int u : sources(user)) {
                List<int[]> list = tweets.get(u);
                if (list != null && !list.isEmpty()) {
                    int idx = list.size() - 1;       // latest tweet of u
                    pq.add(new int[]{list.get(idx)[0], list.get(idx)[1], u, idx});
                }
            }
            List<Integer> res = new ArrayList<>();
            while (!pq.isEmpty() && res.size() < 10) {
                int[] top = pq.poll();
                res.add(top[1]);
                int prevIdx = top[3] - 1;
                if (prevIdx >= 0) {                  // that user's next most recent tweet
                    int[] t = tweets.get(top[2]).get(prevIdx);
                    pq.add(new int[]{t[0], t[1], top[2], prevIdx});
                }
            }
            return res;
        }
    }

    public static void main(String[] args) {
        Twitter tw = new Twitter();
        tw.postTweet(1, 5);
        tw.follow(1, 2);
        tw.postTweet(2, 6);
        System.out.print(tw.getNewsFeedBrute(1) + " " + tw.getNewsFeed(1) + " ");   // [6, 5] [6, 5]
        tw.unfollow(1, 2);
        System.out.println(tw.getNewsFeedBrute(1) + " " + tw.getNewsFeed(1));        // [5] [5]
    }
}
