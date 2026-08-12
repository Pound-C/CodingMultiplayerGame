--liquibase formatted sql

--changeset leetduel:002-seed-problems splitStatements:false
-- ============================================================
-- 1. Two Sum
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'two-sum', 'Two Sum',
    $md$Given an array of integers `nums` and an integer `target`, return the indices of the two numbers such that they add up to `target`.

You may assume each input has exactly **one** solution, and you may not use the same element twice. Return the two indices, in the order you find them scanning left to right.$md$,
    'EASY', 'twoSum',
    '[{"name":"nums","type":"int[]"},{"name":"target","type":"int"}]', 'int[]',
    $j$class Solution {
    public int[] twoSum(int[] nums, int target) {
        // your code here
        return new int[]{};
    }
}$j$,
    $p$class Solution:
    def twoSum(self, nums, target):
        # your code here
        pass$p$,
    $js$function twoSum(nums, target) {
    // your code here
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[2,7,11,15],9]', '[0,1]', true, 1),
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[3,2,4],6]', '[1,2]', true, 2),
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[3,3],6]', '[0,1]', false, 3),
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[1,2,3,4,5],9]', '[3,4]', false, 4),
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[-1,-2,-3,-4,-5],-8]', '[2,4]', false, 5),
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[0,4,3,0],0]', '[0,3]', false, 6),
((SELECT id FROM problems WHERE slug = 'two-sum'), '[[5,75,25],100]', '[1,2]', false, 7);

-- ============================================================
-- 2. Valid Parentheses
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'valid-parentheses', 'Valid Parentheses',
    $md$Given a string `s` containing just the characters `(`, `)`, `{`, `}`, `[` and `]`, determine if the input string is valid.

An input string is valid if every opening bracket is closed by the same type of bracket, and brackets are closed in the correct order.$md$,
    'EASY', 'isValid',
    '[{"name":"s","type":"string"}]', 'boolean',
    $j$class Solution {
    public boolean isValid(String s) {
        // your code here
        return false;
    }
}$j$,
    $p$class Solution:
    def isValid(self, s):
        # your code here
        pass$p$,
    $js$function isValid(s) {
    // your code here
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '["()"]', 'true', true, 1),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '["()[]{}"]', 'true', true, 2),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '["(]"]', 'false', false, 3),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '["([)]"]', 'false', false, 4),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '["{[]}"]', 'true', false, 5),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '[""]', 'true', false, 6),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '["((("]', 'false', false, 7),
((SELECT id FROM problems WHERE slug = 'valid-parentheses'), '[")("]', 'false', false, 8);

-- ============================================================
-- 3. Binary Search
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'binary-search', 'Binary Search',
    $md$Given a sorted (ascending), zero-indexed array of distinct integers `nums` and an integer `target`, return the index of `target` if it exists, or `-1` otherwise. Your solution should run in O(log n) time.$md$,
    'EASY', 'search',
    '[{"name":"nums","type":"int[]"},{"name":"target","type":"int"}]', 'int',
    $j$class Solution {
    public int search(int[] nums, int target) {
        // your code here
        return -1;
    }
}$j$,
    $p$class Solution:
    def search(self, nums, target):
        # your code here
        return -1$p$,
    $js$function search(nums, target) {
    // your code here
    return -1;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[-1,0,3,5,9,12],9]', '4', true, 1),
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[-1,0,3,5,9,12],2]', '-1', true, 2),
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[5],5]', '0', false, 3),
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[5],-5]', '-1', false, 4),
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[1,2,3,4,5,6,7,8,9,10],1]', '0', false, 5),
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[1,2,3,4,5,6,7,8,9,10],10]', '9', false, 6),
((SELECT id FROM problems WHERE slug = 'binary-search'), '[[],5]', '-1', false, 7);

-- ============================================================
-- 4. Best Time to Buy and Sell Stock
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'best-time-to-buy-sell-stock', 'Best Time to Buy and Sell Stock',
    $md$You are given an array `prices` where `prices[i]` is the price of a stock on day `i`. Choose a single day to buy and a later day to sell to maximize profit. Return the maximum profit, or `0` if no profit is possible.$md$,
    'EASY', 'maxProfit',
    '[{"name":"prices","type":"int[]"}]', 'int',
    $j$class Solution {
    public int maxProfit(int[] prices) {
        // your code here
        return 0;
    }
}$j$,
    $p$class Solution:
    def maxProfit(self, prices):
        # your code here
        return 0$p$,
    $js$function maxProfit(prices) {
    // your code here
    return 0;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[7,1,5,3,6,4]]', '5', true, 1),
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[7,6,4,3,1]]', '0', true, 2),
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[2,4,1]]', '2', false, 3),
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[1]]', '0', false, 4),
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[3,3,3,3]]', '0', false, 5),
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[1,2,3,4,5]]', '4', false, 6),
((SELECT id FROM problems WHERE slug = 'best-time-to-buy-sell-stock'), '[[9,1,9]]', '8', false, 7);

-- ============================================================
-- 5. Maximum Subarray
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'maximum-subarray', 'Maximum Subarray',
    $md$Given an integer array `nums`, find the contiguous subarray (containing at least one number) which has the largest sum, and return that sum.$md$,
    'MEDIUM', 'maxSubArray',
    '[{"name":"nums","type":"int[]"}]', 'int',
    $j$class Solution {
    public int maxSubArray(int[] nums) {
        // your code here
        return 0;
    }
}$j$,
    $p$class Solution:
    def maxSubArray(self, nums):
        # your code here
        return 0$p$,
    $js$function maxSubArray(nums) {
    // your code here
    return 0;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[-2,1,-3,4,-1,2,1,-5,4]]', '6', true, 1),
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[1]]', '1', true, 2),
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[5,4,-1,7,8]]', '23', false, 3),
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[-1]]', '-1', false, 4),
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[-2,-1]]', '-1', false, 5),
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[1,2,3,4]]', '10', false, 6),
((SELECT id FROM problems WHERE slug = 'maximum-subarray'), '[[-5,-4,-3,-1,-2]]', '-1', false, 7);

-- ============================================================
-- 6. Contains Duplicate
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'contains-duplicate', 'Contains Duplicate',
    $md$Given an integer array `nums`, return `true` if any value appears at least twice in the array, and `false` if every element is distinct.$md$,
    'EASY', 'containsDuplicate',
    '[{"name":"nums","type":"int[]"}]', 'boolean',
    $j$class Solution {
    public boolean containsDuplicate(int[] nums) {
        // your code here
        return false;
    }
}$j$,
    $p$class Solution:
    def containsDuplicate(self, nums):
        # your code here
        return False$p$,
    $js$function containsDuplicate(nums) {
    // your code here
    return false;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[1,2,3,1]]', 'true', true, 1),
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[1,2,3,4]]', 'false', true, 2),
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[1,1,1,3,3,4,3,2,4,2]]', 'true', false, 3),
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[]]', 'false', false, 4),
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[7]]', 'false', false, 5),
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[0,0]]', 'true', false, 6),
((SELECT id FROM problems WHERE slug = 'contains-duplicate'), '[[1,2,3,4,5,6,7,8,9,10]]', 'false', false, 7);

-- ============================================================
-- 7. Climbing Stairs
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'climbing-stairs', 'Climbing Stairs',
    $md$You are climbing a staircase with `n` steps. Each time you can climb either `1` or `2` steps. In how many distinct ways can you climb to the top?$md$,
    'EASY', 'climbStairs',
    '[{"name":"n","type":"int"}]', 'int',
    $j$class Solution {
    public int climbStairs(int n) {
        // your code here
        return 0;
    }
}$j$,
    $p$class Solution:
    def climbStairs(self, n):
        # your code here
        return 0$p$,
    $js$function climbStairs(n) {
    // your code here
    return 0;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[2]', '2', true, 1),
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[3]', '3', true, 2),
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[4]', '5', false, 3),
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[5]', '8', false, 4),
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[1]', '1', false, 5),
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[6]', '13', false, 6),
((SELECT id FROM problems WHERE slug = 'climbing-stairs'), '[10]', '89', false, 7);

-- ============================================================
-- 8. Valid Anagram
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'valid-anagram', 'Valid Anagram',
    $md$Given two strings `s` and `t`, return `true` if `t` is an anagram of `s`, and `false` otherwise.$md$,
    'EASY', 'isAnagram',
    '[{"name":"s","type":"string"},{"name":"t","type":"string"}]', 'boolean',
    $j$class Solution {
    public boolean isAnagram(String s, String t) {
        // your code here
        return false;
    }
}$j$,
    $p$class Solution:
    def isAnagram(self, s, t):
        # your code here
        return False$p$,
    $js$function isAnagram(s, t) {
    // your code here
    return false;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["anagram","nagaram"]', 'true', true, 1),
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["rat","car"]', 'false', true, 2),
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["a","ab"]', 'false', false, 3),
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["",""]', 'true', false, 4),
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["aacc","ccac"]', 'false', false, 5),
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["listen","silent"]', 'true', false, 6),
((SELECT id FROM problems WHERE slug = 'valid-anagram'), '["abc","cab"]', 'true', false, 7);

-- ============================================================
-- 9. Reverse Integer
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'reverse-integer', 'Reverse Integer',
    $md$Given a signed 32-bit integer `x`, return `x` with its digits reversed. If reversing `x` causes the value to go outside the signed 32-bit integer range `[-2^31, 2^31 - 1]`, return `0`.$md$,
    'MEDIUM', 'reverseInt',
    '[{"name":"x","type":"int"}]', 'int',
    $j$class Solution {
    public int reverseInt(int x) {
        // your code here
        return 0;
    }
}$j$,
    $p$class Solution:
    def reverseInt(self, x):
        # your code here
        return 0$p$,
    $js$function reverseInt(x) {
    // your code here
    return 0;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[123]', '321', true, 1),
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[-123]', '-321', true, 2),
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[120]', '21', false, 3),
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[0]', '0', false, 4),
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[1534236469]', '0', false, 5),
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[-2147483648]', '0', false, 6),
((SELECT id FROM problems WHERE slug = 'reverse-integer'), '[100]', '1', false, 7);

-- ============================================================
-- 10. Product of Array Except Self
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'product-of-array-except-self', 'Product of Array Except Self',
    $md$Given an integer array `nums` of length at least 2, return an array `answer` such that `answer[i]` is equal to the product of all the elements of `nums` except `nums[i]`.$md$,
    'MEDIUM', 'productExceptSelf',
    '[{"name":"nums","type":"int[]"}]', 'int[]',
    $j$class Solution {
    public int[] productExceptSelf(int[] nums) {
        // your code here
        return new int[]{};
    }
}$j$,
    $p$class Solution:
    def productExceptSelf(self, nums):
        # your code here
        pass$p$,
    $js$function productExceptSelf(nums) {
    // your code here
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[1,2,3,4]]', '[24,12,8,6]', true, 1),
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[-1,1,0,-3,3]]', '[0,0,9,0,0]', true, 2),
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[2,3]]', '[3,2]', false, 3),
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[1,1,1,1]]', '[1,1,1,1]', false, 4),
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[5,6]]', '[6,5]', false, 5),
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[10,3,5,6,2]]', '[180,600,360,300,900]', false, 6),
((SELECT id FROM problems WHERE slug = 'product-of-array-except-self'), '[[1,0]]', '[0,1]', false, 7);

-- ============================================================
-- 11. Longest Common Prefix
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'longest-common-prefix', 'Longest Common Prefix',
    $md$Write a function to find the longest common prefix string amongst an array of strings `strs`. If there is no common prefix, return an empty string `""`.$md$,
    'EASY', 'longestCommonPrefix',
    '[{"name":"strs","type":"string[]"}]', 'string',
    $j$class Solution {
    public String longestCommonPrefix(String[] strs) {
        // your code here
        return "";
    }
}$j$,
    $p$class Solution:
    def longestCommonPrefix(self, strs):
        # your code here
        return ""$p$,
    $js$function longestCommonPrefix(strs) {
    // your code here
    return "";
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["flower","flow","flight"]]', '"fl"', true, 1),
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["dog","racecar","car"]]', '""', true, 2),
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["interspecies","interstellar","interstate"]]', '"inters"', false, 3),
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["throne"]]', '"throne"', false, 4),
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["throne","dungeon"]]', '""', false, 5),
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["a"]]', '"a"', false, 6),
((SELECT id FROM problems WHERE slug = 'longest-common-prefix'), '[["ab","a"]]', '"a"', false, 7);

-- ============================================================
-- 12. Number of Islands
-- ============================================================
INSERT INTO problems (slug, title, statement_markdown, difficulty, function_name, params_json, return_type, java_stub, python_stub, js_stub)
VALUES (
    'number-of-islands', 'Number of Islands',
    $md$Given an `m x n` 2D grid, represented as an array of row strings made up of `'1'` (land) and `'0'` (water), return the number of islands. An island is surrounded by water and formed by connecting adjacent lands horizontally or vertically.$md$,
    'MEDIUM', 'numIslands',
    '[{"name":"grid","type":"string[]"}]', 'int',
    $j$class Solution {
    public int numIslands(String[] grid) {
        // your code here
        return 0;
    }
}$j$,
    $p$class Solution:
    def numIslands(self, grid):
        # your code here
        return 0$p$,
    $js$function numIslands(grid) {
    // your code here
    return 0;
}$js$
);

INSERT INTO test_cases (problem_id, input, expected_output, is_sample, order_index) VALUES
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["11110","11010","11000","00000"]]', '1', true, 1),
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["11000","11000","00100","00011"]]', '3', true, 2),
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["1"]]', '1', false, 3),
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["0"]]', '0', false, 4),
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["10101"]]', '3', false, 5),
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["111","010","111"]]', '1', false, 6),
((SELECT id FROM problems WHERE slug = 'number-of-islands'), '[["1100","1100","0011","0011"]]', '2', false, 7);
