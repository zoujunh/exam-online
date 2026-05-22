# 在线考试系统

Spring Boot 3.3 + Vue 3 全栈在线考试系统，支持题库管理、自动组卷、学生考试、主观题阅卷、补考生成等功能。

---

## 项目结构

```
exam/
├── frontend/          # Vue 3 前端页面
├── sql/               # 数据库脚本
├── src/main/
│   ├── java/com/exam/ # 后端 Java 代码
│   └── resources/
│       └── application.yml  # 后端配置
└── README.md
```

---

## 后端目录 (`src/main/java/com/exam/`)

### 启动入口
| 文件 | 说明 |
|---|---|
| `ExamApplication.java` | Spring Boot 启动类 |

### common — 统一返回 & 异常处理
| 文件 | 说明 |
|---|---|
| `ApiResponse.java` | 统一接口返回格式 `{code, message, data}` |
| `BusinessException.java` | 业务异常，如"手机号已注册""密码错误" |
| `GlobalExceptionHandler.java` | 全局异常拦截，SQL 报错转友好提示 |

### config — 启动初始化
| 文件 | 说明 |
|---|---|
| `DatabaseSchemaInitializer.java` | 启动时自动建表、补字段 |
| `DataInitializer.java` | 初始化管理员账号（不重复创建） |

### controller — 接口入口（前端请求先到这里）
| 文件 | 说明 |
|---|---|
| `AuthController.java` | 登录 → `AuthService`、注册 → `AuthService`、获取当前用户 |
| `StudentExamController.java` | 考试列表 → `ExamService.listAvailable()`、开始考试 → `start()`、交卷 → `submit()`、成绩记录 → `myRecords()` |
| `AdminController.java` | 考试管理 → `ExamService`、题库管理 → `QuestionService`、导入 → `QuestionService`、学生管理 → `UserService` |

### entity — 数据库表对应的 Java 对象
| 类 | 对应表 |
|---|---|
| `User` | `sys_user` |
| `Exam` | `exam` |
| `Question` | `question` |
| `ExamQuestion` | 考试与题目关联表 |
| `ExamRecord` | 学生考试记录 |
| `Message` | `site_message` |
| `QuestionCategory` | `question_category` |

### dto — 前后端传参对象
| 文件 | 用途 |
|---|---|
| `LoginRequest.java` | 登录提交的账号密码 |
| `RegisterRequest.java` | 学生注册信息 |
| `LoginResponse.java` | 登录返回的 token + 用户信息 |
| `ExamSaveRequest.java` | 保存考试时前端传来的数据 |
| `QuestionSaveRequest.java` | 保存题目时前端传来的数据 |
| `SubmitExamRequest.java` | 学生交卷提交的答案 |
| `AutoGenerateConfig.java` | 自动组卷配置（按分类选题规则） |
| `GradeRecordRequest.java` | 管理员阅卷提交的评分 |

### mapper — 数据库操作接口（一般不用改）
`ExamMapper` / `QuestionMapper` / `UserMapper` / `ExamRecordMapper` / `ExamQuestionMapper` / `MessageMapper` / `QuestionCategoryMapper`

### security — 登录鉴权 & 权限控制
| 文件 | 说明 |
|---|---|
| `JwtService.java` | 生成、解析 JWT Token |
| `JwtAuthenticationFilter.java` | 每次请求检查 Token |
| `SecurityConfig.java` | 配置哪些接口需登录、哪些需管理员权限 |
| `SecurityUtils.java` | 获取当前登录用户 |

### service — 核心业务逻辑

#### `AuthService.java`
| 方法 | 说明 |
|---|---|
| `register()` | 学生注册，检查手机号格式、密码长度、是否重复，BCrypt 加密 |
| `login()` | 登录校验，学生账号必须是 11 位手机号，成功后生成 JWT |

> 改"学生账号必须 11 位" → 改 `PHONE_PATTERN` 正则

#### `ExamService.java`
| 方法 | 说明 |
|---|---|
| `listAvailable(userId, registeredAfter)` | 学生可见考试列表（按注册时间过滤 + 补考仅对不及格可见） |
| `start(examId)` | 开始考试，创建考试记录 |
| `submit(examId, request)` | 交卷，后端重新判分 |
| `myRecords()` | 学生查看自己的成绩记录 |
| `adminList()` | 管理端查看所有考试 |
| `saveExam(request)` | 新增或编辑考试 |
| `deleteExam(id)` | 删除考试 |
| `generateMakeupExam(examId)` | 生成补考（复制原卷 + 通知不及格学生） |
| `adminRecords(status)` | 管理端查看所有考试记录 |

> 改判分规则 → 看 `submit()`

#### `QuestionService.java`
| 方法 | 说明 |
|---|---|
| `list()` | 查询题目列表 |
| `save(request)` | 新增或编辑题目 |
| `delete(id)` | 删除题目 |
| `updateCategory(id, category)` | 修改题目分类 |
| `importQuestions(request)` | JSON 批量导入 |
| `importQuestionsFromUrl(request)` | URL 导入 |

> 改题目类型 / 分值默认值 / 导入格式 → 看这里 + `QuestionSaveRequest.java`

#### `UserService.java`
| 方法 | 说明 |
|---|---|
| `students()` | 查询所有学生 |
| `saveStudent(request)` | 编辑姓名、手机号、邮箱、启用状态 |
| `deleteStudent(id)` | 删除学生 |

> 改"禁用后还能登录" → `AuthService.login()` 里的 `enabled` 判断

---

## 前端目录 (`frontend/src/`)

### 页面文件

| 文件 | 说明 |
|---|---|
| `views/LoginView.vue` | 登录页文字、注册表单、提示文案 |
| `views/admin/AdminLayout.vue` | 管理端左侧菜单导航 |
| `views/admin/ExamManage.vue` | 考试管理（增删改 + 自动组卷 + 补考） |
| `views/admin/QuestionBank.vue` | 题库管理（题目列表 + 分类管理） |
| `views/admin/UserManage.vue` | 考生管理 |
| `views/admin/ReviewManage.vue` | 主观题阅卷 |
| `views/student/StudentHome.vue` | 学生考试中心 |
| `views/student/ExamRoom.vue` | 答题页面 |
| `views/student/RecordsView.vue` | 成绩记录 |
| `views/student/RecordDetail.vue` | 成绩详情（答案对比 + 解析） |
| `views/student/MessageCenter.vue` | 站内信 |
| `views/student/StudentLayout.vue` | 学生端左侧菜单 |

### 配置 / 工具

| 文件 | 说明 |
|---|---|
| `api/exam.js` | 所有接口定义 |
| `api/http.js` | Axios 请求拦截、Token 注入、错误提示 |
| `router/index.js` | 路由配置 |
| `stores/auth.js` | Pinia 认证状态管理 |
| `main.js` | Vue 入口 |
| `styles.css` | 全局样式 |

---

## 后端配置 (`application.yml`)

| 配置项 | 说明 |
|---|---|
| `spring.datasource.url` | 数据库连接地址 |
| `spring.datasource.username` | 数据库用户名 |
| `spring.datasource.password` | 数据库密码 |
| `exam.jwt.secret` | JWT 密钥 |
| `exam.jwt.expiration-minutes` | Token 过期时间 |

---

## 快速修改速查

| 想改什么 | 去哪个文件 |
|---|---|
| 登录页文字 / 标题 / 按钮 | `LoginView.vue` |
| 学生账号必须手机号 | `AuthService.java` → `PHONE_PATTERN` |
| 判分规则 | `ExamService.java` → `submit()` |
| 题目默认分值 / 导入格式 | `QuestionService.java` + `QuestionSaveRequest.java` |
| 考试加字段 | `ExamSaveRequest.java` + `Exam.java` + `DatabaseSchemaInitializer.java` |
| 禁用后不能登录 | `AuthService.java` → `login()` 的 `enabled` 判断 |
| 接口地址 | `api/exam.js` |
| 请求拦截 / Token | `api/http.js` |
| 菜单项 | `AdminLayout.vue` / `StudentLayout.vue` |
