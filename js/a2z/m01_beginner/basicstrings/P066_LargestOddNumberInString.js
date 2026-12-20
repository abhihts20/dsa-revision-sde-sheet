'use strict';
// #66 Largest Odd Number in a String (as a substring, no leading zeros)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P066_LargestOddNumberInString.java

const stripLeadingZeros = t => t.replace(/^0+(?=.)/, '');   // keep at least one character

// APPROACH 1 — BRUTE: every substring ending in an odd digit; keep the largest
// (longer wins; equal length -> lexicographically larger). Time O(n^3), Space O(n).
function largestOddBrute(s) {
    let best = '';
    for (let i = 0; i < s.length; i++) {
        for (let j = i; j < s.length; j++) {
            if (Number(s[j]) % 2 === 0) continue;     // must end with an odd digit
            const sub = stripLeadingZeros(s.slice(i, j + 1));
            if (sub.length > best.length || (sub.length === best.length && sub > best)) best = sub;
        }
    }
    return best;
}

// APPROACH 2 — OPTIMAL: the longest valid number starts at the first non-zero digit and
// ends at the RIGHTMOST odd digit. Time O(n), Space O(1).
// Example "0214638": last odd digit is '3' (index 5), skip the leading '0' -> "21463".
function largestOdd(s) {
    let end = -1;
    for (let i = s.length - 1; i >= 0; i--) if (Number(s[i]) % 2 === 1) { end = i; break; }
    if (end === -1) return '';
    let start = 0;
    while (start <= end && s[start] === '0') start++;   // skip leading zeros
    return s.slice(start, end + 1);
}

function main() {
    for (const s of ['0472', '5347', '0214638', '2468']) {
        console.log(s + " -> brute='" + largestOddBrute(s) + "' optimal='" + largestOdd(s) + "'");
    }
}

module.exports = { largestOddBrute, largestOdd };
if (require.main === module) main();
