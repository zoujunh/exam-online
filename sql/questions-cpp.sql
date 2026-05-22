-- ============================================================
-- C++ 语言题库（选择题 10 道 + 主观题 2 道）
-- 分类名：C++ 基础
-- ============================================================

INSERT IGNORE INTO question_category (name, description, sort_no)
VALUES ('C++ 基础', 'C++ 语法、面向对象、STL、RAII、多态等', 5);

SET @cpp_id = (SELECT id FROM question_category WHERE name = 'C++ 基础' LIMIT 1);

-- C++ 选择题
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SINGLE', @cpp_id, 'C++ 中，以下哪个关键字用于实现多态？',
 '["A. static", "B. virtual", "C. explicit", "D. inline"]',
 'B. virtual', 5, 'virtual 关键字用于声明虚函数，通过基类指针或引用调用派生类重写的方法从而实现多态。', NULL),

('SINGLE', @cpp_id, '以下哪种方式可以避免头文件被重复包含？',
 '["A. #pragma once", "B. #ifndef / #define / #endif", "C. 使用 namespace", "D. A 和 B 都可以"]',
 'D. A 和 B 都可以', 5, '#pragma once 和 #ifndef/#define/#endif 都是防止头文件重复包含的常用方法。', NULL),

('SINGLE', @cpp_id, 'C++ 中，new 和 malloc 的主要区别是什么？',
 '["A. new 是运算符，malloc 是函数", "B. new 会自动调用构造函数", "C. new 返回的类型安全指针", "D. 以上都是"]',
 'D. 以上都是', 5, 'new 是 C++ 运算符，自动调用构造函数并返回类型安全指针；malloc 是 C 函数，只分配内存不初始化。', NULL),

('SINGLE', @cpp_id, '以下哪个 STL 容器内部是基于红黑树实现的？',
 '["A. vector", "B. list", "C. map", "D. unordered_map"]',
 'C. map', 5, 'map 和 set 基于红黑树实现，元素自动排序；unordered_map 基于哈希表。', NULL),

('SINGLE', @cpp_id, 'C++ 中，以下哪个表示引用声明？',
 '["A. int &r = a;", "B. int *p = &a;", "C. int r = a;", "D. int &&r = a;"]',
 'A. int &r = a;', 5, '& 在声明时表示引用，&& 表示右值引用。引用是变量的别名，一旦绑定不能改变。', NULL),

('SINGLE', @cpp_id, 'C++11 引入的移动语义的核心机制是？',
 '["A. 拷贝构造函数", "B. 右值引用和 move 语义", "C. lambda 表达式", "D. 智能指针"]',
 'B. 右值引用和 move 语义', 5, 'C++11 通过右值引用 (&&) 和 std::move 实现移动语义，避免不必要的深拷贝，提高性能。', NULL),

('SINGLE', @cpp_id, '以下哪个智能指针不支持共享所有权？',
 '["A. shared_ptr", "B. unique_ptr", "C. weak_ptr", "D. auto_ptr"]',
 'B. unique_ptr', 5, 'unique_ptr 独占所有权，不能拷贝只能移动；shared_ptr 通过引用计数实现共享所有权。', NULL),

('SINGLE', @cpp_id, 'C++ 中，虚函数表（vtable）是在什么时候建立的？',
 '["A. 编译期", "B. 链接期", "C. 运行时构造函数调用前", "D. 运行时第一次调用虚函数时"]',
 'A. 编译期', 5, 'vtable 在编译期由编译器生成，每个包含虚函数的类都有一个 vtable，对象在构造时被赋予 vptr 指针指向对应的 vtable。', NULL),

('SINGLE', @cpp_id, 'C++ 中，以下哪个关键字用于显式禁止拷贝构造？',
 '["A. delete", "B. default", "C. explicit", "D. noexcept"]',
 'A. delete', 5, 'C++11 中可以使用 `= delete` 来禁止编译器生成默认的拷贝构造函数或赋值运算符。', NULL),

('SINGLE', @cpp_id, '以下哪个是 RAII（资源获取即初始化）的核心思想？',
 '["A. 用对象管理资源，在构造函数获取，析构函数释放", "B. 手动 malloc 和 free", "C. 使用全局变量管理资源", "D. 在 try-catch 中管理资源"]',
 'A. 用对象管理资源，在构造函数获取，析构函数释放', 5, 'RAII 是 C++ 的核心设计思想，将资源生命周期绑定到对象生命周期，利用栈展开自动调用析构函数释放资源。', NULL);

-- C++ 主观题
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SUBJECTIVE', @cpp_id, '请说明 C++ 中虚函数、纯虚函数和抽象类的概念，并说明各自的用途。',
 '[]',
 '虚函数（virtual function）是在基类中用 virtual 声明的成员函数，允许派生类重写它，通过基类指针或引用调用时实现动态绑定。纯虚函数（pure virtual function）是在虚函数声明后加 `= 0`，要求派生类必须重写该函数才能实例化。包含纯虚函数的类称为抽象类（abstract class），不能实例化，仅作为接口使用。用途：虚函数用于运行时多态，纯虚函数用于设计接口规范，抽象类用于定义接口层次结构。',
 15, '虚函数实现运行期多态，纯虚函数定义接口契约，抽象类作为接口基类。三者共同构成 C++ 面向对象编程的多态机制。', NULL),

('SUBJECTIVE', @cpp_id, '请比较 vector 和 list 的底层实现、性能特点及适用场景。',
 '[]',
 'vector 底层是连续内存数组，支持随机访问 O(1)，在尾部插入/删除为均摊 O(1)，但在中间插入/删除需要移动元素 O(n)。list 底层是双向链表，不支持随机访问 O(n)，任意位置插入/删除都是 O(1)。适用场景：频繁随机访问、主要在尾部操作选 vector；频繁在中间插入/删除、对随机访问无要求选 list。另外，vector 的缓存局部性好，实际遍历性能往往优于 list。',
 15, 'vector = 连续内存 + 随机访问，list = 链表 + 任意插入删除。C++ 面试高频题。', NULL);
