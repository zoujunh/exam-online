-- 清空所有题目和分类
DELETE FROM question;
DELETE FROM question_category;

-- 插入分类
INSERT INTO question_category (name, description, sort_no) VALUES
('Java 基础', 'Java 语言基础、集合、并发、JVM 等', 1),
('Vue 3 前端', 'Vue 3 框架、组合式 API、响应式原理等', 2);

-- Java 选择题 10 道 (category = 1)
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SINGLE', '1', 'Java 中以下哪个关键字用于定义一个类？', '["A. interface", "B. class", "C. abstract", "D. enum"]', 'B. class', 5, 'class 是 Java 中用于定义类的关键字。', NULL),
('SINGLE', '1', '下列哪个集合接口是有序且允许重复的？', '["A. Set", "B. List", "C. Map", "D. Collection"]', 'B. List', 5, 'List 接口的特点是有序、可重复；Set 是无序、不重复。', NULL),
('SINGLE', '1', '在 Java 中，以下哪个修饰符表示方法不能被重写？', '["A. static", "B. final", "C. abstract", "D. synchronized"]', 'B. final', 5, 'final 修饰的方法不能被子类重写；static 方法不能被重写但可以被隐藏。', NULL),
('SINGLE', '1', 'HashMap 的默认初始容量是？', '["A. 8", "B. 16", "C. 32", "D. 64"]', 'B. 16', 5, 'HashMap 的默认初始容量是 16，负载因子默认是 0.75。', NULL),
('SINGLE', '1', '以下哪个关键字用于在异常处理中确保资源被关闭？', '["A. finally", "B. finalize", "C. try-with-resources", "D. throws"]', 'C. try-with-resources', 5, 'try-with-resources 是 JDK 7 引入的语法，能自动关闭实现 AutoCloseable 的资源。', NULL),
('SINGLE', '1', 'Java 中的 String 类是否可以被继承？', '["A. 可以", "B. 不可以", "C. 仅在 JDK 9 之后可以", "D. 需要在 JVM 配置中开启"]', 'B. 不可以', 5, 'String 类被 final 修饰，所以不能被继承。', NULL),
('SINGLE', '1', '以下哪种方式可以创建线程？', '["A. 继承 Thread 类并重写 run 方法", "B. 实现 Runnable 接口", "C. 实现 Callable 接口配合 FutureTask", "D. 以上都可以"]', 'D. 以上都可以', 5, 'Java 中有三种创建线程的方式：继承 Thread、实现 Runnable、实现 Callable。', NULL),
('SINGLE', '1', 'Spring Boot 中，默认的配置文件名称是？', '["A. application.properties", "B. application.yml", "C. bootstrap.yml", "D. A 或 B 都对"]', 'D. A 或 B 都对', 5, 'Spring Boot 会同时加载 application.properties 和 application.yml，两者可以共存。', NULL),
('SINGLE', '1', '以下哪个注解用于将一个类标记为 Spring 的组件？', '["A. @Controller", "B. @Service", "C. @Repository", "D. 以上都是"]', 'D. 以上都是', 5, '@Controller、@Service、@Repository 都是 @Component 的特殊化形式，功能相同但语义不同。', NULL),
('SINGLE', '1', 'JVM 垃圾回收算法中，哪种算法会产生内存碎片？', '["A. 标记-清除（Mark-Sweep）", "B. 复制（Copying）", "C. 标记-整理（Mark-Compact）", "D. 分代收集（Generational）"]', 'A. 标记-清除（Mark-Sweep）', 5, '标记-清除算法在清除被回收对象后会产生不连续的内存空间，即内存碎片。', NULL);

-- Java 主观题 2 道 (category = 1)
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SUBJECTIVE', '1', '请简述 Spring Boot 的自动配置原理。', '[]', 'Spring Boot 通过 @SpringBootApplication 注解中的 @EnableAutoConfiguration 启用自动配置。它从 classpath 中的 META-INF/spring.factories 或 AutoConfiguration.imports 文件中读取候选配置类，通过条件注解（@ConditionalOnClass、@ConditionalOnBean 等）筛选出满足条件的配置类并注册为 Spring Bean，从而实现零配置运行。', 15, '自动配置的核心是 Spring Boot Starter 和条件注解，根据 classpath 中存在的类和环境条件自动决定是否启用某些功能。', NULL),
('SUBJECTIVE', '1', '请说明 synchronized 和 ReentrantLock 的区别，以及各自适用场景。', '[]', 'synchronized 是 Java 关键字，由 JVM 实现，自动释放锁，支持锁粗化、偏向锁等优化，但不能中断等待锁的线程。ReentrantLock 是 JDK 5 提供的 API，是显式锁，需要手动加锁解锁，支持 tryLock 等待超时、可中断锁、公平锁等功能。适用场景：简单同步用 synchronized；需要高级特性（超时、中断、公平）用 ReentrantLock。', 15, '两者都是可重入锁，ReentrantLock 提供了更高的灵活性。', NULL);

-- Vue 选择题 10 道 (category = 2)
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SINGLE', '2', 'Vue 3 中，推荐使用的状态管理库是？', '["A. Vuex", "B. Pinia", "C. Redux", "D. MobX"]', 'B. Pinia', 5, 'Vue 3 官方推荐使用 Pinia 作为新一代状态管理库，是 Vuex 的替代品，API 更简洁且支持 TypeScript。', NULL),
('SINGLE', '2', '以下哪个是 Vue 3 新增的用于组合式 API 的入口函数？', '["A. created()", "B. beforeMount()", "C. setup()", "D. mounted()"]', 'C. setup()', 5, 'setup() 是 Vue 3 新增的组合式 API 入口函数，在 beforeCreate 之前执行，this 指向 undefined。', NULL),
('SINGLE', '2', 'Vue 中实现双向数据绑定的指令是？', '["A. v-bind", "B. v-model", "C. v-on", "D. v-show"]', 'B. v-model', 5, 'v-model 是双向绑定指令，用于在表单元素和数据之间建立双向绑定关系。', NULL),
('SINGLE', '2', '在 Vue Router 中，用于声明式导航的组件是？', '["A. <a>", "B. <router-link>", "C. <navigator>", "D. <route>"]', 'B. <router-link>', 5, '<router-link> 用于创建导航链接，<router-view> 用于展示路由对应的组件。', NULL),
('SINGLE', '2', '以下哪个生命周期钩子在组件被销毁前调用？', '["A. beforeCreate", "B. created", "C. beforeMount", "D. beforeUnmount"]', 'D. beforeUnmount', 5, 'Vue 3 中组件卸载前调用 beforeUnmount，卸载后调用 unmounted。', NULL),
('SINGLE', '2', 'Vue 3 的响应式系统中，以下哪个能正确实现深度响应式？', '["A. reactive()", "B. ref() 单层值", "C. 普通对象赋值", "D. JSON.parse()"]', 'A. reactive()', 5, 'reactive() 会将对象深度转换为 Proxy，实现深度响应式。', NULL),
('SINGLE', '2', 'Element Plus 中，用于表单验证的组件是？', '["A. el-form", "B. el-table", "C. el-dialog", "D. el-tree"]', 'A. el-form', 5, 'el-form 配合 el-form-item 使用，通过 rules 属性定义验证规则实现表单验证。', NULL),
('SINGLE', '2', 'Vite 相比 webpack 的主要优势是？', '["A. 支持更多插件", "B. 开发环境基于 ESM 秒级启动和热更新", "C. 更好的 Tree Shaking", "D. 更完善的生态"]', 'B. 开发环境基于 ESM 秒级启动和热更新', 5, 'Vite 利用浏览器原生 ES Module 实现按需编译，开发启动速度极快。', NULL),
('SINGLE', '2', '在 Pinia 中，哪个方法用于定义存储？', '["A. createStore", "B. defineStore", "C. useStore", "D. registerStore"]', 'B. defineStore', 5, 'Pinia 使用 defineStore() 函数来定义 store，是创建 store 的唯一入口。', NULL),
('SINGLE', '2', 'Vue 中使用 v-for 时，以下哪个属性用于指定每项的唯一标识？', '["A. id", "B. key", "C. index", "D. name"]', 'B. key', 5, 'v-for 需要绑定 key 属性来给每个节点一个唯一标识，以优化渲染性能。', NULL);

-- Vue 主观题 2 道 (category = 2)
INSERT INTO question (type, category, content, options_json, answer, score, analysis, created_by) VALUES
('SUBJECTIVE', '2', '请说明 Vue 3 组合式 API（Composition API）的优势，以及在什么场景下使用它比选项式 API 更有优势？', '[]', '组合式 API 的优势：1）更好的逻辑复用，通过 composable 函数跨组件共享逻辑，无需 mixins；2）代码组织更灵活，相关逻辑可以放在一起；3）更好的 TypeScript 支持；4）更好的代码压缩率。适用场景：大型复杂组件中逻辑复杂时；多个组件需要复用相同逻辑时。', 15, '组合式 API 是 Vue 3 的核心特性，适合中大型项目，能显著提升代码可维护性。', NULL),
('SUBJECTIVE', '2', '请解释 Vue 响应式原理，说明 Vue 2 和 Vue 3 在响应式实现上的主要区别。', '[]', 'Vue 2 通过 Object.defineProperty 实现响应式，无法检测到对象属性的添加和删除。Vue 3 通过 Proxy 代理整个对象，可以检测到任意属性的添加、删除和修改，性能更好。Vue 3 的响应式系统是懒执行的，只有当访问属性时才进行依赖收集。', 15, 'Proxy 是 ES6 新特性，Vue 3 全面使用 Proxy 替代了 Object.defineProperty，解决了 Vue 2 响应式的多个痛点。', NULL);
