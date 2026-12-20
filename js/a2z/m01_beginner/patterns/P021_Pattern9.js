'use strict';
// #21 Pattern 9 — Diamond: Pattern 7 (pyramid) followed by Pattern 8 (inverted pyramid).
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P021_Pattern9.java

// APPROACH 1 — Compose two known patterns
// Time O(n^2), Space O(1).
function printComposed(n) {
    for (let i = 1; i <= n; i++) console.log(' '.repeat(n - i) + '*'.repeat(2 * i - 1));   // upper half
    for (let i = 0; i < n; i++) console.log(' '.repeat(i) + '*'.repeat(2 * (n - i) - 1));  // lower half
}

// APPROACH 2 — One loop over 2n rows with a mirrored "level"
// Intuition: level goes 1..n then n..1; each row is a pyramid row of that level.
// Time O(n^2), Space O(n).
function printSingleLoop(n) {
    for (let r = 0; r < 2 * n; r++) {
        const level = r < n ? r + 1 : 2 * n - r;      // 1..n then n..1
        console.log(' '.repeat(n - level) + '*'.repeat(2 * level - 1));
    }
}

function main() {
    printComposed(3);
    console.log('--');
    printSingleLoop(3);
}

module.exports = { printComposed, printSingleLoop };
if (require.main === module) main();
