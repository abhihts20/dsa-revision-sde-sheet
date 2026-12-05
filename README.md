# Striver A2Z DSA Sheet: Java Solutions

Interview-ready Java solutions for every problem in the Striver A2Z DSA sheet (449 problems), plus a [Patterns section](#patterns-section) with 18 per-topic pattern guides and 89 extra pattern-based practice questions.

Every file is self-contained and follows the same layout:

- **Problem statement and examples**
- **How to present it in an interview**: clarifying questions, the brute -> better -> optimal story, the key insight and a complexity table
- **Every approach** (brute, better, all optimals), each with:
  - intuition and an *interview script* (what to say out loud)
  - algorithm steps, a dry run, why it works, and edge cases
  - time and space complexity
  - line-by-line commented code
- A `main()` that runs every approach on the sample input, with expected outputs in comments

## Build and run

Requires JDK 21 (no Maven needed):

```bash
./build.sh                                            # compile everything into out/
./build.sh a2z.m03_arrays.medium.P115_KadanesAlgorithm  # compile + run one problem
java -cp out a2z.m17_dp.strings.P480_EditDistance       # run an already-compiled problem
```

## Read it in the browser

A reading UI over every file in `src/main/java` — the notes, interview scripts, dry runs and
commented code laid out for revision instead of scrolling through Java files.

```bash
python3 tools/build_ui.py        # parse src/main/java -> docs/data/*.json (re-run after editing solutions)
python3 -m http.server 4173 --directory docs
```

Then open <http://localhost:4173>.

- **Topic tree and search** over all 558 files; `/` focuses search. Modules are numbered,
  the current problem is highlighted, and difficulty folders sort by difficulty.
- **One card per approach** (brute -> better -> optimal -> follow-up), collapsible, with the
  intuition, interview script, algorithm, dry run, complexity and edge cases styled by their
  `?` / `*` / `!` markers.
- **Four reading modes** — `Full`, `Notes` (code hidden: read the idea, write the code yourself),
  `Code` (notes hidden: read the code, recall why it works), `Comments` (syntax dimmed so the
  inline comments stand out). Keys `1` `2` `3` `4`.
- **Revision tracking** — mark problems revised (`r`); progress is kept in the browser.
- Keys: `j` / `k` next & previous, `e` / `c` expand & collapse all, `t` theme (light by default).

It is plain HTML/CSS/JS with no dependencies and no network calls. The typefaces — Space Grotesk
for headings, IBM Plex Sans for prose, IBM Plex Mono for code — are bundled in `docs/fonts/`
(SIL OFL, licences included) rather than pulled from a CDN, so `docs/` works offline and as a
GitHub Pages site as-is.

Lesson-only and contest entries in the sheet have no file; where a lesson's theory is
needed, it is folded into the header of the closest problem (e.g. DP intro -> #438,
MST theory -> #427, string hashing -> #502, trie bit tricks -> #496).

## Index

## 1. Beginner (Basics, Patterns, Maths, Arrays, Hashing, Strings, Recursion)

| # | Problem | File |
|---|---------|------|
| 13 | Pattern 1 — Solid square | [P013_Pattern1.java](src/main/java/a2z/m01_beginner/patterns/P013_Pattern1.java) |
| 14 | Pattern 2 — Right-angled star triangle | [P014_Pattern2.java](src/main/java/a2z/m01_beginner/patterns/P014_Pattern2.java) |
| 15 | Pattern 3 — Number triangle 1..i | [P015_Pattern3.java](src/main/java/a2z/m01_beginner/patterns/P015_Pattern3.java) |
| 16 | Pattern 4 — Row number repeated | [P016_Pattern4.java](src/main/java/a2z/m01_beginner/patterns/P016_Pattern4.java) |
| 17 | Pattern 5 — Inverted star triangle | [P017_Pattern5.java](src/main/java/a2z/m01_beginner/patterns/P017_Pattern5.java) |
| 18 | Pattern 6 — Inverted number triangle | [P018_Pattern6.java](src/main/java/a2z/m01_beginner/patterns/P018_Pattern6.java) |
| 19 | Pattern 7 — Centred star pyramid | [P019_Pattern7.java](src/main/java/a2z/m01_beginner/patterns/P019_Pattern7.java) |
| 20 | Pattern 8 — Inverted centred pyramid | [P020_Pattern8.java](src/main/java/a2z/m01_beginner/patterns/P020_Pattern8.java) |
| 21 | Pattern 9 — Diamond (pyramid + inverted pyramid) | [P021_Pattern9.java](src/main/java/a2z/m01_beginner/patterns/P021_Pattern9.java) |
| 22 | Pattern 10 — Sideways half diamond | [P022_Pattern10.java](src/main/java/a2z/m01_beginner/patterns/P022_Pattern10.java) |
| 23 | Pattern 11 — Binary number triangle | [P023_Pattern11.java](src/main/java/a2z/m01_beginner/patterns/P023_Pattern11.java) |
| 24 | Pattern 12 — Number crown | [P024_Pattern12.java](src/main/java/a2z/m01_beginner/patterns/P024_Pattern12.java) |
| 25 | Pattern 13 — Floyd's triangle | [P025_Pattern13.java](src/main/java/a2z/m01_beginner/patterns/P025_Pattern13.java) |
| 26 | Pattern 14 — Letter triangle A.. | [P026_Pattern14.java](src/main/java/a2z/m01_beginner/patterns/P026_Pattern14.java) |
| 27 | Pattern 15 — Inverted letter triangle | [P027_Pattern15.java](src/main/java/a2z/m01_beginner/patterns/P027_Pattern15.java) |
| 28 | Pattern 16 — Letter repeated per row | [P028_Pattern16.java](src/main/java/a2z/m01_beginner/patterns/P028_Pattern16.java) |
| 29 | Pattern 17 — Centred letter hill | [P029_Pattern17.java](src/main/java/a2z/m01_beginner/patterns/P029_Pattern17.java) |
| 30 | Pattern 18 — Letter triangle from the n-th letter | [P030_Pattern18.java](src/main/java/a2z/m01_beginner/patterns/P030_Pattern18.java) |
| 31 | Pattern 19 — Symmetric void | [P031_Pattern19.java](src/main/java/a2z/m01_beginner/patterns/P031_Pattern19.java) |
| 32 | Pattern 20 — Butterfly | [P032_Pattern20.java](src/main/java/a2z/m01_beginner/patterns/P032_Pattern20.java) |
| 33 | Pattern 21 — Hollow square | [P033_Pattern21.java](src/main/java/a2z/m01_beginner/patterns/P033_Pattern21.java) |
| 34 | Pattern 22 — Concentric number squares | [P034_Pattern22.java](src/main/java/a2z/m01_beginner/patterns/P034_Pattern22.java) |
| 44 | Count all Digits of a Number | [P044_CountAllDigits.java](src/main/java/a2z/m01_beginner/basicmaths/P044_CountAllDigits.java) |
| 45 | Count number of odd digits in a number | [P045_CountOddDigits.java](src/main/java/a2z/m01_beginner/basicmaths/P045_CountOddDigits.java) |
| 46 | Reverse a number | [P046_ReverseNumber.java](src/main/java/a2z/m01_beginner/basicmaths/P046_ReverseNumber.java) |
| 47 | Palindrome Number | [P047_PalindromeNumber.java](src/main/java/a2z/m01_beginner/basicmaths/P047_PalindromeNumber.java) |
| 48 | Return the Largest Digit in a Number | [P048_LargestDigit.java](src/main/java/a2z/m01_beginner/basicmaths/P048_LargestDigit.java) |
| 49 | Factorial of a given number | [P049_Factorial.java](src/main/java/a2z/m01_beginner/basicmaths/P049_Factorial.java) |
| 50 | Check if the Number is Armstrong | [P050_ArmstrongNumber.java](src/main/java/a2z/m01_beginner/basicmaths/P050_ArmstrongNumber.java) |
| 51 | Check for Perfect Number | [P051_PerfectNumber.java](src/main/java/a2z/m01_beginner/basicmaths/P051_PerfectNumber.java) |
| 52 | Check for Prime Number | [P052_CheckPrime.java](src/main/java/a2z/m01_beginner/basicmaths/P052_CheckPrime.java) |
| 53 | Count of Prime Numbers till N | [P053_CountPrimesTillN.java](src/main/java/a2z/m01_beginner/basicmaths/P053_CountPrimesTillN.java) |
| 54 | GCD of Two Numbers | [P054_GCD.java](src/main/java/a2z/m01_beginner/basicmaths/P054_GCD.java) |
| 55 | LCM of two numbers | [P055_LCM.java](src/main/java/a2z/m01_beginner/basicmaths/P055_LCM.java) |
| 56 | Divisors of a Number | [P056_DivisorsOfNumber.java](src/main/java/a2z/m01_beginner/basicmaths/P056_DivisorsOfNumber.java) |
| 57 | Sum of Array Elements | [P057_SumOfArray.java](src/main/java/a2z/m01_beginner/basicarrays/P057_SumOfArray.java) |
| 58 | Count of odd numbers in Array | [P058_CountOddNumbers.java](src/main/java/a2z/m01_beginner/basicarrays/P058_CountOddNumbers.java) |
| 59 | Check if the Array is Sorted I | [P059_CheckArraySorted.java](src/main/java/a2z/m01_beginner/basicarrays/P059_CheckArraySorted.java) |
| 60 | Reverse an array | [P060_ReverseArray.java](src/main/java/a2z/m01_beginner/basicarrays/P060_ReverseArray.java) |
| 61 | Highest Occurring Element in an Array | [P061_HighestOccurringElement.java](src/main/java/a2z/m01_beginner/basichashing/P061_HighestOccurringElement.java) |
| 62 | Second Highest Occurring Element | [P062_SecondHighestOccurringElement.java](src/main/java/a2z/m01_beginner/basichashing/P062_SecondHighestOccurringElement.java) |
| 63 | Sum of Highest and Lowest Frequency | [P063_SumHighestLowestFrequency.java](src/main/java/a2z/m01_beginner/basichashing/P063_SumHighestLowestFrequency.java) |
| 64 | Reverse a String II | [P064_ReverseStringII.java](src/main/java/a2z/m01_beginner/basicstrings/P064_ReverseStringII.java) |
| 65 | Palindrome Check | [P065_PalindromeCheck.java](src/main/java/a2z/m01_beginner/basicstrings/P065_PalindromeCheck.java) |
| 66 | Largest Odd Number in a String | [P066_LargestOddNumberInString.java](src/main/java/a2z/m01_beginner/basicstrings/P066_LargestOddNumberInString.java) |
| 67 | Longest Common Prefix | [P067_LongestCommonPrefix.java](src/main/java/a2z/m01_beginner/basicstrings/P067_LongestCommonPrefix.java) |
| 68 | Isomorphic Strings | [P068_IsomorphicStrings.java](src/main/java/a2z/m01_beginner/basicstrings/P068_IsomorphicStrings.java) |
| 69 | Rotate String | [P069_RotateString.java](src/main/java/a2z/m01_beginner/basicstrings/P069_RotateString.java) |
| 70 | Valid Anagram | [P070_ValidAnagram.java](src/main/java/a2z/m01_beginner/basicstrings/P070_ValidAnagram.java) |
| 71 | Sort Characters by Frequency | [P071_SortCharactersByFrequency.java](src/main/java/a2z/m01_beginner/basicstrings/P071_SortCharactersByFrequency.java) |
| 74 | Sum of First N Numbers | [P074_SumOfFirstN.java](src/main/java/a2z/m01_beginner/basicrecursion/P074_SumOfFirstN.java) |
| 75 | Factorial of a Given Number (recursion) | [P075_FactorialRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P075_FactorialRecursive.java) |
| 76 | Sum of Array Elements II (recursion) | [P076_SumOfArrayRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P076_SumOfArrayRecursive.java) |
| 77 | Reverse a String I (recursion) | [P077_ReverseStringRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P077_ReverseStringRecursive.java) |
| 78 | Check if String is Palindrome or Not (recursion) | [P078_PalindromeRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P078_PalindromeRecursive.java) |
| 79 | Check if a Number is Prime or Not (recursion) | [P079_PrimeRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P079_PrimeRecursive.java) |
| 80 | Reverse an array 2 (recursion) | [P080_ReverseArrayRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P080_ReverseArrayRecursive.java) |
| 81 | Check if the Array is Sorted II (recursion) | [P081_CheckSortedRecursive.java](src/main/java/a2z/m01_beginner/basicrecursion/P081_CheckSortedRecursive.java) |
| 82 | Sum of Digits in a Given Number (digital root) | [P082_SumOfDigitsRepeated.java](src/main/java/a2z/m01_beginner/basicrecursion/P082_SumOfDigitsRepeated.java) |
| 83 | Fibonacci Number | [P083_Fibonacci.java](src/main/java/a2z/m01_beginner/basicrecursion/P083_Fibonacci.java) |

## 2. Sorting

| # | Problem | File |
|---|---------|------|
| 84 | Selection Sort | [P084_SelectionSort.java](src/main/java/a2z/m02_sorting/P084_SelectionSort.java) |
| 85 | Bubble Sort | [P085_BubbleSort.java](src/main/java/a2z/m02_sorting/P085_BubbleSort.java) |
| 86 | Insertion Sorting | [P086_InsertionSort.java](src/main/java/a2z/m02_sorting/P086_InsertionSort.java) |
| 87 | Merge Sorting | [P087_MergeSort.java](src/main/java/a2z/m02_sorting/P087_MergeSort.java) |
| 88 | Quick Sorting | [P088_QuickSort.java](src/main/java/a2z/m02_sorting/P088_QuickSort.java) |
| 89 | Recursive Bubble Sort | [P089_RecursiveBubbleSort.java](src/main/java/a2z/m02_sorting/P089_RecursiveBubbleSort.java) |
| 90 | Recursive Insertion Sort | [P090_RecursiveInsertionSort.java](src/main/java/a2z/m02_sorting/P090_RecursiveInsertionSort.java) |

## 3. Arrays

| # | Problem | File |
|---|---------|------|
| 91 | Linear Search | [P091_LinearSearch.java](src/main/java/a2z/m03_arrays/fundamentals/P091_LinearSearch.java) |
| 92 | Largest Element | [P092_LargestElement.java](src/main/java/a2z/m03_arrays/fundamentals/P092_LargestElement.java) |
| 93 | Second Largest Element | [P093_SecondLargestElement.java](src/main/java/a2z/m03_arrays/fundamentals/P093_SecondLargestElement.java) |
| 94 | Maximum Consecutive Ones | [P094_MaxConsecutiveOnes.java](src/main/java/a2z/m03_arrays/fundamentals/P094_MaxConsecutiveOnes.java) |
| 95 | Left Rotate Array by One | [P095_LeftRotateByOne.java](src/main/java/a2z/m03_arrays/fundamentals/P095_LeftRotateByOne.java) |
| 96 | Left Rotate Array by K Places | [P096_LeftRotateByK.java](src/main/java/a2z/m03_arrays/fundamentals/P096_LeftRotateByK.java) |
| 97 | Move Zeros to End | [P097_MoveZerosToEnd.java](src/main/java/a2z/m03_arrays/logicbuilding/P097_MoveZerosToEnd.java) |
| 98 | Remove duplicates from sorted array | [P098_RemoveDuplicatesSorted.java](src/main/java/a2z/m03_arrays/logicbuilding/P098_RemoveDuplicatesSorted.java) |
| 99 | Find missing number | [P099_FindMissingNumber.java](src/main/java/a2z/m03_arrays/logicbuilding/P099_FindMissingNumber.java) |
| 100 | Union of two sorted arrays | [P100_UnionOfSortedArrays.java](src/main/java/a2z/m03_arrays/logicbuilding/P100_UnionOfSortedArrays.java) |
| 101 | Intersection of two sorted arrays | [P101_IntersectionOfSortedArrays.java](src/main/java/a2z/m03_arrays/logicbuilding/P101_IntersectionOfSortedArrays.java) |
| 102 | Majority Element-I | [P102_MajorityElementI.java](src/main/java/a2z/m03_arrays/medium/P102_MajorityElementI.java) |
| 103 | Leaders in an Array | [P103_LeadersInArray.java](src/main/java/a2z/m03_arrays/medium/P103_LeadersInArray.java) |
| 104 | Rearrange array elements by sign | [P104_RearrangeBySign.java](src/main/java/a2z/m03_arrays/medium/P104_RearrangeBySign.java) |
| 105 | Print the matrix in spiral manner | [P105_SpiralMatrix.java](src/main/java/a2z/m03_arrays/medium/P105_SpiralMatrix.java) |
| 106 | Pascal's Triangle I  (value at a given row and column) | [P106_PascalsTriangleI.java](src/main/java/a2z/m03_arrays/medium/P106_PascalsTriangleI.java) |
| 107 | Pascal's Triangle II  (an entire row) | [P107_PascalsTriangleII.java](src/main/java/a2z/m03_arrays/medium/P107_PascalsTriangleII.java) |
| 108 | Pascal's Triangle III  (first n rows) | [P108_PascalsTriangleIII.java](src/main/java/a2z/m03_arrays/medium/P108_PascalsTriangleIII.java) |
| 109 | Rotate matrix by 90 degrees | [P109_RotateMatrix90.java](src/main/java/a2z/m03_arrays/medium/P109_RotateMatrix90.java) |
| 110 | Set Matrix Zeroes | [P110_SetMatrixZeroes.java](src/main/java/a2z/m03_arrays/medium/P110_SetMatrixZeroes.java) |
| 111 | Two Sum | [P111_TwoSum.java](src/main/java/a2z/m03_arrays/medium/P111_TwoSum.java) |
| 112 | 3 Sum | [P112_ThreeSum.java](src/main/java/a2z/m03_arrays/medium/P112_ThreeSum.java) |
| 113 | 4 Sum | [P113_FourSum.java](src/main/java/a2z/m03_arrays/medium/P113_FourSum.java) |
| 114 | Sort an array of 0's 1's and 2's  (Dutch National Flag) | [P114_Sort012.java](src/main/java/a2z/m03_arrays/medium/P114_Sort012.java) |
| 115 | Kadane's Algorithm (Maximum Subarray Sum) | [P115_KadanesAlgorithm.java](src/main/java/a2z/m03_arrays/medium/P115_KadanesAlgorithm.java) |
| 116 | Next Permutation | [P116_NextPermutation.java](src/main/java/a2z/m03_arrays/medium/P116_NextPermutation.java) |
| 117 | Majority Element-II | [P117_MajorityElementII.java](src/main/java/a2z/m03_arrays/hard/P117_MajorityElementII.java) |
| 118 | Find the repeating and missing number | [P118_RepeatingAndMissing.java](src/main/java/a2z/m03_arrays/hard/P118_RepeatingAndMissing.java) |
| 119 | Count Inversions | [P119_CountInversions.java](src/main/java/a2z/m03_arrays/hard/P119_CountInversions.java) |
| 120 | Reverse Pairs | [P120_ReversePairs.java](src/main/java/a2z/m03_arrays/hard/P120_ReversePairs.java) |
| 121 | Maximum Product Subarray in an Array | [P121_MaxProductSubarray.java](src/main/java/a2z/m03_arrays/hard/P121_MaxProductSubarray.java) |
| 122 | Merge two sorted arrays without extra space | [P122_MergeSortedWithoutExtraSpace.java](src/main/java/a2z/m03_arrays/hard/P122_MergeSortedWithoutExtraSpace.java) |

## 4. Hashing

| # | Problem | File |
|---|---------|------|
| 125 | Longest Consecutive Sequence in an Array | [P125_LongestConsecutiveSequence.java](src/main/java/a2z/m04_hashing/P125_LongestConsecutiveSequence.java) |
| 126 | Longest subarray with sum K | [P126_LongestSubarraySumK.java](src/main/java/a2z/m04_hashing/P126_LongestSubarraySumK.java) |
| 127 | Largest Subarray with Sum 0 | [P127_LargestSubarraySum0.java](src/main/java/a2z/m04_hashing/P127_LargestSubarraySum0.java) |
| 128 | Count subarrays with given sum | [P128_CountSubarraysSumK.java](src/main/java/a2z/m04_hashing/P128_CountSubarraysSumK.java) |
| 129 | Count subarrays with given xor K | [P129_CountSubarraysXorK.java](src/main/java/a2z/m04_hashing/P129_CountSubarraysXorK.java) |

## 5. Binary Search

| # | Problem | File |
|---|---------|------|
| 131 | Search X in sorted array (Binary Search) | [P131_BinarySearch.java](src/main/java/a2z/m05_binarysearch/fundamentals/P131_BinarySearch.java) |
| 132 | Lower Bound | [P132_LowerBound.java](src/main/java/a2z/m05_binarysearch/fundamentals/P132_LowerBound.java) |
| 133 | Upper Bound | [P133_UpperBound.java](src/main/java/a2z/m05_binarysearch/fundamentals/P133_UpperBound.java) |
| 134 | Search insert position | [P134_SearchInsertPosition.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P134_SearchInsertPosition.java) |
| 135 | Floor and Ceil in Sorted Array | [P135_FloorAndCeil.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P135_FloorAndCeil.java) |
| 136 | First and last occurrence | [P136_FirstAndLastOccurrence.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P136_FirstAndLastOccurrence.java) |
| 137 | Search in rotated sorted array-I | [P137_SearchRotatedSortedArrayI.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P137_SearchRotatedSortedArrayI.java) |
| 138 | Search in rotated sorted array-II  (duplicates allowed) | [P138_SearchRotatedSortedArrayII.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P138_SearchRotatedSortedArrayII.java) |
| 139 | Find minimum in Rotated Sorted Array | [P139_MinimumInRotatedSortedArray.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P139_MinimumInRotatedSortedArray.java) |
| 140 | Find out how many times the array is rotated | [P140_TimesArrayRotated.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P140_TimesArrayRotated.java) |
| 141 | Single element in sorted array | [P141_SingleElementInSortedArray.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P141_SingleElementInSortedArray.java) |
| 142 | Count Occurrences in a Sorted Array | [P142_CountOccurrences.java](src/main/java/a2z/m05_binarysearch/logicbuilding/P142_CountOccurrences.java) |
| 143 | Find square root of a number | [P143_SquareRoot.java](src/main/java/a2z/m05_binarysearch/onanswers/P143_SquareRoot.java) |
| 144 | Find Nth root of a number | [P144_NthRoot.java](src/main/java/a2z/m05_binarysearch/onanswers/P144_NthRoot.java) |
| 145 | Find the smallest divisor | [P145_SmallestDivisor.java](src/main/java/a2z/m05_binarysearch/onanswers/P145_SmallestDivisor.java) |
| 146 | Koko eating bananas | [P146_KokoEatingBananas.java](src/main/java/a2z/m05_binarysearch/onanswers/P146_KokoEatingBananas.java) |
| 147 | Minimum days to make M bouquets | [P147_MinDaysForBouquets.java](src/main/java/a2z/m05_binarysearch/onanswers/P147_MinDaysForBouquets.java) |
| 148 | Capacity to Ship Packages Within D Days | [P148_ShipPackagesWithinDDays.java](src/main/java/a2z/m05_binarysearch/onanswers/P148_ShipPackagesWithinDDays.java) |
| 149 | Kth Missing Positive Number | [P149_KthMissingPositive.java](src/main/java/a2z/m05_binarysearch/onanswers/P149_KthMissingPositive.java) |
| 150 | Painter's Partition | [P150_PaintersPartition.java](src/main/java/a2z/m05_binarysearch/onanswers/P150_PaintersPartition.java) |
| 151 | Aggressive Cows | [P151_AggressiveCows.java](src/main/java/a2z/m05_binarysearch/faqs/P151_AggressiveCows.java) |
| 152 | Book Allocation Problem | [P152_BookAllocation.java](src/main/java/a2z/m05_binarysearch/faqs/P152_BookAllocation.java) |
| 153 | Find peak element | [P153_FindPeakElement.java](src/main/java/a2z/m05_binarysearch/faqs/P153_FindPeakElement.java) |
| 154 | Median of 2 sorted arrays | [P154_MedianOfTwoSortedArrays.java](src/main/java/a2z/m05_binarysearch/faqs/P154_MedianOfTwoSortedArrays.java) |
| 155 | Kth element of 2 sorted arrays | [P155_KthElementOfTwoSortedArrays.java](src/main/java/a2z/m05_binarysearch/faqs/P155_KthElementOfTwoSortedArrays.java) |
| 156 | Minimize Max Distance to Gas Station | [P156_MinimiseMaxDistanceGasStation.java](src/main/java/a2z/m05_binarysearch/faqs/P156_MinimiseMaxDistanceGasStation.java) |
| 157 | Split array - largest sum | [P157_SplitArrayLargestSum.java](src/main/java/a2z/m05_binarysearch/faqs/P157_SplitArrayLargestSum.java) |
| 158 | Find row with maximum 1's | [P158_RowWithMaxOnes.java](src/main/java/a2z/m05_binarysearch/twod/P158_RowWithMaxOnes.java) |
| 159 | Search in a 2D Matrix | [P159_SearchIn2DMatrix.java](src/main/java/a2z/m05_binarysearch/twod/P159_SearchIn2DMatrix.java) |
| 160 | Search in 2D matrix - II | [P160_SearchIn2DMatrixII.java](src/main/java/a2z/m05_binarysearch/twod/P160_SearchIn2DMatrixII.java) |
| 161 | Find Peak Element - II | [P161_FindPeakElementII.java](src/main/java/a2z/m05_binarysearch/twod/P161_FindPeakElementII.java) |
| 162 | Matrix Median | [P162_MatrixMedian.java](src/main/java/a2z/m05_binarysearch/twod/P162_MatrixMedian.java) |

## 6. Strings

| # | Problem | File |
|---|---------|------|
| 164 | Remove Outermost Parentheses | [P164_RemoveOutermostParentheses.java](src/main/java/a2z/m06_strings/P164_RemoveOutermostParentheses.java) |
| 165 | Maximum Nesting Depth of the Parentheses | [P165_MaxNestingDepth.java](src/main/java/a2z/m06_strings/P165_MaxNestingDepth.java) |
| 166 | Roman to Integer | [P166_RomanToInteger.java](src/main/java/a2z/m06_strings/P166_RomanToInteger.java) |
| 167 | String to Integer (atoi) | [P167_StringToIntegerAtoi.java](src/main/java/a2z/m06_strings/P167_StringToIntegerAtoi.java) |
| 169 | Longest Palindromic Substring | [P169_LongestPalindromicSubstring.java](src/main/java/a2z/m06_strings/P169_LongestPalindromicSubstring.java) |
| 170 | Sum of Beauty of All Substrings | [P170_SumOfBeautyOfSubstrings.java](src/main/java/a2z/m06_strings/P170_SumOfBeautyOfSubstrings.java) |

## 7. Recursion & Backtracking

| # | Problem | File |
|---|---------|------|
| 171 | Pow(x, n) | [P171_PowXN.java](src/main/java/a2z/m07_recursion/implementation/P171_PowXN.java) |
| 172 | Generate Parentheses | [P172_GenerateParentheses.java](src/main/java/a2z/m07_recursion/implementation/P172_GenerateParentheses.java) |
| 173 | Power Set | [P173_PowerSet.java](src/main/java/a2z/m07_recursion/implementation/P173_PowerSet.java) |
| 174 | Count Good Numbers | [P174_CountGoodNumbers.java](src/main/java/a2z/m07_recursion/implementation/P174_CountGoodNumbers.java) |
| 175 | Reverse a Stack | [P175_ReverseStack.java](src/main/java/a2z/m07_recursion/implementation/P175_ReverseStack.java) |
| 177 | Check if there exists a subsequence with sum K | [P177_SubsequenceWithSumK.java](src/main/java/a2z/m07_recursion/subsequences/P177_SubsequenceWithSumK.java) |
| 178 | Count all subsequences with sum K | [P178_CountSubsequencesSumK.java](src/main/java/a2z/m07_recursion/subsequences/P178_CountSubsequencesSumK.java) |
| 179 | Generate Binary Strings Without Consecutive 1s | [P179_BinaryStringsNoConsecutiveOnes.java](src/main/java/a2z/m07_recursion/subsequences/P179_BinaryStringsNoConsecutiveOnes.java) |
| 180 | Combination Sum | [P180_CombinationSum.java](src/main/java/a2z/m07_recursion/medium/P180_CombinationSum.java) |
| 181 | Combination Sum II | [P181_CombinationSumII.java](src/main/java/a2z/m07_recursion/medium/P181_CombinationSumII.java) |
| 182 | Subsets I  (subset sums) | [P182_SubsetSums.java](src/main/java/a2z/m07_recursion/medium/P182_SubsetSums.java) |
| 183 | Subsets II | [P183_SubsetsII.java](src/main/java/a2z/m07_recursion/medium/P183_SubsetsII.java) |
| 184 | Combination Sum III | [P184_CombinationSumIII.java](src/main/java/a2z/m07_recursion/medium/P184_CombinationSumIII.java) |
| 185 | Letter Combinations of a Phone Number | [P185_LetterCombinationsPhone.java](src/main/java/a2z/m07_recursion/hard/P185_LetterCombinationsPhone.java) |
| 186 | Palindrome partitioning | [P186_PalindromePartitioning.java](src/main/java/a2z/m07_recursion/hard/P186_PalindromePartitioning.java) |
| 187 | Word Search | [P187_WordSearch.java](src/main/java/a2z/m07_recursion/hard/P187_WordSearch.java) |
| 188 | N Queen | [P188_NQueens.java](src/main/java/a2z/m07_recursion/hard/P188_NQueens.java) |
| 189 | Rat in a Maze | [P189_RatInAMaze.java](src/main/java/a2z/m07_recursion/hard/P189_RatInAMaze.java) |
| 190 | M Coloring Problem | [P190_MColoring.java](src/main/java/a2z/m07_recursion/hard/P190_MColoring.java) |
| 191 | Sudoku Solver | [P191_SudokuSolver.java](src/main/java/a2z/m07_recursion/hard/P191_SudokuSolver.java) |
| 192 | Expression Add Operators | [P192_ExpressionAddOperators.java](src/main/java/a2z/m07_recursion/hard/P192_ExpressionAddOperators.java) |

## 8. Linked List

| # | Problem | File |
|---|---------|------|
| 195 | Traversal in Linked List | [P195_TraversalInLinkedList.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P195_TraversalInLinkedList.java) |
| 198 | Deletion of the head of LL | [P198_DeleteHead.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P198_DeleteHead.java) |
| 199 | Deletion of the tail of Linked List | [P199_DeleteTail.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P199_DeleteTail.java) |
| 200 | Deletion of the Kth element of Linked List | [P200_DeleteKthNode.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P200_DeleteKthNode.java) |
| 201 | Delete the element with value X | [P201_DeleteValueX.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P201_DeleteValueX.java) |
| 202 | Insertion at the head of Linked List | [P202_InsertAtHead.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P202_InsertAtHead.java) |
| 203 | Insertion at the tail of Linked List | [P203_InsertAtTail.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P203_InsertAtTail.java) |
| 204 | Insertion at the Kth position of Linked List | [P204_InsertAtKthPosition.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P204_InsertAtKthPosition.java) |
| 205 | Insertion before the value X in Linked List | [P205_InsertBeforeValueX.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P205_InsertBeforeValueX.java) |
| 206 | Find the length of the Linked List | [P206_LengthOfLinkedList.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P206_LengthOfLinkedList.java) |
| 207 | Search in Linked List | [P207_SearchInLinkedList.java](src/main/java/a2z/m08_linkedlist/singlyfundamentals/P207_SearchInLinkedList.java) |
| 211 | Convert Array to Doubly Linked List | [P211_ArrayToDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P211_ArrayToDLL.java) |
| 212 | Delete Tail of Doubly Linked List | [P212_DeleteTailDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P212_DeleteTailDLL.java) |
| 213 | Delete Kth Element of Doubly Linked List | [P213_DeleteKthDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P213_DeleteKthDLL.java) |
| 214 | Removing given node in Doubly Linked List | [P214_RemoveGivenNodeDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P214_RemoveGivenNodeDLL.java) |
| 215 | Insert node before head in Doubly Linked List | [P215_InsertBeforeHeadDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P215_InsertBeforeHeadDLL.java) |
| 216 | Insert node before tail in Doubly Linked List | [P216_InsertBeforeTailDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P216_InsertBeforeTailDLL.java) |
| 217 | Insert node before (kth node) in Doubly Linked List | [P217_InsertBeforeKthDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P217_InsertBeforeKthDLL.java) |
| 218 | Insert before given node in Doubly Linked List | [P218_InsertBeforeGivenNodeDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P218_InsertBeforeGivenNodeDLL.java) |
| 219 | Delete head of Doubly Linked List | [P219_DeleteHeadDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P219_DeleteHeadDLL.java) |
| 220 | Reverse a Doubly Linked List | [P220_ReverseDLL.java](src/main/java/a2z/m08_linkedlist/doublyfundamentals/P220_ReverseDLL.java) |
| 221 | Add two numbers in Linked List | [P221_AddTwoNumbers.java](src/main/java/a2z/m08_linkedlist/logicbuilding/P221_AddTwoNumbers.java) |
| 222 | Segregate odd and even nodes in Linked List | [P222_SegregateOddEven.java](src/main/java/a2z/m08_linkedlist/logicbuilding/P222_SegregateOddEven.java) |
| 223 | Sort a Linked List of 0's 1's and 2's | [P223_Sort012LinkedList.java](src/main/java/a2z/m08_linkedlist/logicbuilding/P223_Sort012LinkedList.java) |
| 224 | Remove Nth node from the back of the LL | [P224_RemoveNthFromEnd.java](src/main/java/a2z/m08_linkedlist/logicbuilding/P224_RemoveNthFromEnd.java) |
| 225 | Reverse a LL | [P225_ReverseLinkedList.java](src/main/java/a2z/m08_linkedlist/logicbuilding/P225_ReverseLinkedList.java) |
| 226 | Add one to a number represented by LL | [P226_AddOneToNumber.java](src/main/java/a2z/m08_linkedlist/medium/P226_AddOneToNumber.java) |
| 227 | Find Middle of Linked List | [P227_MiddleOfLinkedList.java](src/main/java/a2z/m08_linkedlist/medium/P227_MiddleOfLinkedList.java) |
| 228 | Delete the middle node in LL | [P228_DeleteMiddleNode.java](src/main/java/a2z/m08_linkedlist/medium/P228_DeleteMiddleNode.java) |
| 229 | Check if LL is palindrome or not | [P229_PalindromeLinkedList.java](src/main/java/a2z/m08_linkedlist/medium/P229_PalindromeLinkedList.java) |
| 230 | Find the intersection point of Y LL | [P230_IntersectionOfYLists.java](src/main/java/a2z/m08_linkedlist/medium/P230_IntersectionOfYLists.java) |
| 231 | Detect a loop in LL | [P231_DetectLoop.java](src/main/java/a2z/m08_linkedlist/medium/P231_DetectLoop.java) |
| 232 | Find the starting point in LL | [P232_StartOfLoop.java](src/main/java/a2z/m08_linkedlist/medium/P232_StartOfLoop.java) |
| 233 | Length of loop in LL | [P233_LengthOfLoop.java](src/main/java/a2z/m08_linkedlist/medium/P233_LengthOfLoop.java) |
| 234 | Reverse LL in group of given size K | [P234_ReverseKGroup.java](src/main/java/a2z/m08_linkedlist/hard/P234_ReverseKGroup.java) |
| 235 | Rotate a LL | [P235_RotateLinkedList.java](src/main/java/a2z/m08_linkedlist/hard/P235_RotateLinkedList.java) |
| 236 | Merge two Sorted Lists | [P236_MergeTwoSortedLists.java](src/main/java/a2z/m08_linkedlist/hard/P236_MergeTwoSortedLists.java) |
| 237 | Flattening of LL | [P237_FlattenLinkedList.java](src/main/java/a2z/m08_linkedlist/hard/P237_FlattenLinkedList.java) |
| 238 | Sort LL | [P238_SortLinkedList.java](src/main/java/a2z/m08_linkedlist/hard/P238_SortLinkedList.java) |
| 239 | Clone a LL with random and next pointer | [P239_CloneListRandomPointer.java](src/main/java/a2z/m08_linkedlist/hard/P239_CloneListRandomPointer.java) |
| 240 | Delete all occurrences of a key in DLL | [P240_DeleteAllOccurrencesDLL.java](src/main/java/a2z/m08_linkedlist/dllfaqs/P240_DeleteAllOccurrencesDLL.java) |
| 241 | Remove duplicates from sorted DLL | [P241_RemoveDuplicatesSortedDLL.java](src/main/java/a2z/m08_linkedlist/dllfaqs/P241_RemoveDuplicatesSortedDLL.java) |
| 242 | Find Pairs with Given Sum in Doubly Linked List | [P242_PairsWithSumDLL.java](src/main/java/a2z/m08_linkedlist/dllfaqs/P242_PairsWithSumDLL.java) |

## 9. Bit Manipulation

| # | Problem | File |
|---|---------|------|
| 245 | Check if the i-th bit is Set or Not | [P245_CheckIthBit.java](src/main/java/a2z/m09_bitmanipulation/P245_CheckIthBit.java) |
| 246 | Check if a Number is Odd or Not | [P246_CheckOdd.java](src/main/java/a2z/m09_bitmanipulation/P246_CheckOdd.java) |
| 247 | Check if a Number is Power of 2 or Not | [P247_PowerOfTwo.java](src/main/java/a2z/m09_bitmanipulation/P247_PowerOfTwo.java) |
| 248 | Count the Number of Set Bits | [P248_CountSetBits.java](src/main/java/a2z/m09_bitmanipulation/P248_CountSetBits.java) |
| 250 | Swap Two Numbers | [P250_SwapTwoNumbers.java](src/main/java/a2z/m09_bitmanipulation/P250_SwapTwoNumbers.java) |
| 251 | Minimum Bit Flips to Convert Number | [P251_MinBitFlips.java](src/main/java/a2z/m09_bitmanipulation/P251_MinBitFlips.java) |
| 252 | Single Number - I | [P252_SingleNumberI.java](src/main/java/a2z/m09_bitmanipulation/P252_SingleNumberI.java) |
| 253 | Single Number - II | [P253_SingleNumberII.java](src/main/java/a2z/m09_bitmanipulation/P253_SingleNumberII.java) |
| 254 | Single Number - III | [P254_SingleNumberIII.java](src/main/java/a2z/m09_bitmanipulation/P254_SingleNumberIII.java) |
| 255 | Divide two numbers without multiplication and division | [P255_DivideWithoutOperators.java](src/main/java/a2z/m09_bitmanipulation/P255_DivideWithoutOperators.java) |
| 256 | Power Set Bit Manipulation | [P256_PowerSetBitmask.java](src/main/java/a2z/m09_bitmanipulation/P256_PowerSetBitmask.java) |
| 257 | XOR of numbers in a given range | [P257_XorInRange.java](src/main/java/a2z/m09_bitmanipulation/P257_XorInRange.java) |

## 10. Greedy

| # | Problem | File |
|---|---------|------|
| 259 | Assign Cookies | [P259_AssignCookies.java](src/main/java/a2z/m10_greedy/P259_AssignCookies.java) |
| 260 | Lemonade Change | [P260_LemonadeChange.java](src/main/java/a2z/m10_greedy/P260_LemonadeChange.java) |
| 261 | Fractional Knapsack | [P261_FractionalKnapsack.java](src/main/java/a2z/m10_greedy/P261_FractionalKnapsack.java) |
| 262 | Jump Game - I | [P262_JumpGameI.java](src/main/java/a2z/m10_greedy/P262_JumpGameI.java) |
| 263 | Shortest Job First | [P263_ShortestJobFirst.java](src/main/java/a2z/m10_greedy/P263_ShortestJobFirst.java) |
| 264 | Job sequencing Problem | [P264_JobSequencing.java](src/main/java/a2z/m10_greedy/P264_JobSequencing.java) |
| 265 | N meetings in one room | [P265_NMeetingsOneRoom.java](src/main/java/a2z/m10_greedy/P265_NMeetingsOneRoom.java) |
| 266 | Non-overlapping Intervals | [P266_NonOverlappingIntervals.java](src/main/java/a2z/m10_greedy/P266_NonOverlappingIntervals.java) |
| 267 | Insert Interval | [P267_InsertInterval.java](src/main/java/a2z/m10_greedy/P267_InsertInterval.java) |
| 268 | Merge Intervals | [P268_MergeIntervals.java](src/main/java/a2z/m10_greedy/P268_MergeIntervals.java) |
| 269 | Minimum number of platforms required for a railway | [P269_MinimumPlatforms.java](src/main/java/a2z/m10_greedy/P269_MinimumPlatforms.java) |
| 270 | Valid Paranthesis Checker (with '*') | [P270_ValidParenthesisWithStar.java](src/main/java/a2z/m10_greedy/P270_ValidParenthesisWithStar.java) |
| 271 | Candy | [P271_Candy.java](src/main/java/a2z/m10_greedy/P271_Candy.java) |
| 272 | Jump Game II | [P272_JumpGameII.java](src/main/java/a2z/m10_greedy/P272_JumpGameII.java) |

## 11. Sliding Window & Two Pointers

| # | Problem | File |
|---|---------|------|
| 275 | Maximum Points You Can Obtain from Cards | [P275_MaxPointsFromCards.java](src/main/java/a2z/m11_slidingwindow/P275_MaxPointsFromCards.java) |
| 276 | Longest Substring Without Repeating Characters | [P276_LongestSubstringNoRepeat.java](src/main/java/a2z/m11_slidingwindow/P276_LongestSubstringNoRepeat.java) |
| 277 | Max Consecutive Ones III | [P277_MaxConsecutiveOnesIII.java](src/main/java/a2z/m11_slidingwindow/P277_MaxConsecutiveOnesIII.java) |
| 278 | Fruit Into Baskets | [P278_FruitIntoBaskets.java](src/main/java/a2z/m11_slidingwindow/P278_FruitIntoBaskets.java) |
| 279 | Longest Substring With At Most K Distinct Characters | [P279_LongestSubstringKDistinct.java](src/main/java/a2z/m11_slidingwindow/P279_LongestSubstringKDistinct.java) |
| 280 | Longest Repeating Character Replacement | [P280_LongestRepeatingCharReplacement.java](src/main/java/a2z/m11_slidingwindow/P280_LongestRepeatingCharReplacement.java) |
| 281 | Minimum Window Substring | [P281_MinimumWindowSubstring.java](src/main/java/a2z/m11_slidingwindow/P281_MinimumWindowSubstring.java) |
| 282 | Minimum Window Subsequence | [P282_MinimumWindowSubsequence.java](src/main/java/a2z/m11_slidingwindow/P282_MinimumWindowSubsequence.java) |
| 283 | Number of Substrings Containing All Three Characters | [P283_SubstringsWithAllThreeChars.java](src/main/java/a2z/m11_slidingwindow/P283_SubstringsWithAllThreeChars.java) |
| 284 | Binary Subarrays With Sum | [P284_BinarySubarraysWithSum.java](src/main/java/a2z/m11_slidingwindow/P284_BinarySubarraysWithSum.java) |
| 285 | Count number of Nice subarrays | [P285_CountNiceSubarrays.java](src/main/java/a2z/m11_slidingwindow/P285_CountNiceSubarrays.java) |
| 286 | Subarrays with K Different Integers | [P286_SubarraysKDistinct.java](src/main/java/a2z/m11_slidingwindow/P286_SubarraysKDistinct.java) |

## 12. Stack & Queue

| # | Problem | File |
|---|---------|------|
| 289 | Implement Stack using Arrays | [P289_StackUsingArray.java](src/main/java/a2z/m12_stackqueue/implementation/P289_StackUsingArray.java) |
| 290 | Implement Queue using Arrays | [P290_QueueUsingArray.java](src/main/java/a2z/m12_stackqueue/implementation/P290_QueueUsingArray.java) |
| 291 | Implement Stack using Queue | [P291_StackUsingQueue.java](src/main/java/a2z/m12_stackqueue/implementation/P291_StackUsingQueue.java) |
| 292 | Implement Queue using Stack | [P292_QueueUsingStack.java](src/main/java/a2z/m12_stackqueue/implementation/P292_QueueUsingStack.java) |
| 293 | Implement stack using Linkedlist | [P293_StackUsingLinkedList.java](src/main/java/a2z/m12_stackqueue/implementation/P293_StackUsingLinkedList.java) |
| 294 | Implement queue using Linkedlist | [P294_QueueUsingLinkedList.java](src/main/java/a2z/m12_stackqueue/implementation/P294_QueueUsingLinkedList.java) |
| 295 | Balanced Paranthesis | [P295_BalancedParentheses.java](src/main/java/a2z/m12_stackqueue/implementation/P295_BalancedParentheses.java) |
| 296 | Infix to Postfix Conversion | [P296_InfixToPostfix.java](src/main/java/a2z/m12_stackqueue/conversions/P296_InfixToPostfix.java) |
| 297 | Infix to Prefix Conversion | [P297_InfixToPrefix.java](src/main/java/a2z/m12_stackqueue/conversions/P297_InfixToPrefix.java) |
| 298 | Prefix to Infix Conversion | [P298_PrefixToInfix.java](src/main/java/a2z/m12_stackqueue/conversions/P298_PrefixToInfix.java) |
| 299 | Prefix to Postfix Conversion | [P299_PrefixToPostfix.java](src/main/java/a2z/m12_stackqueue/conversions/P299_PrefixToPostfix.java) |
| 300 | Postfix to Infix Conversion | [P300_PostfixToInfix.java](src/main/java/a2z/m12_stackqueue/conversions/P300_PostfixToInfix.java) |
| 301 | Postfix to Prefix Conversion | [P301_PostfixToPrefix.java](src/main/java/a2z/m12_stackqueue/conversions/P301_PostfixToPrefix.java) |
| 302 | Next Greater Element | [P302_NextGreaterElement.java](src/main/java/a2z/m12_stackqueue/monotonic/P302_NextGreaterElement.java) |
| 303 | Next Greater Element - 2 (circular) | [P303_NextGreaterElementII.java](src/main/java/a2z/m12_stackqueue/monotonic/P303_NextGreaterElementII.java) |
| 304 | Asteroid Collision | [P304_AsteroidCollision.java](src/main/java/a2z/m12_stackqueue/monotonic/P304_AsteroidCollision.java) |
| 305 | Sum of Subarray Minimums | [P305_SumOfSubarrayMinimums.java](src/main/java/a2z/m12_stackqueue/monotonic/P305_SumOfSubarrayMinimums.java) |
| 306 | Sum of Subarray Ranges | [P306_SumOfSubarrayRanges.java](src/main/java/a2z/m12_stackqueue/monotonic/P306_SumOfSubarrayRanges.java) |
| 307 | Remove K Digits | [P307_RemoveKDigits.java](src/main/java/a2z/m12_stackqueue/monotonic/P307_RemoveKDigits.java) |
| 308 | Next Smaller Element | [P308_NextSmallerElement.java](src/main/java/a2z/m12_stackqueue/monotonic/P308_NextSmallerElement.java) |
| 309 | Implement Min Stack | [P309_MinStack.java](src/main/java/a2z/m12_stackqueue/faqs/P309_MinStack.java) |
| 310 | Sliding Window Maximum | [P310_SlidingWindowMaximum.java](src/main/java/a2z/m12_stackqueue/faqs/P310_SlidingWindowMaximum.java) |
| 311 | Trapping Rainwater | [P311_TrappingRainwater.java](src/main/java/a2z/m12_stackqueue/faqs/P311_TrappingRainwater.java) |
| 312 | Largest rectangle in a histogram | [P312_LargestRectangleHistogram.java](src/main/java/a2z/m12_stackqueue/faqs/P312_LargestRectangleHistogram.java) |
| 313 | Maximum Rectangles (Maximal Rectangle in a binary matrix) | [P313_MaximalRectangle.java](src/main/java/a2z/m12_stackqueue/faqs/P313_MaximalRectangle.java) |
| 314 | Stock span problem | [P314_StockSpan.java](src/main/java/a2z/m12_stackqueue/faqs/P314_StockSpan.java) |
| 315 | Celebrity Problem | [P315_CelebrityProblem.java](src/main/java/a2z/m12_stackqueue/faqs/P315_CelebrityProblem.java) |
| 316 | LRU Cache | [P316_LRUCache.java](src/main/java/a2z/m12_stackqueue/faqs/P316_LRUCache.java) |
| 317 | LFU Cache | [P317_LFUCache.java](src/main/java/a2z/m12_stackqueue/faqs/P317_LFUCache.java) |
| 318 | Number of Greater Elements to the Right | [P318_CountGreaterToRight.java](src/main/java/a2z/m12_stackqueue/faqs/P318_CountGreaterToRight.java) |

## 13. Binary Trees

| # | Problem | File |
|---|---------|------|
| 321 | Inorder Traversal | [P321_InorderTraversal.java](src/main/java/a2z/m13_binarytrees/traversals/P321_InorderTraversal.java) |
| 322 | Preorder Traversal | [P322_PreorderTraversal.java](src/main/java/a2z/m13_binarytrees/traversals/P322_PreorderTraversal.java) |
| 323 | Postorder Traversal | [P323_PostorderTraversal.java](src/main/java/a2z/m13_binarytrees/traversals/P323_PostorderTraversal.java) |
| 324 | Level Order Traversal | [P324_LevelOrderTraversal.java](src/main/java/a2z/m13_binarytrees/traversals/P324_LevelOrderTraversal.java) |
| 325 | Pre, Post, Inorder in one traversal | [P325_AllTraversalsOnePass.java](src/main/java/a2z/m13_binarytrees/traversals/P325_AllTraversalsOnePass.java) |
| 326 | Maximum Depth in BT | [P326_MaxDepth.java](src/main/java/a2z/m13_binarytrees/medium/P326_MaxDepth.java) |
| 327 | Check if two trees are identical or not | [P327_IdenticalTrees.java](src/main/java/a2z/m13_binarytrees/medium/P327_IdenticalTrees.java) |
| 328 | Check for balanced binary tree | [P328_BalancedBinaryTree.java](src/main/java/a2z/m13_binarytrees/medium/P328_BalancedBinaryTree.java) |
| 329 | Diameter of Binary Tree | [P329_DiameterOfBinaryTree.java](src/main/java/a2z/m13_binarytrees/medium/P329_DiameterOfBinaryTree.java) |
| 330 | Maximum path sum | [P330_MaxPathSum.java](src/main/java/a2z/m13_binarytrees/medium/P330_MaxPathSum.java) |
| 331 | Check for symmetrical BTs | [P331_SymmetricTree.java](src/main/java/a2z/m13_binarytrees/medium/P331_SymmetricTree.java) |
| 332 | Children Sum Property in Binary Tree | [P332_ChildrenSumProperty.java](src/main/java/a2z/m13_binarytrees/medium/P332_ChildrenSumProperty.java) |
| 333 | Zig Zag or Spiral Traversal | [P333_ZigZagTraversal.java](src/main/java/a2z/m13_binarytrees/faqs/P333_ZigZagTraversal.java) |
| 334 | Boundary Traversal | [P334_BoundaryTraversal.java](src/main/java/a2z/m13_binarytrees/faqs/P334_BoundaryTraversal.java) |
| 335 | Vertical Order Traversal | [P335_VerticalOrderTraversal.java](src/main/java/a2z/m13_binarytrees/faqs/P335_VerticalOrderTraversal.java) |
| 336 | Top View of BT | [P336_TopView.java](src/main/java/a2z/m13_binarytrees/faqs/P336_TopView.java) |
| 337 | Bottom view of BT | [P337_BottomView.java](src/main/java/a2z/m13_binarytrees/faqs/P337_BottomView.java) |
| 338 | Right/Left View of BT | [P338_RightLeftView.java](src/main/java/a2z/m13_binarytrees/faqs/P338_RightLeftView.java) |
| 339 | Print root to leaf path in BT | [P339_RootToLeafPaths.java](src/main/java/a2z/m13_binarytrees/faqs/P339_RootToLeafPaths.java) |
| 340 | LCA in BT | [P340_LCABinaryTree.java](src/main/java/a2z/m13_binarytrees/faqs/P340_LCABinaryTree.java) |
| 341 | Maximum Width of BT | [P341_MaxWidthOfBT.java](src/main/java/a2z/m13_binarytrees/faqs/P341_MaxWidthOfBT.java) |
| 342 | Print all nodes at a distance of K in BT | [P342_NodesAtDistanceK.java](src/main/java/a2z/m13_binarytrees/faqs/P342_NodesAtDistanceK.java) |
| 343 | Minimum time taken to burn the BT from a given Node | [P343_MinTimeToBurnTree.java](src/main/java/a2z/m13_binarytrees/faqs/P343_MinTimeToBurnTree.java) |
| 344 | Count total nodes in a complete BT | [P344_CountNodesCompleteBT.java](src/main/java/a2z/m13_binarytrees/faqs/P344_CountNodesCompleteBT.java) |
| 345 | Flatten Binary Tree to Linked List | [P345_FlattenToLinkedList.java](src/main/java/a2z/m13_binarytrees/faqs/P345_FlattenToLinkedList.java) |
| 346 | Requirements needed to construct a unique BT | [P346_UniqueBTRequirements.java](src/main/java/a2z/m13_binarytrees/construction/P346_UniqueBTRequirements.java) |
| 347 | Construct a BT from Preorder and Inorder | [P347_BuildFromPreIn.java](src/main/java/a2z/m13_binarytrees/construction/P347_BuildFromPreIn.java) |
| 348 | Construct a BT from Postorder and Inorder | [P348_BuildFromPostIn.java](src/main/java/a2z/m13_binarytrees/construction/P348_BuildFromPostIn.java) |
| 349 | Serialize and De-serialize BT | [P349_SerializeDeserialize.java](src/main/java/a2z/m13_binarytrees/construction/P349_SerializeDeserialize.java) |
| 350 | Morris Inorder Traversal | [P350_MorrisInorder.java](src/main/java/a2z/m13_binarytrees/morris/P350_MorrisInorder.java) |
| 351 | Morris Preorder Traversal | [P351_MorrisPreorder.java](src/main/java/a2z/m13_binarytrees/morris/P351_MorrisPreorder.java) |

## 14. Binary Search Trees

| # | Problem | File |
|---|---------|------|
| 354 | Search in BST | [P354_SearchInBST.java](src/main/java/a2z/m14_bst/P354_SearchInBST.java) |
| 355 | Floor and Ceil in a BST | [P355_FloorCeilBST.java](src/main/java/a2z/m14_bst/P355_FloorCeilBST.java) |
| 357 | Insert a given node in BST | [P357_InsertIntoBST.java](src/main/java/a2z/m14_bst/P357_InsertIntoBST.java) |
| 358 | Delete a node in BST | [P358_DeleteNodeBST.java](src/main/java/a2z/m14_bst/P358_DeleteNodeBST.java) |
| 359 | Kth Smallest and Largest element in BST | [P359_KthSmallestLargestBST.java](src/main/java/a2z/m14_bst/P359_KthSmallestLargestBST.java) |
| 360 | Check if a tree is a BST or not | [P360_ValidateBST.java](src/main/java/a2z/m14_bst/P360_ValidateBST.java) |
| 361 | LCA in BST | [P361_LCAinBST.java](src/main/java/a2z/m14_bst/P361_LCAinBST.java) |
| 362 | Construct a BST from a preorder traversal | [P362_BSTFromPreorder.java](src/main/java/a2z/m14_bst/P362_BSTFromPreorder.java) |
| 363 | Inorder successor and predecessor in BST | [P363_InorderPredSucc.java](src/main/java/a2z/m14_bst/P363_InorderPredSucc.java) |
| 364 | BST iterator | [P364_BSTIterator.java](src/main/java/a2z/m14_bst/P364_BSTIterator.java) |
| 365 | Two sum in BST | [P365_TwoSumBST.java](src/main/java/a2z/m14_bst/P365_TwoSumBST.java) |
| 366 | Correct BST with two nodes swapped | [P366_RecoverBST.java](src/main/java/a2z/m14_bst/P366_RecoverBST.java) |
| 367 | Largest BST in Binary Tree | [P367_LargestBSTSubtree.java](src/main/java/a2z/m14_bst/P367_LargestBSTSubtree.java) |

## 15. Heaps

| # | Problem | File |
|---|---------|------|
| 370 | Heapify Algorithm | [P370_HeapifyAlgorithm.java](src/main/java/a2z/m15_heaps/theory/P370_HeapifyAlgorithm.java) |
| 371 | Build heap from a given Array | [P371_BuildHeap.java](src/main/java/a2z/m15_heaps/theory/P371_BuildHeap.java) |
| 372 | Implement Min Heap | [P372_MinHeap.java](src/main/java/a2z/m15_heaps/theory/P372_MinHeap.java) |
| 373 | Implement Max Heap | [P373_MaxHeap.java](src/main/java/a2z/m15_heaps/theory/P373_MaxHeap.java) |
| 374 | Check if an array represents a min heap | [P374_CheckMinHeap.java](src/main/java/a2z/m15_heaps/theory/P374_CheckMinHeap.java) |
| 375 | Convert Min Heap to Max Heap | [P375_MinToMaxHeap.java](src/main/java/a2z/m15_heaps/theory/P375_MinToMaxHeap.java) |
| 376 | Heap Sort | [P376_HeapSort.java](src/main/java/a2z/m15_heaps/theory/P376_HeapSort.java) |
| 377 | K-th Largest element in an array | [P377_KthLargestElement.java](src/main/java/a2z/m15_heaps/theory/P377_KthLargestElement.java) |
| 378 | Kth largest element in a stream of running integers | [P378_KthLargestInStream.java](src/main/java/a2z/m15_heaps/faqs/P378_KthLargestInStream.java) |
| 380 | Merge K sorted Lists | [P380_MergeKSortedLists.java](src/main/java/a2z/m15_heaps/faqs/P380_MergeKSortedLists.java) |
| 381 | Replace Elements by Their Rank | [P381_ReplaceByRank.java](src/main/java/a2z/m15_heaps/faqs/P381_ReplaceByRank.java) |
| 382 | Task Scheduler | [P382_TaskScheduler.java](src/main/java/a2z/m15_heaps/faqs/P382_TaskScheduler.java) |
| 383 | Hand of Straights | [P383_HandOfStraights.java](src/main/java/a2z/m15_heaps/faqs/P383_HandOfStraights.java) |
| 384 | Design Twitter | [P384_DesignTwitter.java](src/main/java/a2z/m15_heaps/faqs/P384_DesignTwitter.java) |
| 385 | Minimum Cost to Connect Sticks | [P385_MinCostConnectSticks.java](src/main/java/a2z/m15_heaps/faqs/P385_MinCostConnectSticks.java) |
| 386 | Maximum Sum Combination | [P386_MaxSumCombination.java](src/main/java/a2z/m15_heaps/faqs/P386_MaxSumCombination.java) |
| 387 | Find Median from Data Stream | [P387_MedianFromDataStream.java](src/main/java/a2z/m15_heaps/faqs/P387_MedianFromDataStream.java) |
| 388 | Top K Frequent Elements | [P388_TopKFrequent.java](src/main/java/a2z/m15_heaps/faqs/P388_TopKFrequent.java) |

## 16. Graphs

| # | Problem | File |
|---|---------|------|
| 391 | Traversal Techniques (DFS & BFS) | [P391_GraphTraversals.java](src/main/java/a2z/m16_graphs/traversal/P391_GraphTraversals.java) |
| 392 | Connected Components | [P392_ConnectedComponents.java](src/main/java/a2z/m16_graphs/traversal/P392_ConnectedComponents.java) |
| 393 | Number of provinces | [P393_NumberOfProvinces.java](src/main/java/a2z/m16_graphs/traversal/P393_NumberOfProvinces.java) |
| 394 | Number of islands (8-directional) | [P394_NumberOfIslands.java](src/main/java/a2z/m16_graphs/traversal/P394_NumberOfIslands.java) |
| 395 | Flood fill algorithm | [P395_FloodFill.java](src/main/java/a2z/m16_graphs/traversal/P395_FloodFill.java) |
| 396 | Number of enclaves | [P396_NumberOfEnclaves.java](src/main/java/a2z/m16_graphs/traversal/P396_NumberOfEnclaves.java) |
| 397 | Rotten Oranges | [P397_RottenOranges.java](src/main/java/a2z/m16_graphs/traversal/P397_RottenOranges.java) |
| 398 | Distance of nearest cell having one | [P398_NearestCellHavingOne.java](src/main/java/a2z/m16_graphs/traversal/P398_NearestCellHavingOne.java) |
| 399 | Surrounded Regions | [P399_SurroundedRegions.java](src/main/java/a2z/m16_graphs/traversal/P399_SurroundedRegions.java) |
| 400 | Number of distinct islands | [P400_NumberOfDistinctIslands.java](src/main/java/a2z/m16_graphs/traversal/P400_NumberOfDistinctIslands.java) |
| 401 | Detect a cycle in an undirected graph | [P401_CycleUndirected.java](src/main/java/a2z/m16_graphs/cycles/P401_CycleUndirected.java) |
| 402 | Bipartite graph | [P402_BipartiteGraph.java](src/main/java/a2z/m16_graphs/cycles/P402_BipartiteGraph.java) |
| 403 | Topological sort or Kahn's algorithm | [P403_TopologicalSort.java](src/main/java/a2z/m16_graphs/cycles/P403_TopologicalSort.java) |
| 404 | Detect a cycle in a directed graph | [P404_CycleDirected.java](src/main/java/a2z/m16_graphs/cycles/P404_CycleDirected.java) |
| 405 | Find eventual safe states | [P405_EventualSafeStates.java](src/main/java/a2z/m16_graphs/hard/P405_EventualSafeStates.java) |
| 406 | Course Schedule I | [P406_CourseScheduleI.java](src/main/java/a2z/m16_graphs/hard/P406_CourseScheduleI.java) |
| 407 | Course Schedule II | [P407_CourseScheduleII.java](src/main/java/a2z/m16_graphs/hard/P407_CourseScheduleII.java) |
| 408 | Alien Dictionary | [P408_AlienDictionary.java](src/main/java/a2z/m16_graphs/hard/P408_AlienDictionary.java) |
| 409 | Shortest path in DAG | [P409_ShortestPathDAG.java](src/main/java/a2z/m16_graphs/hard/P409_ShortestPathDAG.java) |
| 410 | Shortest path in undirected graph with unit weights | [P410_ShortestPathUnitWeights.java](src/main/java/a2z/m16_graphs/hard/P410_ShortestPathUnitWeights.java) |
| 411 | Word ladder I | [P411_WordLadderI.java](src/main/java/a2z/m16_graphs/hard/P411_WordLadderI.java) |
| 412 | Word ladder II | [P412_WordLadderII.java](src/main/java/a2z/m16_graphs/hard/P412_WordLadderII.java) |
| 413 | Dijkstra's algorithm | [P413_Dijkstra.java](src/main/java/a2z/m16_graphs/shortestpath/P413_Dijkstra.java) |
| 414 | Print Shortest Path | [P414_PrintShortestPath.java](src/main/java/a2z/m16_graphs/shortestpath/P414_PrintShortestPath.java) |
| 415 | Shortest Distance in a Binary Maze | [P415_ShortestDistanceBinaryMaze.java](src/main/java/a2z/m16_graphs/shortestpath/P415_ShortestDistanceBinaryMaze.java) |
| 416 | Path with minimum effort | [P416_PathWithMinimumEffort.java](src/main/java/a2z/m16_graphs/shortestpath/P416_PathWithMinimumEffort.java) |
| 417 | Cheapest flight within K stops | [P417_CheapestFlightsKStops.java](src/main/java/a2z/m16_graphs/shortestpath/P417_CheapestFlightsKStops.java) |
| 418 | Minimum multiplications to reach end | [P418_MinimumMultiplications.java](src/main/java/a2z/m16_graphs/shortestpath/P418_MinimumMultiplications.java) |
| 419 | Number of ways to arrive at destination | [P419_NumberOfWaysToArrive.java](src/main/java/a2z/m16_graphs/shortestpath/P419_NumberOfWaysToArrive.java) |
| 420 | Bellman ford algorithm | [P420_BellmanFord.java](src/main/java/a2z/m16_graphs/shortestpath/P420_BellmanFord.java) |
| 421 | Floyd warshall algorithm | [P421_FloydWarshall.java](src/main/java/a2z/m16_graphs/shortestpath/P421_FloydWarshall.java) |
| 422 | Find the city with the smallest number of neighbors at a threshold distance | [P422_CitySmallestNeighbors.java](src/main/java/a2z/m16_graphs/shortestpath/P422_CitySmallestNeighbors.java) |
| 423 | Network Delay Time | [P423_NetworkDelayTime.java](src/main/java/a2z/m16_graphs/shortestpath/P423_NetworkDelayTime.java) |
| 424 | Swim in Rising Water | [P424_SwimInRisingWater.java](src/main/java/a2z/m16_graphs/shortestpath/P424_SwimInRisingWater.java) |
| 426 | Disjoint Set (Union-Find) | [P426_DisjointSet.java](src/main/java/a2z/m16_graphs/mst/P426_DisjointSet.java) |
| 427 | Find the MST weight (+ #425 MST theory) | [P427_MSTWeight.java](src/main/java/a2z/m16_graphs/mst/P427_MSTWeight.java) |
| 428 | Number of operations to make network connected | [P428_MakeNetworkConnected.java](src/main/java/a2z/m16_graphs/hard2/P428_MakeNetworkConnected.java) |
| 429 | Accounts merge | [P429_AccountsMerge.java](src/main/java/a2z/m16_graphs/hard2/P429_AccountsMerge.java) |
| 430 | Number of islands II (online) | [P430_NumberOfIslandsII.java](src/main/java/a2z/m16_graphs/hard2/P430_NumberOfIslandsII.java) |
| 431 | Making a large island | [P431_MakingLargeIsland.java](src/main/java/a2z/m16_graphs/hard2/P431_MakingLargeIsland.java) |
| 432 | Most stones removed with same row or column | [P432_MostStonesRemoved.java](src/main/java/a2z/m16_graphs/hard2/P432_MostStonesRemoved.java) |
| 433 | Kosaraju's algorithm (Strongly Connected Components) | [P433_Kosaraju.java](src/main/java/a2z/m16_graphs/additional/P433_Kosaraju.java) |
| 434 | Bridges in graph (Tarjan) | [P434_BridgesInGraph.java](src/main/java/a2z/m16_graphs/additional/P434_BridgesInGraph.java) |
| 435 | Articulation point in graph | [P435_ArticulationPoints.java](src/main/java/a2z/m16_graphs/additional/P435_ArticulationPoints.java) |

## 17. Dynamic Programming

| # | Problem | File |
|---|---------|------|
| 438 | Climbing stairs   (+ #437 Introduction to DP) | [P438_ClimbingStairs.java](src/main/java/a2z/m17_dp/oned/P438_ClimbingStairs.java) |
| 439 | Frog Jump | [P439_FrogJump.java](src/main/java/a2z/m17_dp/oned/P439_FrogJump.java) |
| 440 | Frog jump with K distances | [P440_FrogJumpK.java](src/main/java/a2z/m17_dp/oned/P440_FrogJumpK.java) |
| 441 | Maximum sum of non adjacent elements | [P441_MaxSumNonAdjacent.java](src/main/java/a2z/m17_dp/oned/P441_MaxSumNonAdjacent.java) |
| 442 | House robber (circular) | [P442_HouseRobberII.java](src/main/java/a2z/m17_dp/oned/P442_HouseRobberII.java) |
| 443 | Ninja's training | [P443_NinjasTraining.java](src/main/java/a2z/m17_dp/twod/P443_NinjasTraining.java) |
| 444 | Grid unique paths | [P444_GridUniquePaths.java](src/main/java/a2z/m17_dp/grids/P444_GridUniquePaths.java) |
| 445 | Unique paths II (with obstacles) | [P445_UniquePathsII.java](src/main/java/a2z/m17_dp/grids/P445_UniquePathsII.java) |
| 446 | Minimum Falling Path Sum | [P446_MinimumFallingPathSum.java](src/main/java/a2z/m17_dp/grids/P446_MinimumFallingPathSum.java) |
| 447 | Triangle | [P447_Triangle.java](src/main/java/a2z/m17_dp/grids/P447_Triangle.java) |
| 448 | Cherry pickup II (3D DP) | [P448_CherryPickupII.java](src/main/java/a2z/m17_dp/grids/P448_CherryPickupII.java) |
| 449 | Count Square Submatrices with All Ones (DP-56) | [P449_CountSquareSubmatrices.java](src/main/java/a2z/m17_dp/grids/P449_CountSquareSubmatrices.java) |
| 450 | Best time to buy and sell stock | [P450_BuySellStockI.java](src/main/java/a2z/m17_dp/stocks/P450_BuySellStockI.java) |
| 451 | Best time to buy and sell stock II (unlimited transactions) | [P451_BuySellStockII.java](src/main/java/a2z/m17_dp/stocks/P451_BuySellStockII.java) |
| 452 | Best time to buy and sell stock III (at most 2 transactions) | [P452_BuySellStockIII.java](src/main/java/a2z/m17_dp/stocks/P452_BuySellStockIII.java) |
| 453 | Best time to buy and sell stock IV (at most k transactions) | [P453_BuySellStockIV.java](src/main/java/a2z/m17_dp/stocks/P453_BuySellStockIV.java) |
| 454 | Best time to buy and sell stock with transaction fee | [P454_BuySellStockFee.java](src/main/java/a2z/m17_dp/stocks/P454_BuySellStockFee.java) |
| 455 | Best Time to Buy and Sell Stock with Cooldown | [P455_BuySellStockCooldown.java](src/main/java/a2z/m17_dp/stocks/P455_BuySellStockCooldown.java) |
| 456 | Subset sum equals to target | [P456_SubsetSumTarget.java](src/main/java/a2z/m17_dp/subsequences/P456_SubsetSumTarget.java) |
| 457 | Partition equal subset sum | [P457_PartitionEqualSubsetSum.java](src/main/java/a2z/m17_dp/subsequences/P457_PartitionEqualSubsetSum.java) |
| 458 | Partition a set into two subsets with minimum absolute sum difference | [P458_MinSubsetSumDifference.java](src/main/java/a2z/m17_dp/subsequences/P458_MinSubsetSumDifference.java) |
| 459 | Count subsets with sum K | [P459_CountSubsetsSumK.java](src/main/java/a2z/m17_dp/subsequences/P459_CountSubsetsSumK.java) |
| 460 | Count partitions with given difference | [P460_CountPartitionsWithDifference.java](src/main/java/a2z/m17_dp/subsequences/P460_CountPartitionsWithDifference.java) |
| 461 | 0 and 1 Knapsack | [P461_Knapsack01.java](src/main/java/a2z/m17_dp/subsequences/P461_Knapsack01.java) |
| 462 | Minimum coins (Coin Change) | [P462_MinimumCoins.java](src/main/java/a2z/m17_dp/subsequences/P462_MinimumCoins.java) |
| 463 | Target sum | [P463_TargetSum.java](src/main/java/a2z/m17_dp/subsequences/P463_TargetSum.java) |
| 464 | Coin change II (number of combinations) | [P464_CoinChangeII.java](src/main/java/a2z/m17_dp/subsequences/P464_CoinChangeII.java) |
| 465 | Unbounded knapsack | [P465_UnboundedKnapsack.java](src/main/java/a2z/m17_dp/subsequences/P465_UnboundedKnapsack.java) |
| 466 | Rod cutting problem | [P466_RodCutting.java](src/main/java/a2z/m17_dp/subsequences/P466_RodCutting.java) |
| 467 | Longest Increasing Subsequence | [P467_LongestIncreasingSubsequence.java](src/main/java/a2z/m17_dp/lis/P467_LongestIncreasingSubsequence.java) |
| 468 | Print Longest Increasing Subsequence | [P468_PrintLIS.java](src/main/java/a2z/m17_dp/lis/P468_PrintLIS.java) |
| 469 | Largest Divisible Subset | [P469_LargestDivisibleSubset.java](src/main/java/a2z/m17_dp/lis/P469_LargestDivisibleSubset.java) |
| 470 | Longest String Chain | [P470_LongestStringChain.java](src/main/java/a2z/m17_dp/lis/P470_LongestStringChain.java) |
| 471 | Longest Bitonic Subsequence | [P471_LongestBitonicSubsequence.java](src/main/java/a2z/m17_dp/lis/P471_LongestBitonicSubsequence.java) |
| 472 | Number of Longest Increasing Subsequences | [P472_NumberOfLIS.java](src/main/java/a2z/m17_dp/lis/P472_NumberOfLIS.java) |
| 473 | Longest common subsequence | [P473_LongestCommonSubsequence.java](src/main/java/a2z/m17_dp/strings/P473_LongestCommonSubsequence.java) |
| 474 | Longest common substring | [P474_LongestCommonSubstring.java](src/main/java/a2z/m17_dp/strings/P474_LongestCommonSubstring.java) |
| 475 | Longest palindromic subsequence | [P475_LongestPalindromicSubsequence.java](src/main/java/a2z/m17_dp/strings/P475_LongestPalindromicSubsequence.java) |
| 476 | Minimum insertions to make string palindrome | [P476_MinInsertionsPalindrome.java](src/main/java/a2z/m17_dp/strings/P476_MinInsertionsPalindrome.java) |
| 477 | Minimum insertions or deletions to convert string A to B | [P477_MinInsertDeleteAToB.java](src/main/java/a2z/m17_dp/strings/P477_MinInsertDeleteAToB.java) |
| 478 | Shortest common supersequence | [P478_ShortestCommonSupersequence.java](src/main/java/a2z/m17_dp/strings/P478_ShortestCommonSupersequence.java) |
| 479 | Distinct subsequences | [P479_DistinctSubsequences.java](src/main/java/a2z/m17_dp/strings/P479_DistinctSubsequences.java) |
| 480 | Edit distance | [P480_EditDistance.java](src/main/java/a2z/m17_dp/strings/P480_EditDistance.java) |
| 481 | Wildcard matching | [P481_WildcardMatching.java](src/main/java/a2z/m17_dp/strings/P481_WildcardMatching.java) |
| 482 | Word Break | [P482_WordBreak.java](src/main/java/a2z/m17_dp/strings/P482_WordBreak.java) |
| 483 | Count Palindromic Subsequences | [P483_CountPalindromicSubsequences.java](src/main/java/a2z/m17_dp/strings/P483_CountPalindromicSubsequences.java) |
| 484 | Matrix chain multiplication | [P484_MatrixChainMultiplication.java](src/main/java/a2z/m17_dp/mcm/P484_MatrixChainMultiplication.java) |
| 485 | Burst balloons | [P485_BurstBalloons.java](src/main/java/a2z/m17_dp/mcm/P485_BurstBalloons.java) |
| 486 | Palindrome partitioning II | [P486_PalindromePartitioningII.java](src/main/java/a2z/m17_dp/mcm/P486_PalindromePartitioningII.java) |
| 487 | Partition Array for Maximum Sum | [P487_PartitionArrayMaxSum.java](src/main/java/a2z/m17_dp/mcm/P487_PartitionArrayMaxSum.java) |
| 488 | Minimum cost to cut the stick | [P488_MinCostCutStick.java](src/main/java/a2z/m17_dp/mcm/P488_MinCostCutStick.java) |
| 489 | Different Ways to Evaluate a Boolean Expression | [P489_BooleanEvaluation.java](src/main/java/a2z/m17_dp/mcm/P489_BooleanEvaluation.java) |

## 18. Tries

| # | Problem | File |
|---|---------|------|
| 492 | Trie Implementation and Operations | [P492_TrieImplementation.java](src/main/java/a2z/m18_tries/P492_TrieImplementation.java) |
| 493 | Trie Implementation and Advanced Operations | [P493_TrieAdvanced.java](src/main/java/a2z/m18_tries/P493_TrieAdvanced.java) |
| 494 | Longest Word with All Prefixes | [P494_LongestWordAllPrefixes.java](src/main/java/a2z/m18_tries/P494_LongestWordAllPrefixes.java) |
| 495 | Number of distinct substrings in a string | [P495_DistinctSubstrings.java](src/main/java/a2z/m18_tries/P495_DistinctSubstrings.java) |
| 496 | Maximum XOR of two numbers in an array   (+ #491 bit prerequisites) | [P496_MaximumXorTwoNumbers.java](src/main/java/a2z/m18_tries/P496_MaximumXorTwoNumbers.java) |
| 497 | Maximum Xor with an element from an array (offline queries) | [P497_MaxXorWithElement.java](src/main/java/a2z/m18_tries/P497_MaxXorWithElement.java) |

## 19. Strings (Advanced)

| # | Problem | File |
|---|---------|------|
| 498 | Reverse every word in a string | [P498_ReverseWords.java](src/main/java/a2z/m19_stringsadvanced/P498_ReverseWords.java) |
| 499 | Minimum number of bracket reversals to make an expression balanced | [P499_MinBracketReversals.java](src/main/java/a2z/m19_stringsadvanced/P499_MinBracketReversals.java) |
| 500 | Count and say | [P500_CountAndSay.java](src/main/java/a2z/m19_stringsadvanced/P500_CountAndSay.java) |
| 502 | Rabin Karp Algorithm   (+ #501 Hashing in strings theory) | [P502_RabinKarp.java](src/main/java/a2z/m19_stringsadvanced/P502_RabinKarp.java) |
| 503 | Z function | [P503_ZFunction.java](src/main/java/a2z/m19_stringsadvanced/P503_ZFunction.java) |
| 504 | KMP Algorithm or LPS array | [P504_KMP.java](src/main/java/a2z/m19_stringsadvanced/P504_KMP.java) |
| 505 | Shortest Palindrome | [P505_ShortestPalindrome.java](src/main/java/a2z/m19_stringsadvanced/P505_ShortestPalindrome.java) |
| 506 | Longest happy prefix | [P506_LongestHappyPrefix.java](src/main/java/a2z/m19_stringsadvanced/P506_LongestHappyPrefix.java) |

## 20. Maths

| # | Problem | File |
|---|---------|------|
| 508 | Print all primes till N (Sieve of Eratosthenes) | [P508_SieveOfEratosthenes.java](src/main/java/a2z/m20_maths/P508_SieveOfEratosthenes.java) |
| 509 | Prime factorisation of a Number (many queries) | [P509_PrimeFactorisation.java](src/main/java/a2z/m20_maths/P509_PrimeFactorisation.java) |
| 510 | Count primes in range L to R | [P510_CountPrimesInRange.java](src/main/java/a2z/m20_maths/P510_CountPrimesInRange.java) |

---

# Patterns section

Each DSA topic has a folder under `src/main/java/patterns/` containing:

- **`PatternGuide.java`**: every core pattern for the topic. For each one: what it is, how to recognise it, a commented reusable template, why it works, its variations, pitfalls and complexity, and the sheet problems that use it. Its `main` demonstrates the templates.
- **Practice questions (`Qxx_*.java`)**: **new problems that are not in the sheet**, each tagged with its pattern. Each one explains how to recognise the pattern, then goes brute -> better -> optimal with interview scripts, dry runs and complexity.

Run any of them like the rest of the project, e.g. `java -cp out patterns.t15_dp.Q07_TravellingSalesmanBitmask`.

### Pattern recognition cheat sheet

Read the problem statement, find the **signal**, and you know which template to use.

| Signal in the problem | Pattern | Guide |
|---|---|---|
| range sums / "everything except i" / many range queries | Prefix / suffix aggregates | t01 |
| many "add v to [l, r]" updates, one final read | Difference array / sweep line | t01 |
| max/min sum **contiguous** subarray (also circular, product) | Kadane | t01 |
| values in 1..n, find missing/duplicate, O(1) space | Cyclic sort / index marking | t01 |
| sorted array + pair/triplet with target | Opposite-end two pointers | t02 |
| in-place remove / dedupe / compact | Read/write pointers | t02 |
| longest/shortest subarray with a monotone condition | Variable sliding window | t02 |
| count subarrays with "exactly K" | atMost(K) - atMost(K-1) | t02 |
| count/longest subarray with sum K (negatives allowed) | Prefix sum + hashmap | t03 |
| group equivalent items | Canonical key in a hashmap | t03 |
| "minimise the maximum" / "maximise the minimum" / smallest feasible X | Binary search on the answer | t04 |
| k-th smallest where counting <= x is cheap | Binary search on the value range | t04 |
| all subsets / permutations / combinations / partitions | Backtracking templates | t06 |
| head may change / delete / merge lists | Dummy node | t07 |
| middle / cycle / k-th from end | Fast & slow pointers | t07 |
| reverse part of a list | In-place reversal | t07 |
| pairs cancel / single odd element / subsets of small n | XOR / bitmask | t08 |
| intervals: max non-overlapping, min arrows | Greedy, sort by end | t09 |
| "best affordable option right now", repeatedly | Greedy + heap | t09, t13 |
| next greater/smaller, spans, histogram | Monotonic stack | t10 |
| sliding-window max, shortest subarray sum >= K with negatives | Monotonic deque | t10 |
| node answer depends on subtrees | Bottom-up DFS (return values) | t11 |
| node answer depends on the root path | Top-down DFS (carry state) | t11 |
| per-level questions | BFS with a level snapshot | t11 |
| k-th smallest / sorted order in a BST | Inorder traversal | t12 |
| top-K / k closest / k most frequent | Bounded heap | t13 |
| merge k sorted things / k smallest pairs | K-way merge heap | t13 |
| running / sliding median | Two heaps | t13 |
| min steps, unit weights | BFS | t14 |
| distance to the NEAREST of many sources | Multi-source BFS | t14 |
| weights 0/1 | 0-1 BFS | t14 |
| prerequisites / ordering | Topological sort | t14 |
| "are these connected?" while edges arrive | Union-Find | t14 |
| count ways / min cost, and greedy fails | Dynamic programming (pick the family) | t15 |
| visit/assign all, n <= 20 | Bitmask DP | t15 |
| prefix queries / wildcard word search / many words on a board | Trie | t16 |
| periodicity / borders / fast substring compare | KMP / Z / rolling hash | t17 |
| huge exponent / nCr mod p / gcd-like structure | Fast power, Fermat inverse, Euclid | t18 |

### Index

#### Arrays  ([PatternGuide](src/main/java/patterns/t01_arrays/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Product of Array Except Self | prefix / suffix aggregates | [Q01_ProductExceptSelf.java](src/main/java/patterns/t01_arrays/Q01_ProductExceptSelf.java) |
| Car Pooling | difference array (sweep line) | [Q02_CarPooling.java](src/main/java/patterns/t01_arrays/Q02_CarPooling.java) |
| Maximum Sum Circular Subarray | Kadane variant | [Q03_MaxCircularSubarraySum.java](src/main/java/patterns/t01_arrays/Q03_MaxCircularSubarraySum.java) |
| First Missing Positive | cyclic sort (index = home of value) | [Q04_FirstMissingPositive.java](src/main/java/patterns/t01_arrays/Q04_FirstMissingPositive.java) |
| Find All Duplicates in an Array | index marking (sign flip) | [Q05_FindAllDuplicates.java](src/main/java/patterns/t01_arrays/Q05_FindAllDuplicates.java) |

#### Two Pointers & Sliding Window  ([PatternGuide](src/main/java/patterns/t02_twopointers_slidingwindow/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Container With Most Water | opposite-ends two pointers | [Q01_ContainerWithMostWater.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q01_ContainerWithMostWater.java) |
| 3Sum Closest | sort + fix one + opposite ends | [Q02_ThreeSumClosest.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q02_ThreeSumClosest.java) |
| Remove Duplicates from Sorted Array II | read/write pointers | [Q03_RemoveDuplicatesII.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q03_RemoveDuplicatesII.java) |
| Find the Duplicate Number | fast & slow pointers on an array | [Q04_FindDuplicateNumber.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q04_FindDuplicateNumber.java) |
| Find All Anagrams in a String | fixed-size sliding window | [Q05_FindAllAnagrams.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q05_FindAllAnagrams.java) |
| Minimum Size Subarray Sum | variable window (shortest valid) | [Q06_MinimumSizeSubarraySum.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q06_MinimumSizeSubarraySum.java) |
| Subarray Product Less Than K | variable window + counting (r - l + 1) | [Q07_SubarrayProductLessThanK.java](src/main/java/patterns/t02_twopointers_slidingwindow/Q07_SubarrayProductLessThanK.java) |

#### Hashing  ([PatternGuide](src/main/java/patterns/t03_hashing/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Group Anagrams | canonical key -> HashMap of groups | [Q01_GroupAnagrams.java](src/main/java/patterns/t03_hashing/Q01_GroupAnagrams.java) |
| Contiguous Array | prefix sum + first-index map (longest) | [Q02_ContiguousArray.java](src/main/java/patterns/t03_hashing/Q02_ContiguousArray.java) |
| Subarray Sums Divisible by K | prefix remainder + count map | [Q03_SubarraySumsDivisibleByK.java](src/main/java/patterns/t03_hashing/Q03_SubarraySumsDivisibleByK.java) |
| 4Sum II | pair split (meet in the middle) | [Q04_FourSumII.java](src/main/java/patterns/t03_hashing/Q04_FourSumII.java) |

#### Binary Search  ([PatternGuide](src/main/java/patterns/t04_binarysearch/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Find K Closest Elements | binary search on the window START | [Q01_FindKClosestElements.java](src/main/java/patterns/t04_binarysearch/Q01_FindKClosestElements.java) |
| Find Minimum in Rotated Sorted Array II (with duplicates) | rotated BS | [Q02_MinInRotatedWithDuplicates.java](src/main/java/patterns/t04_binarysearch/Q02_MinInRotatedWithDuplicates.java) |
| Magnetic Force Between Two Balls | binary search on answer (max-min) | [Q03_MagneticForceBetweenBalls.java](src/main/java/patterns/t04_binarysearch/Q03_MagneticForceBetweenBalls.java) |
| Minimum Speed to Arrive on Time | binary search on answer (minimise) | [Q04_MinSpeedToArriveOnTime.java](src/main/java/patterns/t04_binarysearch/Q04_MinSpeedToArriveOnTime.java) |
| Kth Smallest Element in a Sorted Matrix | binary search on the VALUE range | [Q05_KthSmallestInSortedMatrix.java](src/main/java/patterns/t04_binarysearch/Q05_KthSmallestInSortedMatrix.java) |

#### Strings  ([PatternGuide](src/main/java/patterns/t05_strings/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Palindromic Substrings (count) | expand around centre | [Q01_PalindromicSubstrings.java](src/main/java/patterns/t05_strings/Q01_PalindromicSubstrings.java) |
| Valid Palindrome II | two pointers with one allowed skip | [Q02_ValidPalindromeII.java](src/main/java/patterns/t05_strings/Q02_ValidPalindromeII.java) |
| Decode String | stack for nested structure | [Q03_DecodeString.java](src/main/java/patterns/t05_strings/Q03_DecodeString.java) |
| String Compression | in-place read/write + run detection | [Q04_StringCompression.java](src/main/java/patterns/t05_strings/Q04_StringCompression.java) |

#### Recursion & Backtracking  ([PatternGuide](src/main/java/patterns/t06_recursion_backtracking/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Permutations II (input may contain duplicates) | permutations + dedupe | [Q01_PermutationsII.java](src/main/java/patterns/t06_recursion_backtracking/Q01_PermutationsII.java) |
| Combinations (n choose k) | start-index backtracking + pruning | [Q02_Combinations.java](src/main/java/patterns/t06_recursion_backtracking/Q02_Combinations.java) |
| Restore IP Addresses | segmentation backtracking | [Q03_RestoreIPAddresses.java](src/main/java/patterns/t06_recursion_backtracking/Q03_RestoreIPAddresses.java) |
| Partition to K Equal Sum Subsets | bucket-filling backtracking + pruning | [Q04_PartitionKEqualSumSubsets.java](src/main/java/patterns/t06_recursion_backtracking/Q04_PartitionKEqualSumSubsets.java) |

#### Linked List  ([PatternGuide](src/main/java/patterns/t07_linkedlist/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Reverse Linked List II | in-place sublist reversal + dummy | [Q01_ReverseLinkedListII.java](src/main/java/patterns/t07_linkedlist/Q01_ReverseLinkedListII.java) |
| Reorder List | find middle + reverse + merge | [Q02_ReorderList.java](src/main/java/patterns/t07_linkedlist/Q02_ReorderList.java) |
| Partition List | two dummy heads (split into lists) | [Q03_PartitionList.java](src/main/java/patterns/t07_linkedlist/Q03_PartitionList.java) |
| Remove Duplicates from Sorted List II | dummy head + skip whole runs | [Q04_RemoveDuplicatesSortedListII.java](src/main/java/patterns/t07_linkedlist/Q04_RemoveDuplicatesSortedListII.java) |
| Swap Nodes in Pairs | dummy + local pointer surgery | [Q05_SwapNodesInPairs.java](src/main/java/patterns/t07_linkedlist/Q05_SwapNodesInPairs.java) |

#### Bit Manipulation  ([PatternGuide](src/main/java/patterns/t08_bitmanipulation/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Counting Bits | bit DP (x >> 1, x & (x-1)) | [Q01_CountingBits.java](src/main/java/patterns/t08_bitmanipulation/Q01_CountingBits.java) |
| Sum of Two Integers (without + or -) | bit-by-bit construction (XOR + carry) | [Q02_SumOfTwoIntegers.java](src/main/java/patterns/t08_bitmanipulation/Q02_SumOfTwoIntegers.java) |
| Maximum Product of Word Lengths | bitmask as a set of letters | [Q03_MaxProductWordLengths.java](src/main/java/patterns/t08_bitmanipulation/Q03_MaxProductWordLengths.java) |
| Reverse Bits | bit-by-bit construction / mask swaps | [Q04_ReverseBits.java](src/main/java/patterns/t08_bitmanipulation/Q04_ReverseBits.java) |

#### Greedy  ([PatternGuide](src/main/java/patterns/t09_greedy/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Minimum Number of Arrows to Burst Balloons | interval scheduling (sort by end) | [Q01_MinArrowsBurstBalloons.java](src/main/java/patterns/t09_greedy/Q01_MinArrowsBurstBalloons.java) |
| Partition Labels | last occurrence / farthest reach | [Q02_PartitionLabels.java](src/main/java/patterns/t09_greedy/Q02_PartitionLabels.java) |
| Gas Station | running balance with reset point | [Q03_GasStation.java](src/main/java/patterns/t09_greedy/Q03_GasStation.java) |
| Boats to Save People | sort + two-pointer pairing | [Q04_BoatsToSavePeople.java](src/main/java/patterns/t09_greedy/Q04_BoatsToSavePeople.java) |
| IPO | greedy + heap ("best affordable now") | [Q05_IPO.java](src/main/java/patterns/t09_greedy/Q05_IPO.java) |

#### Stack & Queue (monotonic)  ([PatternGuide](src/main/java/patterns/t10_stackqueue/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Daily Temperatures | monotonic stack (next greater, distance) | [Q01_DailyTemperatures.java](src/main/java/patterns/t10_stackqueue/Q01_DailyTemperatures.java) |
| Remove Duplicate Letters | monotonic stack + lexicographic greedy | [Q02_RemoveDuplicateLetters.java](src/main/java/patterns/t10_stackqueue/Q02_RemoveDuplicateLetters.java) |
| Basic Calculator II | stack evaluation with precedence | [Q03_BasicCalculatorII.java](src/main/java/patterns/t10_stackqueue/Q03_BasicCalculatorII.java) |
| Shortest Subarray with Sum at Least K | monotonic deque over prefix sums | [Q04_ShortestSubarraySumAtLeastK.java](src/main/java/patterns/t10_stackqueue/Q04_ShortestSubarraySumAtLeastK.java) |
| Car Fleet | sort + monotonic stack of arrival times | [Q05_CarFleet.java](src/main/java/patterns/t10_stackqueue/Q05_CarFleet.java) |

#### Binary Trees  ([PatternGuide](src/main/java/patterns/t11_binarytrees/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Count Good Nodes in Binary Tree | top-down DFS (carry the max so far) | [Q01_CountGoodNodes.java](src/main/java/patterns/t11_binarytrees/Q01_CountGoodNodes.java) |
| Sum Root to Leaf Numbers | top-down DFS (carry the number so far) | [Q02_SumRootToLeafNumbers.java](src/main/java/patterns/t11_binarytrees/Q02_SumRootToLeafNumbers.java) |
| Find Largest Value in Each Tree Row | BFS level order (or DFS with depth) | [Q03_LargestValueEachRow.java](src/main/java/patterns/t11_binarytrees/Q03_LargestValueEachRow.java) |
| Path Sum III | prefix sums on root-to-node paths | [Q04_PathSumIII.java](src/main/java/patterns/t11_binarytrees/Q04_PathSumIII.java) |
| House Robber III | tree DP returning a (rob, skip) pair | [Q05_HouseRobberIII.java](src/main/java/patterns/t11_binarytrees/Q05_HouseRobberIII.java) |
| Binary Tree Cameras | tree DP with states / greedy post-order | [Q06_BinaryTreeCameras.java](src/main/java/patterns/t11_binarytrees/Q06_BinaryTreeCameras.java) |

#### Binary Search Trees  ([PatternGuide](src/main/java/patterns/t12_bst/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Range Sum of BST | bounds pruning | [Q01_RangeSumBST.java](src/main/java/patterns/t12_bst/Q01_RangeSumBST.java) |
| Minimum Absolute Difference in BST | inorder traversal with a 'prev' value | [Q02_MinAbsDifferenceBST.java](src/main/java/patterns/t12_bst/Q02_MinAbsDifferenceBST.java) |
| Convert BST to Greater Tree | reverse inorder with a running sum | [Q03_BSTToGreaterTree.java](src/main/java/patterns/t12_bst/Q03_BSTToGreaterTree.java) |
| Trim a Binary Search Tree | bounds + recursive restructuring | [Q04_TrimBST.java](src/main/java/patterns/t12_bst/Q04_TrimBST.java) |
| Convert Sorted Array to Height-Balanced BST | divide at the middle | [Q05_SortedArrayToBST.java](src/main/java/patterns/t12_bst/Q05_SortedArrayToBST.java) |

#### Heaps  ([PatternGuide](src/main/java/patterns/t13_heaps/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| K Closest Points to Origin | top-K with a bounded heap / quickselect | [Q01_KClosestPoints.java](src/main/java/patterns/t13_heaps/Q01_KClosestPoints.java) |
| Find K Pairs with Smallest Sums | k-way merge with a min-heap | [Q02_KPairsSmallestSums.java](src/main/java/patterns/t13_heaps/Q02_KPairsSmallestSums.java) |
| Sliding Window Median | two heaps + lazy deletion | [Q03_SlidingWindowMedian.java](src/main/java/patterns/t13_heaps/Q03_SlidingWindowMedian.java) |
| Reorganize String | greedy scheduling with a max-heap | [Q04_ReorganizeString.java](src/main/java/patterns/t13_heaps/Q04_ReorganizeString.java) |
| Furthest Building You Can Reach | regret heap (use the resource on the largest) | [Q05_FurthestBuilding.java](src/main/java/patterns/t13_heaps/Q05_FurthestBuilding.java) |

#### Graphs  ([PatternGuide](src/main/java/patterns/t14_graphs/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Pacific Atlantic Water Flow | reverse multi-source DFS from the targets | [Q01_PacificAtlantic.java](src/main/java/patterns/t14_graphs/Q01_PacificAtlantic.java) |
| As Far from Land as Possible | multi-source BFS | [Q02_AsFarFromLand.java](src/main/java/patterns/t14_graphs/Q02_AsFarFromLand.java) |
| Minimum Obstacle Removal to Reach Corner | 0-1 BFS | [Q03_MinimumObstacleRemoval.java](src/main/java/patterns/t14_graphs/Q03_MinimumObstacleRemoval.java) |
| Redundant Connection | union-find (first edge closing a cycle) | [Q04_RedundantConnection.java](src/main/java/patterns/t14_graphs/Q04_RedundantConnection.java) |
| Parallel Courses (minimum semesters) | topological sort by levels / DAG longest path | [Q05_ParallelCourses.java](src/main/java/patterns/t14_graphs/Q05_ParallelCourses.java) |
| Clone Graph | traversal + old -> new map (visited) | [Q06_CloneGraph.java](src/main/java/patterns/t14_graphs/Q06_CloneGraph.java) |

#### Dynamic Programming  ([PatternGuide](src/main/java/patterns/t15_dp/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Decode Ways | linear DP (counting, Fibonacci-like) | [Q01_DecodeWays.java](src/main/java/patterns/t15_dp/Q01_DecodeWays.java) |
| Delete and Earn | reduce to a known DP (house robber) | [Q02_DeleteAndEarn.java](src/main/java/patterns/t15_dp/Q02_DeleteAndEarn.java) |
| Perfect Squares | unbounded knapsack (min coins) / BFS | [Q03_PerfectSquares.java](src/main/java/patterns/t15_dp/Q03_PerfectSquares.java) |
| Interleaving String | two-sequence DP (prefix states) | [Q04_InterleavingString.java](src/main/java/patterns/t15_dp/Q04_InterleavingString.java) |
| Minimum Score Triangulation of Polygon | interval DP | [Q05_MinScoreTriangulation.java](src/main/java/patterns/t15_dp/Q05_MinScoreTriangulation.java) |
| Russian Doll Envelopes | LIS in 2D (sort trick + binary search) | [Q06_RussianDollEnvelopes.java](src/main/java/patterns/t15_dp/Q06_RussianDollEnvelopes.java) |
| Travelling Salesman (shortest Hamiltonian cycle) | bitmask DP (Held-Karp) | [Q07_TravellingSalesmanBitmask.java](src/main/java/patterns/t15_dp/Q07_TravellingSalesmanBitmask.java) |

#### Tries  ([PatternGuide](src/main/java/patterns/t16_tries/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Design Add and Search Words Data Structure | trie + DFS for wildcards | [Q01_AddAndSearchWord.java](src/main/java/patterns/t16_tries/Q01_AddAndSearchWord.java) |
| Replace Words | shortest prefix match in a trie | [Q02_ReplaceWords.java](src/main/java/patterns/t16_tries/Q02_ReplaceWords.java) |
| Word Search II | trie + grid backtracking (prefix pruning) | [Q03_WordSearchII.java](src/main/java/patterns/t16_tries/Q03_WordSearchII.java) |
| Map Sum Pairs | aggregate values stored on trie nodes | [Q04_MapSum.java](src/main/java/patterns/t16_tries/Q04_MapSum.java) |

#### String Algorithms (KMP / Z / hashing)  ([PatternGuide](src/main/java/patterns/t17_stringalgorithms/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Repeated Substring Pattern | KMP periodicity (or the doubling trick) | [Q01_RepeatedSubstringPattern.java](src/main/java/patterns/t17_stringalgorithms/Q01_RepeatedSubstringPattern.java) |
| Repeated DNA Sequences | rolling hash / bit-encoding of a fixed window | [Q02_RepeatedDNASequences.java](src/main/java/patterns/t17_stringalgorithms/Q02_RepeatedDNASequences.java) |
| Longest Duplicate Substring | binary search on length + rolling hash | [Q03_LongestDuplicateSubstring.java](src/main/java/patterns/t17_stringalgorithms/Q03_LongestDuplicateSubstring.java) |

#### Maths  ([PatternGuide](src/main/java/patterns/t18_maths/PatternGuide.java))

| Question | Pattern | File |
|---|---|---|
| Super Pow | modular exponentiation with a huge exponent | [Q01_SuperPow.java](src/main/java/patterns/t18_maths/Q01_SuperPow.java) |
| nCr mod prime (many queries) | factorials + modular inverses | [Q02_NcrModPrime.java](src/main/java/patterns/t18_maths/Q02_NcrModPrime.java) |
| Factorial Trailing Zeroes | counting by contribution (Legendre) | [Q03_FactorialTrailingZeroes.java](src/main/java/patterns/t18_maths/Q03_FactorialTrailingZeroes.java) |
| Greatest Common Divisor of Strings | GCD (Euclid) on lengths | [Q04_GcdOfStrings.java](src/main/java/patterns/t18_maths/Q04_GcdOfStrings.java) |
| Excel Sheet Column Title (and Number) | bijective base-26 conversion | [Q05_ExcelColumnTitle.java](src/main/java/patterns/t18_maths/Q05_ExcelColumnTitle.java) |
