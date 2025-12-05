-- 修复现有题目，为它们添加 course_id 和 teacher_id
-- 假设存在 course_id = 1 和 teacher_id = 1 的数据
-- 请根据实际数据库中的课程ID和教师ID进行调整

-- 更新现有题目，添加课程ID和教师ID
UPDATE problems SET course_id = 1, teacher_id = 1 WHERE title = '两数之和';
UPDATE problems SET course_id = 1, teacher_id = 1 WHERE title = '回文数';
UPDATE problems SET course_id = 1, teacher_id = 1 WHERE title = '有效的括号';

-- 插入更多测试题目（带有 course_id 和 teacher_id）
INSERT INTO problems (title, description, difficulty, examples, constraints, course_id, teacher_id, create_time, update_time, deleted) VALUES
('最大子数组和',
'给你一个整数数组 nums ，请你找出一个具有最大和的连续子数组（子数组最少包含一个元素），返回其最大和。

子数组是数组中的一个连续部分。',
'Medium',
'[{"input":"nums = [-2,1,-3,4,-1,2,1,-5,4]","output":"6"},{"input":"nums = [1]","output":"1"},{"input":"nums = [5,4,-1,7,8]","output":"23"}]',
'1 <= nums.length <= 10^5
-10^4 <= nums[i] <= 10^4',
1, 1, NOW(), NOW(), 0),

('爬楼梯',
'假设你正在爬楼梯。需要 n 阶你才能到达楼顶。

每次你可以爬 1 或 2 个台阶。你有多少种不同的方法可以爬到楼顶呢？',
'Easy',
'[{"input":"n = 2","output":"2"},{"input":"n = 3","output":"3"},{"input":"n = 4","output":"5"}]',
'1 <= n <= 45',
1, 1, NOW(), NOW(), 0),

('反转链表',
'给你单链表的头节点 head ，请你反转链表，并返回反转后的链表。',
'Easy',
'[{"input":"head = [1,2,3,4,5]","output":"[5,4,3,2,1]"},{"input":"head = [1,2]","output":"[2,1]"},{"input":"head = []","output":"[]"}]',
'链表中节点的数目范围是 [0, 5000]
-5000 <= Node.val <= 5000',
1, 1, NOW(), NOW(), 0);

