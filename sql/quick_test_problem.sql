-- 快速测试脚本 - 为代码练习添加测试题目

-- 1. 首先查看现有课程
SELECT id, course_name, teacher_id FROM course LIMIT 5;

-- 2. 如果你看到了课程，记下一个课程ID（例如 id=1）
-- 然后插入测试题目到该课程

-- 示例：插入到课程ID=1，教师ID=1（请根据实际情况修改）
INSERT INTO problems (title, description, difficulty, examples, constraints, course_id, teacher_id, create_time, update_time, deleted)
VALUES
(
  '测试题目：Hello World',
  '编写一个程序，输出 "Hello, World!"',
  'Easy',
  '[{"input":"","output":"Hello, World!"}]',
  '无特殊约束',
  1,  -- 请修改为实际的课程ID
  1,  -- 请修改为实际的教师ID
  NOW(),
  NOW(),
  0
);

-- 3. 验证插入
SELECT id, title, course_id, teacher_id FROM problems WHERE title LIKE '%测试题目%';

-- 4. 测试查询（将 1 替换为实际的课程ID）
SELECT id, title, difficulty FROM problems WHERE course_id = 1 AND deleted = 0;

