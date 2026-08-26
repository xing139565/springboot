export type CourseLesson = {
  id: number
  day: 1 | 2
  eyebrow: string
  title: string
  shortTitle: string
  duration: string
  objective: string
  quiz?: {
    question: string
    options: { id: string; label: string }[]
    answer: string
    explanation: string
  }
}

export const lessons: CourseLesson[] = [
  {
    id: 1,
    day: 1,
    eyebrow: '起点',
    title: '项目是怎么“活过来”的？',
    shortTitle: '启动项目',
    duration: '25 分钟',
    objective: '分清 Maven、Java 和 Spring Boot 在启动过程中的职责。',
    quiz: {
      question: '为什么这个项目不能简单地用 java DemoApplication.java 启动？',
      options: [
        { id: 'a', label: '因为 Java 不能运行任何 .java 文件' },
        { id: 'b', label: '因为还需要准备 Spring Boot 等依赖、资源和完整 classpath' },
        { id: 'c', label: '因为 main 方法只能由 Maven 调用' },
      ],
      answer: 'b',
      explanation: 'Java 可以运行简单的单文件程序，但这个项目引用了 Spring Boot、JPA、MySQL 驱动和其他项目类，需要 Maven 先把它们组织好。',
    },
  },
  {
    id: 2,
    day: 1,
    eyebrow: '主线',
    title: '跟踪一次 GET 请求',
    shortTitle: '请求链路',
    duration: '40 分钟',
    objective: '沿着真实代码走通 Controller → Service → Repository → MySQL。',
    quiz: {
      question: '“价格不能为负数”这样的规则最适合写在哪里？',
      options: [
        { id: 'a', label: 'Controller' },
        { id: 'b', label: 'Service' },
        { id: 'c', label: 'Repository' },
      ],
      answer: 'b',
      explanation: 'Controller 负责接收请求，Repository 负责数据访问，业务规则应该集中在 Service。',
    },
  },
  {
    id: 3,
    day: 1,
    eyebrow: '数据',
    title: 'Entity 与数据库如何对应？',
    shortTitle: '数据与 JPA',
    duration: '45 分钟',
    objective: '看懂注解、主键、字段映射以及 JpaRepository 的自动能力。',
    quiz: {
      question: '哪一个方法名会让 Spring Data JPA 自动统计指定分类下的菜品？',
      options: [
        { id: 'a', label: 'countByCategoryId(Long categoryId)' },
        { id: 'b', label: 'countCategory(Long categoryId)' },
        { id: 'c', label: 'selectCategoryCount(Long categoryId)' },
      ],
      answer: 'a',
      explanation: 'Spring Data JPA 会解析 countBy + 字段名 CategoryId，并自动生成相应查询。',
    },
  },
  {
    id: 4,
    day: 2,
    eyebrow: '业务',
    title: 'Service 与异常怎样保护数据？',
    shortTitle: '业务与异常',
    duration: '50 分钟',
    objective: '理解删除分类前的关联检查，以及异常如何变成 HTTP 响应。',
    quiz: {
      question: 'Service 抛出 CustomException 后，谁负责把它转换成友好的 HTTP 错误？',
      options: [
        { id: 'a', label: 'DataInitializer' },
        { id: 'b', label: 'DishRepository' },
        { id: 'c', label: 'GlobalExceptionHandler' },
      ],
      answer: 'c',
      explanation: '@RestControllerAdvice 会集中捕获控制器链路中的异常，再统一生成状态码和错误 JSON。',
    },
  },
  {
    id: 5,
    day: 2,
    eyebrow: '实战',
    title: '亲手加一条“禁止重名”规则',
    shortTitle: '毕业实战',
    duration: '60 分钟',
    objective: '完成一次真正的 Repository + Service 修改，并编译验证。',
  },
]
