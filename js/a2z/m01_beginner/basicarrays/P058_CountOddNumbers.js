'use strict';
// #58 Count of odd numbers in Array
// Full walkthrough: src/main/java/a2z/m01_beginner/basicarrays/P058_CountOddNumbers.java

// APPROACH 1 — Modulo check. Time O(n), Space O(1).
// "!== 0" (not "=== 1") because -3 % 2 is -1 in JS, just like Java.
const countModulo = arr => arr.filter(x => x % 2 !== 0).length;

// APPROACH 2 — Bit trick: x & 1 is 1 exactly for odd numbers (negatives too, in two's
// complement). Time O(n), Space O(1).
const countBits = arr => arr.reduce((c, x) => c + (x & 1), 0);

function main() {
    const a = [2, 9, 11, 4, 7, -3];
    console.log('Modulo: ' + countModulo(a));
    console.log('Bits  : ' + countBits(a));
}

module.exports = { countModulo, countBits };
if (require.main === module) main();
