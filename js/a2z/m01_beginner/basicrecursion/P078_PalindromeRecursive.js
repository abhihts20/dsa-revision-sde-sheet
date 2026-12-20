'use strict';
// #78 Check if String is Palindrome or Not (recursion)
// Full walkthrough: src/main/java/a2z/m01_beginner/basicrecursion/P078_PalindromeRecursive.java

// APPROACH 1 — Recursion on i with mirror n-1-i: the outer pair must match, then the
// inner string must be a palindrome. Time O(n), Space O(n) stack.
function isPalindrome(s, i) {
    const n = s.length;
    if (i >= Math.floor(n / 2)) return true;          // crossed the middle
    if (s[i] !== s[n - 1 - i]) return false;          // outer pair mismatch
    return isPalindrome(s, i + 1);
}

// APPROACH 2 — Iterative two pointers (what you'd use in production). Time O(n), Space O(1).
function isPalindromeIterative(s) {
    for (let l = 0, r = s.length - 1; l < r; l++, r--) if (s[l] !== s[r]) return false;
    return true;
}

function main() {
    console.log('Recursive: ' + isPalindrome('level', 0) + ' ' + isPalindrome('hello', 0));
    console.log('Iterative: ' + isPalindromeIterative('level'));
}

module.exports = { isPalindrome, isPalindromeIterative };
if (require.main === module) main();
