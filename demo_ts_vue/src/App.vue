<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { lessons } from './data/course'

const STORAGE_KEY = 'java-fastcamp-progress-v1'

type SavedProgress = {
  completed: number[]
  passedQuizzes: number[]
}

const loadProgress = (): SavedProgress => {
  try {
    const value = localStorage.getItem(STORAGE_KEY)
    return value ? JSON.parse(value) : { completed: [], passedQuizzes: [] }
  } catch {
    return { completed: [], passedQuizzes: [] }
  }
}

const saved = loadProgress()
const completed = ref<number[]>(saved.completed)
const passedQuizzes = ref<number[]>(saved.passedQuizzes)
const firstIncomplete = lessons.find((lesson) => !completed.value.includes(lesson.id))?.id ?? 5
const activeLessonId = ref(firstIncomplete)
const selectedAnswers = ref<Record<number, string>>({})
const quizMessages = ref<Record<number, string>>({})
const practicalSteps = ref([false, false, false, false])
const showHelp = ref(false)
const showRoadmap = ref(false)
const toast = ref('')

const activeLesson = computed(() => lessons.find((lesson) => lesson.id === activeLessonId.value) ?? lessons[0])
const progress = computed(() => Math.round((completed.value.length / lessons.length) * 100))
const allComplete = computed(() => completed.value.length === lessons.length)

watch([completed, passedQuizzes], () => {
  localStorage.setItem(STORAGE_KEY, JSON.stringify({
    completed: completed.value,
    passedQuizzes: passedQuizzes.value,
  }))
}, { deep: true })

const statusFor = (id: number) => {
  if (completed.value.includes(id)) return 'done'
  if (id === activeLessonId.value) return 'current'
  if (id === 1 || completed.value.includes(id - 1)) return 'open'
  return 'locked'
}

const openLesson = (id: number) => {
  if (statusFor(id) === 'locked') {
    notify('完成上一关后会自动解锁')
    return
  }
  activeLessonId.value = id
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const answerQuiz = () => {
  const lesson = activeLesson.value
  if (!lesson.quiz) return
  const selected = selectedAnswers.value[lesson.id]
  if (!selected) {
    quizMessages.value[lesson.id] = '先选择一个答案。'
    return
  }
  if (selected === lesson.quiz.answer) {
    quizMessages.value[lesson.id] = `回答正确。${lesson.quiz.explanation}`
    if (!passedQuizzes.value.includes(lesson.id)) passedQuizzes.value.push(lesson.id)
  } else {
    quizMessages.value[lesson.id] = '还不对。回到上面的代码链路再看一遍，然后重试。'
  }
}

const finishLesson = () => {
  const id = activeLessonId.value
  if (id < 5 && !passedQuizzes.value.includes(id)) {
    notify('先通过本关的小测验')
    document.querySelector('.quiz-card')?.scrollIntoView({ behavior: 'smooth', block: 'center' })
    return
  }
  if (id === 5 && practicalSteps.value.some((step) => !step)) {
    notify('完成并勾选全部四个实战步骤')
    return
  }
  if (!completed.value.includes(id)) completed.value.push(id)
  if (id < lessons.length) {
    activeLessonId.value = id + 1
    window.scrollTo({ top: 0, behavior: 'smooth' })
    notify(`第 ${id + 1} 关已解锁`)
  } else {
    notify('恭喜，你已经走通这个项目的核心链路！')
  }
}

const copyText = async (value: string) => {
  try {
    await navigator.clipboard.writeText(value)
    notify('已复制，可以粘贴到 PowerShell')
  } catch {
    notify('复制失败，请手动选择代码')
  }
}

const notify = (message: string) => {
  toast.value = message
  window.setTimeout(() => {
    if (toast.value === message) toast.value = ''
  }, 2400)
}

const resetProgress = () => {
  if (!window.confirm('确定要清空全部学习进度吗？')) return
  completed.value = []
  passedQuizzes.value = []
  selectedAnswers.value = {}
  practicalSteps.value = [false, false, false, false]
  activeLessonId.value = 1
  notify('进度已清空')
}

const commands = {
  start: 'cd D:\\study\\springboot\\demo\n.\\mvnw.cmd spring-boot:run',
  compile: 'cd D:\\study\\springboot\\demo\n.\\mvnw.cmd -DskipTests compile',
}
</script>

<template>
  <div class="academy-shell">
    <aside class="course-sidebar">
      <button class="brand" type="button" @click="openLesson(1)" aria-label="返回第一课">
        <span class="brand-mark">J</span>
        <span><strong>Java 快学营</strong><small>餐厅项目实战课</small></span>
      </button>

      <div class="course-progress">
        <div class="progress-copy"><span>两天冲刺进度</span><strong>{{ completed.length }}/{{ lessons.length }}</strong></div>
        <div class="progress-track"><span :style="{ width: `${progress}%` }"></span></div>
        <small>{{ progress === 0 ? '从第一条请求开始' : progress === 100 ? '核心课程已完成' : `已完成 ${progress}%` }}</small>
      </div>

      <div v-for="day in [1, 2]" :key="day" class="day-group">
        <div class="day-label"><span>DAY {{ day }}</span><i>{{ day === 1 ? '读懂代码' : '业务与实战' }}</i></div>
        <nav class="chapter-nav" :aria-label="`第 ${day} 天课程`">
          <button
            v-for="lesson in lessons.filter((item) => item.day === day)"
            :key="lesson.id"
            class="chapter-link"
            :class="statusFor(lesson.id)"
            type="button"
            @click="openLesson(lesson.id)"
          >
            <span class="chapter-index">0{{ lesson.id }}</span>
            <span class="chapter-copy"><small>{{ lesson.eyebrow }} · {{ lesson.duration }}</small><strong>{{ lesson.shortTitle }}</strong></span>
            <span class="chapter-state" aria-hidden="true">{{ statusFor(lesson.id) === 'done' ? '✓' : statusFor(lesson.id) === 'locked' ? '·' : '→' }}</span>
          </button>
        </nav>
      </div>

      <div class="sidebar-actions">
        <button type="button" @click="showRoadmap = true">查看两天地图</button>
        <button type="button" @click="resetProgress">重置进度</button>
      </div>
    </aside>

    <main class="lesson-stage">
      <header class="topbar">
        <div><span class="live-dot"></span> 基于你的本地餐厅项目</div>
        <div class="topbar-meta"><span>DAY {{ activeLesson.day }}</span><strong>{{ activeLesson.duration }}</strong><button type="button" @click="showHelp = true">排错助手</button></div>
      </header>

      <article class="lesson-content">
        <div class="lesson-kicker"><span>0{{ activeLesson.id }}</span> 第 {{ activeLesson.id }} 关 · {{ activeLesson.eyebrow }}</div>
        <h1>{{ activeLesson.title }}</h1>
        <p class="lesson-lead">本关目标：{{ activeLesson.objective }}</p>

        <template v-if="activeLessonId === 1">
          <section class="concept-flow" aria-label="Spring Boot 启动流程">
            <div class="flow-step active"><span>1</span><small>准备材料</small><strong>Maven</strong></div><i>→</i>
            <div class="flow-step"><span>2</span><small>运行程序</small><strong>Java 17</strong></div><i>→</i>
            <div class="flow-step"><span>3</span><small>组装应用</small><strong>Spring Boot</strong></div><i>→</i>
            <div class="flow-step"><span>4</span><small>开始接客</small><strong>8090 端口</strong></div>
          </section>

          <section class="explain-grid">
            <div><span class="number-tag">01</span><h2><code>.\mvnw.cmd</code></h2><p>项目自带的 Maven 启动器。它读取 <code>pom.xml</code>，准备 Spring Boot、JPA、MySQL 驱动等依赖。</p></div>
            <div><span class="number-tag">02</span><h2><code>spring-boot:run</code></h2><p>运行 Spring Boot Maven 插件：编译源码、放好配置、组装 classpath，最后调用 <code>main()</code>。</p></div>
          </section>

          <section class="command-lab">
            <div class="lab-heading"><div><span>动手实验 01</span><h2>在 PowerShell 中启动后端</h2></div><button class="copy-button" type="button" @click="copyText(commands.start)">复制命令</button></div>
            <pre><code><span class="prompt">PS</span> cd D:\study\springboot\demo
<span class="prompt">PS</span> .\mvnw.cmd spring-boot:run</code></pre>
            <p><strong>成功信号：</strong>终端出现 <code>Started DemoApplication</code>，浏览器访问 <code>http://localhost:8090/api/dishes</code> 能看到 JSON。</p>
          </section>

          <section class="source-card">
            <div class="source-heading"><div><span>第一个源码锚点</span><h2>DemoApplication.java</h2></div><code>src/main/java/com/example/demo</code></div>
            <pre><code>@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}</code></pre>
            <div class="annotation-notes"><p><b>class</b> 是程序的结构模板。</p><p><b>static main</b> 是 Java 入口。</p><p><b>@SpringBootApplication</b> 告诉 Spring 从这里开始扫描和组装应用。</p></div>
          </section>
        </template>

        <template v-else-if="activeLessonId === 2">
          <section class="request-banner"><code>GET /api/dishes</code><span>请求一份完整菜单</span><a href="http://localhost:8090/api/dishes" target="_blank">启动后试一试 ↗</a></section>
          <section class="request-chain">
            <div><span>HTTP</span><strong>浏览器</strong><small>发出请求</small></div><i>→</i>
            <div class="featured"><span>@RestController</span><strong>Controller</strong><small>接单与返回</small></div><i>→</i>
            <div><span>@Service</span><strong>Service</strong><small>处理业务</small></div><i>→</i>
            <div><span>JpaRepository</span><strong>Repository</strong><small>查询数据</small></div><i>→</i>
            <div><span>SQL</span><strong>MySQL</strong><small>保存数据</small></div>
          </section>

          <section class="code-compare">
            <div class="source-card"><div class="source-heading"><div><span>第 1 跳</span><h2>DishController.java</h2></div><code>第 65 行</code></div><pre><code>@GetMapping
public List&lt;Dish&gt; getAllDishes() {
    return dishService.getAllDishes();
}</code></pre><p>接住 <code>GET /api/dishes</code>，然后把工作交给 Service。</p></div>
            <div class="source-card"><div class="source-heading"><div><span>第 2 跳</span><h2>DishService.java</h2></div><code>第 59 行</code></div><pre><code>public List&lt;Dish&gt; getAllDishes() {
    return dishRepository.findAll();
}</code></pre><p>调用 Repository 查询，之后还可以在这里添加过滤、排序等规则。</p></div>
          </section>
          <section class="mental-model"><span>读代码口诀</span><h2>谁调用我？传入什么？返回什么？下一站是谁？失败会怎样？</h2><p>以后遇到任何方法，都先回答这五个问题，不要逐字背代码。</p></section>
        </template>

        <template v-else-if="activeLessonId === 3">
          <section class="entity-board">
            <div class="java-object"><span>Java 对象</span><h2>Dish</h2><ul><li><b>Long</b> id</li><li><b>String</b> name</li><li><b>Double</b> price</li><li><b>Long</b> categoryId</li></ul></div>
            <div class="mapping-arrow"><span>@Entity</span><b>⇄</b><small>JPA 映射</small></div>
            <div class="sql-table"><span>MySQL 表</span><h2>dishes</h2><ul><li><b>BIGINT</b> id</li><li><b>VARCHAR</b> name</li><li><b>DOUBLE</b> price</li><li><b>BIGINT</b> category_id</li></ul></div>
          </section>
          <section class="source-card"><div class="source-heading"><div><span>字段映射</span><h2>Dish.java</h2></div><code>entity 包</code></div><pre><code>@Entity
@Table(name = "dishes")
public class Dish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;
}</code></pre></section>
          <section class="repository-card"><div><span>最省代码的一行</span><h2>继承 JpaRepository，基础 CRUD 自动拥有</h2></div><pre><code>public interface DishRepository
        extends JpaRepository&lt;Dish, Long&gt; {

    int countByCategoryId(Long categoryId);
    List&lt;Dish&gt; findByNameContaining(String name);
}</code></pre><div class="method-chips"><span>findAll()</span><span>findById()</span><span>save()</span><span>deleteById()</span></div></section>
        </template>

        <template v-else-if="activeLessonId === 4">
          <section class="rule-story"><span>真实业务问题</span><h2>一个分类下面还有菜品，能直接删除这个分类吗？</h2><p>不能。否则菜品的 <code>categoryId</code> 会指向不存在的数据。Service 就是阻止这种错误操作的地方。</p></section>
          <section class="source-card emphasis"><div class="source-heading"><div><span>核心业务代码</span><h2>CategoryService.deleteCategory()</h2></div><code>第 34 行</code></div><pre><code>public void deleteCategory(Long id) {
    if (!categoryRepository.existsById(id)) {
        throw new CustomException("要删除的分类不存在！");
    }

    int count = dishRepository.countByCategoryId(id);
    if (count &gt; 0) {
        throw new CustomException("该分类下有菜品！");
    }
    categoryRepository.deleteById(id);
}</code></pre></section>
          <section class="error-flow"><div><b>1</b><span><strong>Service</strong><small>throw CustomException</small></span></div><i>→</i><div><b>2</b><span><strong>异常处理器</strong><small>@RestControllerAdvice</small></span></div><i>→</i><div><b>3</b><span><strong>前端</strong><small>收到 400 + JSON</small></span></div></section>
          <aside class="project-truth"><span>源码真相</span><p>需求文档里还写着分类模块“待开发”，但当前源码已经完成了这条删除保护。学习时以源码为准，文档用来理解需求背景。</p></aside>
        </template>

        <template v-else>
          <section class="mission-card"><span>毕业任务</span><h2>禁止创建重名菜品</h2><p>这个练习很小，却会让你亲手走过 Repository → Service → 异常处理 → Maven 编译的完整链路。</p></section>
          <section class="practice-step"><div class="practice-index">1</div><div><span>DishRepository.java</span><h2>声明一个自动查询方法</h2><pre><code>boolean existsByName(String name);</code></pre></div></section>
          <section class="practice-step"><div class="practice-index">2</div><div><span>DishService.createNewDish()</span><h2>保存之前加入业务判断</h2><pre><code>if (dishRepository.existsByName(dish.getName())) {
    throw new CustomException("菜品名称已存在！");
}</code></pre></div></section>
          <section class="practice-step"><div class="practice-index">3</div><div><span>PowerShell</span><h2>编译，确认代码没有语法错误</h2><pre><code>cd D:\study\springboot\demo
.\mvnw.cmd -DskipTests compile</code></pre><button class="inline-copy" type="button" @click="copyText(commands.compile)">复制编译命令</button></div></section>
          <section class="checklist-card"><div><span>完成清单</span><h2>全部亲手做完再毕业</h2></div><label v-for="(label, index) in ['Repository 方法已添加', 'Service 判断已添加', 'Maven 显示 BUILD SUCCESS', '我能解释请求经过哪几层']" :key="label"><input v-model="practicalSteps[index]" type="checkbox"><span>{{ label }}</span></label></section>
        </template>

        <section v-if="activeLesson.quiz" class="quiz-card" :class="{ passed: passedQuizzes.includes(activeLesson.id) }">
          <span>过关小测</span><h2>{{ activeLesson.quiz.question }}</h2>
          <div class="quiz-options"><label v-for="option in activeLesson.quiz.options" :key="option.id"><input v-model="selectedAnswers[activeLesson.id]" type="radio" :name="`quiz-${activeLesson.id}`" :value="option.id"><span>{{ option.id.toUpperCase() }}</span><p>{{ option.label }}</p></label></div>
          <div class="quiz-footer"><p :class="{ success: passedQuizzes.includes(activeLesson.id) }">{{ quizMessages[activeLesson.id] || '选好答案后提交；答错可以继续尝试。' }}</p><button type="button" @click="answerQuiz">检查答案</button></div>
        </section>

        <section v-if="allComplete && activeLessonId === 5" class="graduation-card"><span>JAVA FAST CAMP · COMPLETED</span><h2>你已经走通餐厅项目的核心链路</h2><p>现在你应该能从启动类出发，解释一次请求如何读取数据库、执行业务规则，以及错误如何返回给前端。</p></section>

        <div class="lesson-actions">
          <button class="secondary-action" type="button" @click="showHelp = true">我遇到了问题</button>
          <button class="primary-action" type="button" @click="finishLesson">{{ activeLessonId === 5 ? (allComplete ? '重新回顾本关' : '完成毕业任务') : '完成本关，继续' }} <span>→</span></button>
        </div>
      </article>
    </main>

    <div v-if="showHelp" class="modal-backdrop" @click.self="showHelp = false">
      <section class="modal-panel"><button class="modal-close" type="button" @click="showHelp = false">×</button><span class="modal-kicker">快速排错</span><h2>启动不成功，先看这四项</h2><ol><li><strong>位置正确吗？</strong><code>pwd</code> 应该显示 <code>D:\study\springboot\demo</code>。</li><li><strong>Java 版本对吗？</strong><code>java -version</code> 应该是 17。</li><li><strong>MySQL 启动了吗？</strong>项目会连接本机 3306 端口，账号和密码默认都是 root。</li><li><strong>8090 被占用吗？</strong>看到 “Port 8090 was already in use” 就先关闭占用它的程序。</li></ol><button class="primary-action" type="button" @click="showHelp = false">明白了，继续学习</button></section>
    </div>

    <div v-if="showRoadmap" class="modal-backdrop" @click.self="showRoadmap = false">
      <section class="modal-panel roadmap-panel"><button class="modal-close" type="button" @click="showRoadmap = false">×</button><span class="modal-kicker">两天冲刺地图</span><h2>先读懂，再动手</h2><div class="roadmap-days"><div><span>DAY 1 · 约 4 小时</span><strong>启动 → 请求 → 数据库</strong><p>完成前三关，能够独立解释 GET 请求的完整流向。</p></div><div><span>DAY 2 · 约 3 小时</span><strong>业务 → 异常 → 实战</strong><p>完成后两关，亲手增加规则并用 Maven 验证。</p></div></div><p class="roadmap-note">不用背完整代码。每关都围绕当前仓库中的真实文件和方法。</p></section>
    </div>

    <transition name="toast"><div v-if="toast" class="toast-message">{{ toast }}</div></transition>
  </div>
</template>
