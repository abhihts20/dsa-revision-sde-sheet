'use strict';
// #57 Sum of Array Elements
// Full walkthrough: src/main/java/a2z/m01_beginner/basicarrays/P057_SumOfArray.java

// APPROACH 1 — OPTIMAL: single loop accumulator. Time O(n), Space O(1).
function sumLoop(arr) {
    let sum = 0;
    for (const x of arr) sum += x;
    return sum;
}

// APPROACH 2 — reduce (same complexity, idiomatic JS). Time O(n), Space O(1).
const sumReduce = arr => arr.reduce((acc, x) => acc + x, 0);   // initial 0 handles []

function main() {
    const a = [4, -1, 7, 2];
    console.log('Loop  : ' + sumLoop(a));
    console.log('Stream: ' + sumReduce(a));
}

module.exports = { sumLoop, sumReduce };
if (require.main === module) main();
