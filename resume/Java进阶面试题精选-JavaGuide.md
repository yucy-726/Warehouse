# Java 进阶面试题精选·集合与并发（JavaGuide）

| 项 | 内容 |
|----|------|
| **来源** | [JavaGuide《Java 集合框架常见面试题》](https://javaguide.cn/java/collection/java-collection-questions-01.html) + [《Java 并发常见面试题》](https://javaguide.cn/java/concurrent/java-concurrent-questions-01.html)（2026-11-21 抓取） |
| **定位** | 一面挂人主阵地——基础题库（[Java基础面试题精选-JavaGuide](Java基础面试题精选-JavaGuide.md)）之上的第二梯队，面试追问会从这里挖 |
| **用法** | ⭐ = 高频必背。每题准备**「结论 → 原理 → 三层追问」**，背完对着镜子讲一遍 |

---

## 一、集合框架

### 1.1 概览类

**1. List / Set / Queue / Map 区别？** ⭐
List 有序可重复（数组/链表）；Set 不可重复（哈希/红黑树）；Queue 排队 FIFO（堆/双端队列）；Map 键值对（key 不可重复）。一句话：**顺序找 List、去重找 Set、排队找 Queue、键值找 Map**。

**2. 各集合底层数据结构（背下来）** ⭐⭐
- ArrayList = Object[] 数组；LinkedList = 双向链表
- HashSet = 基于 HashMap；LinkedHashSet = LinkedHashMap；TreeSet = 红黑树
- HashMap = 数组 + 链表 + 红黑树（JDK8）；LinkedHashMap = HashMap + 双向链表；TreeMap = 红黑树
- PriorityQueue = 数组实现的小顶堆；ArrayDeque = 可扩容双向数组

**3. 如何选用集合？**
键值存取用 Map（排序 TreeMap / 不排序 HashMap / 线程安全 ConcurrentHashMap）；单值用 Collection（去重 Set / 顺序 List）。实际开发：**默认 ArrayList + HashMap，几乎不用 LinkedList**（头尾操作外增删也是 O(n)，作者自己都不用）。

**4. 为什么用集合不用数组？**
数组定长、类型单一；集合可变长、支持泛型、内建算法，适配数据量不确定的业务场景。

### 1.2 List 深挖

**5. ArrayList vs LinkedList？** ⭐⭐
| | ArrayList | LinkedList |
|---|---|---|
| 结构 | Object[] 数组 | 双向链表 |
| 随机访问 | O(1)（RandomAccess） | O(n) |
| 头尾增删 | 尾部 O(1)、指定位置 O(n) | 头尾 O(1)、指定位置 O(n) |
| 内存 | 尾部预留空间浪费 | 每节点存前后指针开销 |
| 线程安全 | 都不安全 | 都不安全 |

**6. ArrayList 插入/删除复杂度？** ⭐
尾插/尾删均摊 O(1)；指定位置插删 O(n)（后续元素整体位移）。

**7. ArrayList 扩容机制？** ⭐⭐
无参构造初始容量 10（首次 add 才分配）；扩容为原来的 **1.5 倍**（`newCap = oldCap + (oldCap >> 1)`），底层 `Arrays.copyOf` 复制到新数组。追问「为什么 1.5 不是 2」：权衡空间浪费与扩容频率（2 倍浪费更多）。

**8. fail-fast vs fail-safe？** ⭐
fail-fast：遍历时结构被修改（增删）抛 ConcurrentModificationException，靠 modCount 检测（ArrayList/HashMap）；fail-safe：遍历的是副本/快照，不抛异常（CopyOnWriteArrayList、ConcurrentHashMap）。

**9. ArrayList 能存 null 吗？** 能（一个）；LinkedList 也能；HashMap 的 key/value 都能（key 只能一个 null）。

**10. Comparable vs Comparator？**
Comparable 在类内 `compareTo`（自然排序，java.lang）；Comparator 在类外 `compare`（定制排序，java.util），可多个排序策略共存。

### 1.3 Set / Queue

**11. HashSet / LinkedHashSet / TreeSet 异同？** ⭐
都唯一、都线程不安全。底层：哈希表 / 哈希+链表（FIFO）/ 红黑树（有序）。场景：去重 / 保序去重 / 排序去重。

**12. Queue vs Deque？**
Queue 单端（add/offer、remove/poll、element/peek）；Deque 双端（addFirst/Last 等），可当栈用（push/pop）。

**13. ArrayDeque vs LinkedList（做队列）？**
ArrayDeque 数组+双指针、不存 null、均摊 O(1)、性能更好；LinkedList 支持 null 但每次插入申请新节点更慢。**做队列选 ArrayDeque**。

**14. PriorityQueue？**
二叉堆（小顶堆）实现，插入/删堆顶 O(log n)，非线程安全不存 null，可传 Comparator 定制优先级。常考手撕：Top K、堆排序。

**15. BlockingQueue 与常用实现？** ⭐
阻塞队列 = 满了放不进阻塞、空了取不出阻塞，天然的生产者-消费者容器。
- ArrayBlockingQueue：数组、**有界**、单锁
- LinkedBlockingQueue：链表、默认近似无界、**双锁**（生产消费锁分离）
- PriorityBlockingQueue：优先级、无界；DelayQueue：延迟到期出队；SynchronousQueue：不存储、直接传递

**16. ArrayBlockingQueue vs LinkedBlockingQueue？** ⭐
有界 vs 默认无界（**线程池禁用无界队列的原因**）；单锁 vs 双锁（并发度更高）；预分配数组 vs 动态申请节点。

### 1.4 HashMap 深挖（⭐⭐ 一面最高频，JavaGuide 哈希表专题核心）

**17. HashMap 底层原理（JDK8）？** ⭐⭐
数组 + 链表 + 红黑树。put：hash() 扰动后 & (n-1) 定桶 → 桶空直接放 → 非空比 hash/equals → 链表尾插 → 链长 >8 且数组 ≥64 转红黑树（<64 先扩容）。负载因子 0.75，容量 2 的幂。

**18. 为什么容量是 2 的幂 / hash() 要扰动？** ⭐
2 的幂：`(n-1) & hash` 等价取模且分布均匀、扩容迁移快；扰动（高 16 位 ^ 低 16 位）：混合高位信息减少哈希碰撞。

**19. 为什么线程不安全？怎么替代？** ⭐⭐
并发 put 会数据覆盖 / 扩容时链表成环（JDK7 死循环）→ 多线程用 **ConcurrentHashMap**（JDK8：CAS + synchronized 锁桶头节点）或 Collections.synchronizedMap。

**20. HashMap vs Hashtable？** ⭐
Hashtable 方法级 synchronized（全表锁、慢）、不允许 null、JDK1.0 古董；HashMap 非线程安全、允许一个 null key、JDK1.2。现在一律用 HashMap / ConcurrentHashMap。

---

## 二、并发编程

### 2.1 线程基础

**21. 进程 vs 线程？** ⭐
进程 = 程序的一次执行（资源分配单位）；线程 = 进程内更小的执行单位（CPU 调度单位）。同进程线程**共享堆和方法区**，各自私有程序计数器、虚拟机栈、本地方法栈。线程切换开销远小于进程。

**22. 线程的 6 种状态？** ⭐⭐
NEW → RUNNABLE（含就绪/运行）→ BLOCKED（等锁）/ WAITING（wait/join，等通知）/ TIMED_WAITING（sleep/带超时 wait）→ TERMINATED。**BLOCKED 等 synchronized 锁、WAITING 等 notify——这组区分是追问常客**。

**23. 创建线程的方式？** ⭐
继承 Thread / 实现 Runnable / Callable+FutureTask / 线程池 / CompletableFuture。**底层都归结于 `new Thread().start()`**（start 才真正启动线程；直接调 run() 只是普通方法调用——经典陷阱题）。

**24. start() vs run()？** ⭐⭐
start() 让线程进入就绪态、由 OS 调度后执行 run()；直接调 run() 等于在当前线程同步执行普通方法，**没有多线程**。

**25. sleep() vs wait()？** ⭐⭐⭐（最高频）
① sleep 不释放锁，**wait 释放锁** ② sleep 是 Thread 静态方法，wait 是 Object 方法（必须持锁调用）③ sleep 到时自动醒，wait 需要 notify/notifyAll ④ sleep 用于暂停，wait 用于线程通信。**为什么 wait 在 Object**：等的是「对象的锁」，操作的自然是对象。

**26. 并发 vs 并行？同步 vs 异步？** ⭐
并发 = 同一时间段交替执行；并行 = 同一时刻真正同时（多核）。同步 = 调用不返回、死等结果；异步 = 调用立即返回、结果回调。

**27. 什么是上下文切换？为什么它贵？** ⭐
线程让出 CPU 时保存现场（程序计数器、栈）、加载下一个线程现场的过程。涉及用户态↔内核态切换，频繁切换 → 效率崩。优化：减少线程数、用线程池复用。

**28. 单核 CPU 支持多线程吗？会更快吗？** ⭐
支持（时间片轮转+抢占式调度）。但：CPU 密集型任务单核多线程反而更慢（切换开销）；IO 密集型才有提升（IO 等待期切换给别的线程）。**线程数 = CPU 核数 × (1 + IO/CPU 等待比)**。

**29. 为什么 wait/notify 必须在 synchronized 里？**（追问）
wait 要释放对象锁，前提是你得先持有锁——不在同步块里编译期就报 IllegalMonitorStateException。

### 2.2 线程安全与锁

**30. 什么是线程安全？** ⭐
多线程并发访问同一数据，任何执行顺序下结果都正确一致。反例：i++ 非原子（读-改-写三步）。

**31. synchronized 原理与锁升级？** ⭐⭐
对象头 Mark Word 存锁状态。升级链：**无锁 → 偏向锁（单线程反复进入）→ 轻量级锁（CAS 自旋，竞争轻）→ 重量级锁（OS 互斥量，竞争激烈）**，只升不降。修饰实例方法锁 this、静态方法锁 Class、代码块锁指定对象。

**32. volatile 有什么用？** ⭐⭐
① 保证可见性（写立即刷主存、读从主存取）② 禁止指令重排（DCL 单例必须加）。**不保证原子性**——i++ 仍需锁/AtomicInteger。场景：状态标志、DCL 单例。

**33. synchronized vs ReentrantLock？** ⭐⭐
| | synchronized | ReentrantLock |
|---|---|---|
| 实现 | JVM 内置（monitorenter/exit） | AQS + CAS |
| 灵活性 | 自动加解锁 | 手动 lock/finally unlock、可中断、超时、公平锁 |
| 条件队列 | 一个 | 多个 Condition |

低竞争 synchronized 足够（JVM 优化好）；要高级功能（可中断/超时/公平）用 ReentrantLock。

**34. CAS 是什么？ABA 问题？** ⭐⭐
Compare And Swap（内存值 V、期望值 A、新值 B，V==A 才写 B）——乐观锁思想，原子类的基础。问题：A→B→A 会被误判没变过。解决：AtomicStampedReference（版本号）。

**35. 死锁四条件与排查？** ⭐⭐
互斥、占有且等待、不可剥夺、循环等待。**破坏任一即预防**（常用：按序加锁、超时释放）。排查：`jstack <pid>` 看线程栈（Java 级死锁会直接标出）、JConsole 检测死锁。

### 2.3 线程池（⭐⭐ 面试必问，配合手册 A8）

**36. 线程池七大参数？** ⭐⭐
corePoolSize（核心数）、maximumPoolSize（最大数）、keepAliveTime + unit（空闲回收）、workQueue（阻塞队列）、threadFactory（线程命名）、handler（拒绝策略）。

**37. 执行流程？** ⭐⭐
任务来 → 核心线程没满就开新线程 → 满了进队列 → 队列满开非核心线程到 max → 还满触发拒绝策略。

**38. 四种拒绝策略？** ⭐
AbortPolicy（抛异常，默认）、CallerRunsPolicy（调用者线程跑，降速不丢）、DiscardPolicy（静默丢弃）、DiscardOldestPolicy（丢最老）。核心业务选 CallerRuns。

**39. 为什么不用 Executors 创建？** ⭐⭐
newFixedThreadPool/newCachedThreadPool 用无界队列或 Integer.MAX_VALUE 线程数 → 任务堆积 OOM。**阿里规约：手动 ThreadPoolExecutor 显式指定有界队列**。线程数经验值：CPU 密集 N+1，IO 密集 2N。

**40. ThreadLocal 原理与坑？** ⭐
每个线程一个 ThreadLocalMap（key 是弱引用的 ThreadLocal、value 是值）。**坑**：线程池复用导致 value 泄漏/脏读 → 用完必须 `remove()`。场景：存用户上下文、数据库连接。

---

## 三、怎么用这份题库（重要）

1. **三层追问法**：每题不止背答案——自问「为什么这么设计 / 反过来会怎样 / 项目里哪用到了」。例：答完「线程池 7 参数」要能接「你的参数怎么定的」（答：IO 密集 2N + 有界队列 + CallerRuns，理由是…）
2. **答案要能挂到项目上**：synchronized → 库存条件更新为什么不用 JVM 锁；ThreadLocal → 存登录用户；fail-safe → 我的单测隔离思路。**面试官爱听「我为什么选它」，不爱听背诵**。
3. **诚实边界**：没用过的技术（比如 AQS）答「了解原理、项目里没用到」比硬编安全。
4. **复盘闭环**：面试被问倒的题 → 加进本文件 → 72 小时内消灭 → 下一场面试检验。

⚠️ 最后再泼一盆冷水：**Redis / MQ / 微服务的挂，八股救不了**（那要靠「项目加 Redis/MQ」的实操）。这份题库解决的是集合/并发/Spring 追问层的挂。把你面试里**实际被问倒的题**发我，我按题出答案放进本文件——这才叫复盘。
