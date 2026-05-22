-- ============================================================
-- C 语言题库（选择题 10 道 + 主观题 2 道）
-- 分类名：C 语言（将自动获取 category_id）
-- ============================================================

-- 先插入分类（如果不存在）
INSERT IGNORE INTO question_category (name, description, sort_no)
VALUES ('C 语言', 'C 语言基础、指针、内存管理、预处理等', 4);

-- 获取分类 ID（假设 C 语言的 id 为 4，但如果已有其他数据请调整）
SET @c_id = (SELECT id FROM question_category WHERE name = 'C 语言' LIMIT 1);

-- C 选择题
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SINGLE', @c_id, 'C 语言中，以下哪个运算符用于取地址？',
 '["A. *", "B. &", "C. ->", "D. ."]',
 'B. &', 5, '& 是取地址运算符，* 是指针解引用运算符。', NULL),

('SINGLE', @c_id, '以下哪个头文件包含了 printf 和 scanf 的声明？',
 '["A. <stdlib.h>", "B. <stdio.h>", "C. <string.h>", "D. <math.h>"]',
 'B. <stdio.h>', 5, 'printf 和 scanf 是标准输入输出函数，声明在 <stdio.h> 中。', NULL),

('SINGLE', @c_id, 'C 语言中，sizeof(int) 在 32 位系统上的值通常是？',
 '["A. 2", "B. 4", "C. 8", "D. 16"]',
 'B. 4', 5, '在 32 位系统上 int 通常占 4 字节，注意 16 位系统上 int 为 2 字节。', NULL),

('SINGLE', @c_id, '以下哪个关键字用于定义常量？',
 '["A. const", "B. static", "C. volatile", "D. register"]',
 'A. const', 5, 'const 修饰的变量是只读的，不能被修改。', NULL),

('SINGLE', @c_id, 'C 语言中，字符串 "hello" 在内存中占几个字节？',
 '["A. 5", "B. 6", "C. 7", "D. 8"]',
 'B. 6', 5, '字符串 "hello" 有 5 个字符，加上结尾的 \\0 共 6 个字节。', NULL),

('SINGLE', @c_id, '以下哪种方式能正确声明一个指向 int 的指针？',
 '["A. int ptr;", "B. int *ptr;", "C. ptr int*;", "D. int& ptr;"]',
 'B. int *ptr;', 5, 'int *ptr 声明了一个指向 int 类型的指针变量。', NULL),

('SINGLE', @c_id, 'C 语言中，break 语句的作用是？',
 '["A. 结束整个程序", "B. 跳出当前循环或 switch", "C. 跳过本次循环剩余语句", "D. 终止所有循环"]',
 'B. 跳出当前循环或 switch', 5, 'break 用于跳出当前所在的循环或 switch 语句，continue 用于跳过本次循环剩余部分。', NULL),

('SINGLE', @c_id, '以下哪个是合法的 C 语言数组定义？',
 '["A. int arr[];", "B. int arr[5];", "C. int arr[] = {1,2,3};", "D. B 和 C 都对"]',
 'D. B 和 C 都对', 5, 'int arr[5] 定义固定大小数组，int arr[] = {1,2,3} 根据初始化列表自动推断大小。', NULL),

('SINGLE', @c_id, 'C 语言中，以下哪个预处理指令用于包含头文件？',
 '["A. #define", "B. #include", "C. #ifdef", "D. #pragma"]',
 'B. #include', 5, '#include 用于将指定的头文件内容包含到当前文件中。', NULL),

('SINGLE', @c_id, 'C 语言中 free() 函数的作用是？',
 '["A. 释放变量内存", "B. 释放动态分配的内存", "C. 清空数组", "D. 释放栈内存"]',
 'B. 释放动态分配的内存', 5, 'free() 用于释放通过 malloc/calloc/realloc 分配的内存。', NULL);

-- C 主观题
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SUBJECTIVE', @c_id, '请解释 C 语言中指针和数组的关系，并说明 arr 和 &arr 的区别。',
 '[]',
 '数组名 arr 在多数表达式中被隐式转换为指向数组首元素的指针，即 arr 等价于 &arr[0]。而 &arr 取的是整个数组的地址，虽然值上与 &arr[0] 相同，但类型不同——arr 的类型是 `int*`，&arr 的类型是 `int(*)[n]`。当 arr 作为 sizeof 的操作数或取地址 &arr 时，数组名不转换为指针。',
 15, '核心概念：数组名在隐式转换中等价于指向首元素的指针，但取地址 &arr 得到的是整个数组的指针，指针类型和步长都不同。', NULL),

('SUBJECTIVE', @c_id, '请说明 C 语言中 static 关键字在不同位置的三种作用。',
 '[]',
 '（1）修饰局部变量：static 局部变量的生命周期延长至整个程序运行期间，但作用域不变，初始化只执行一次。（2）修饰全局变量/函数：static 全局变量或函数的作用域被限制在声明它的文件内，其他文件无法通过 extern 访问，实现了信息隐藏。（3）在函数内部修饰静态变量，即使函数被多次调用，静态变量也只初始化一次，并保留上一次的值。',
 15, 'static 在不同位置含义不同：控制生命周期、控制可见性、保持持久状态。', NULL);
