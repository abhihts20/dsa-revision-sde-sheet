'use strict';
// #97 Move Zeros to End (keep the order of the non-zeros)
// Full walkthrough: src/main/java/a2z/m03_arrays/logicbuilding/P097_MoveZerosToEnd.java
const { show } = require('../../../lib/show');

// APPROACH 1 — BRUTE: copy non-zeros into a zero-filled temp array. Time O(n), Space O(n).
function moveZerosTemp(nums) {
    const temp = nums.filter(x => x !== 0);
    for (let i = 0; i < nums.length; i++) nums[i] = i < temp.length ? temp[i] : 0;
}

// APPROACH 2 — BETTER: compact non-zeros to the front, then fill the tail with zeros.
// Time O(n), Space O(1).
function moveZerosOverwrite(nums) {
    let k = 0;                                        // next position for a non-zero
    for (const x of nums) if (x !== 0) nums[k++] = x;
    while (k < nums.length) nums[k++] = 0;
}

// APPROACH 3 — OPTIMAL (Striver): j = leftmost zero; every non-zero after it is swapped
// into slot j, and j moves to the next zero. Time O(n), Space O(1), one pass of swaps.
function moveZeros(nums) {
    let j = nums.indexOf(0);
    if (j === -1) return;                             // no zeros
    for (let i = j + 1; i < nums.length; i++) {
        if (nums[i] !== 0) {
            [nums[i], nums[j]] = [nums[j], nums[i]];  // swap the non-zero into the zero slot
            j++;
        }
    }
}

function main() {
    const a = [3, 0, 0, 7, 2], b = [...a], c = [...a];
    moveZerosTemp(a);
    moveZerosOverwrite(b);
    moveZeros(c);
    console.log('Temp     : ' + show(a));
    console.log('Overwrite: ' + show(b));
    console.log('Swap     : ' + show(c));
}

module.exports = { moveZerosTemp, moveZerosOverwrite, moveZeros };
if (require.main === module) main();
