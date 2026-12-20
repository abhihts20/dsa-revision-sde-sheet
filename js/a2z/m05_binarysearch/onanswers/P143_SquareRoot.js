'use strict';
// #143 Find square root of a number: floor(sqrt(n)).
// Full walkthrough: src/main/java/a2z/m05_binarysearch/onanswers/P143_SquareRoot.java

// APPROACH 1 — BRUTE: try x = 1, 2, 3 ... while (x+1)^2 <= n. Time O(√n), Space O(1).
function sqrtLinear(n) {
    let x = 0;
    while ((x + 1) * (x + 1) <= n) x++;
    return x;
}

// APPROACH 2 — OPTIMAL: binary search on the ANSWER.
// check(x) = x*x <= n is true for x = 0..floor(√n) and false after (T T T F F), so find the
// last true. Comparing mid <= n / mid instead of mid*mid <= n avoids overflow in fixed-size
// integer languages (Java/C++). Time O(log n), Space O(1).
function sqrtBinary(n) {
    let low = 1, high = n, ans = 0;
    while (low <= high) {
        const mid = low + Math.floor((high - low) / 2);
        if (mid <= n / mid) { ans = mid; low = mid + 1; }   // valid; look for a larger one
        else high = mid - 1;
    }
    return ans;
}

// APPROACH 3 — Newton's method: x <- (x + n/x) / 2 converges to √n from above.
// Time ~O(log n) worst, much faster near the root. Space O(1).
function sqrtNewton(n) {
    if (n < 2) return n;
    let x = n;
    while (x > Math.floor(n / x)) x = Math.floor((x + Math.floor(n / x)) / 2);
    return x;
}

function main() {
    console.log('Linear: ' + sqrtLinear(30));
    console.log('Binary: ' + sqrtBinary(30) + ' ' + sqrtBinary(2147395599));
    console.log('Newton: ' + sqrtNewton(30) + ' ' + sqrtNewton(2147395599));
}

module.exports = { sqrtLinear, sqrtBinary, sqrtNewton };
if (require.main === module) main();
