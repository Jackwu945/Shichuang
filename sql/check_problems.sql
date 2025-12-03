-- 检查和修复 problems 表的脚本

-- 1. 检查现有题目数据
SELECT id, title, course_id, teacher_id, deleted FROM problems;

-- 2. 检查是否存在课程数据
SELECT id, course_name FROM course LIMIT 5;

-- 3. 检查是否存在教师数据
SELECT id, username, role FROM users WHERE role = 'teacher' LIMIT 5;

-- 4. 如果上面的查询显示有课程和教师，使用以下命令更新题目
-- 请将下面的 1 替换为实际存在的 course_id 和 teacher_id

-- 更新现有题目（如果它们的 course_id 或 teacher_id 为 NULL）
UPDATE problems
SET course_id = 1, teacher_id = 1
WHERE course_id IS NULL OR teacher_id IS NULL;

-- 5. 验证更新
SELECT id, title, course_id, teacher_id, difficulty, deleted FROM problems;

