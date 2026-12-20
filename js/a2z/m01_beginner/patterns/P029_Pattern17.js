'use strict';
// #29 Pattern 17 — Centred letter hill: row i shows A..(A+i)..A centred.
// Full walkthrough: src/main/java/a2z/m01_beginner/patterns/P029_Pattern17.java

const letter = k => String.fromCharCode(65 + k);

// APPROACH 1 — Breakpoint technique
// Intuition: walk the 2i+1 columns, climbing the alphabet until the middle column
// (the breakpoint), then descending.
// Time O(n^2), Space O(1).
function printBreakpoint(n) {
    for (let i = 0; i < n; i++) {
        let row = ' '.repeat(n - i - 1);              // centring spaces
        let c = 0;
        const width = 2 * i + 1, breakpoint = Math.floor(width / 2);   // middle column
        for (let j = 0; j < width; j++) {
            row += letter(c);
            if (j < breakpoint) c++;                  // climbing
            else c--;                                 // descending
        }
        console.log(row);
    }
}

// APPROACH 2 — Distance-from-centre formula
// Intuition: in row i the centre column is i, and column j shows letter i - |i - j|.
// Example i = 2: columns 0..4 -> 0,1,2,1,0 -> A B C B A.
// Time O(n^2), Space O(n).
function printFormula(n) {
    for (let i = 0; i < n; i++) {
        let row = ' '.repeat(n - i - 1);
        for (let j = 0; j < 2 * i + 1; j++) row += letter(i - Math.abs(i - j));
        console.log(row);
    }
}

function main() {
    printBreakpoint(4);
    console.log('--');
    printFormula(4);
}

module.exports = { printBreakpoint, printFormula };
if (require.main === module) main();
