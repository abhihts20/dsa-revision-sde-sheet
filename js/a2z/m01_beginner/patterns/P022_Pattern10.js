'use strict';
// #22 Pattern 10 — Sideways half diamond: 1..n stars, then n-1..1.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P022_Pattern10.java

// APPROACH 1 — Two halves: grow, then shrink
// Time O(n^2), Space O(1).
function printTwoHalves(n) {
    for (let i = 1; i <= n; i++) console.log('*'.repeat(i));        // growing half
    for (let i = n - 1; i >= 1; i--) console.log('*'.repeat(i));    // shrinking half (widest row not repeated)
}

// APPROACH 2 — One loop with a mirrored formula
// Intuition: over 2n-1 rows, stars = r up to the middle, then 2n - r.
// Time O(n^2), Space O(1).
function printOneLoop(n) {
    for (let r = 1; r <= 2 * n - 1; r++) {
        const stars = r <= n ? r : 2 * n - r;         // mirror after the middle row
        console.log('*'.repeat(stars));
    }
}

function main() {
    printTwoHalves(3);
    console.log('--');
    printOneLoop(3);
}

module.exports = { printTwoHalves, printOneLoop };
if (require.main === module) main();
