'use strict';
// #65 Palindrome Check
// Full walkthrough: src/main/java/a2z/m01_beginner/basicstrings/P065_PalindromeCheck.java

// APPROACH 1 — BRUTE: compare with the reversed string. Time O(n), Space O(n).
const isPalindromeReverse = s => s === [...s].reverse().join('');

// APPROACH 2 — OPTIMAL: two pointers from both ends; any mismatching mirror pair fails.
// Time O(n), Space O(1).
function isPalindrome(s) {
    for (let l = 0, r = s.length - 1; l < r; l++, r--) if (s[l] !== s[r]) return false;
    return true;
}

function main() {
    console.log('Reverse : ' + isPalindromeReverse('racecar'));
    console.log('Pointers: ' + isPalindrome('racecar'));
    console.log('Pointers: ' + isPalindrome('abca'));
}

module.exports = { isPalindromeReverse, isPalindrome };
if (require.main === module) main();
