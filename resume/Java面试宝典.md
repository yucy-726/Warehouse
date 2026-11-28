# Java 面试宝典 · 五大模块（JVM / Spring / 高并发 / Redis / MySQL）

| 项 | 内容 |
|----|------|
| **定位** | 生产级八股主战场——基础题库（[Java基础](Java基础面试题精选-JavaGuide.md)）和[进阶·集合并发](Java进阶面试题精选-JavaGuide.md)之后的第三梯队，**也是你面试挂掉的重灾区** |
| **来源** | JavaGuide 体系 + 南威真题库（docs/knowledge-base）+ 通用高频题 |
| **标记** | ⭐⭐⭐ 必背到脱口而出；⭐⭐ 高频；⭐ 加分 |
| **杀手锏** | 每模块末尾的「**夺命连环问**」——面试官就是这样一层层往下挖的，练到链条打不断 |

---

## 模块一：JVM 夺命连环问

**1. JVM 内存结构？** ⭐⭐⭐
线程私有：程序计数器（记录执行位置）、虚拟机栈（栈帧：局部变量表/操作数栈）、本地方法栈。线程共享：**堆**（对象实例，GC 主战场，分新生代 Eden/S0/S1 + 老年代）、**方法区/元空间**（类信息、常量、静态变量，JDK8 后在本地内存）。

**2. 堆和栈的区别？** ⭐⭐⭐
堆存对象（线程共享、GC 管理、OOM）；栈存栈帧/局部变量（线程私有、自动压栈弹栈、StackOverflowError）。分配速度栈快堆慢。

**3. 对象创建过程？** ⭐
类加载检查 → 分配内存（指针碰撞/空闲列表）→ 初始化零值 → 设置对象头（Mark Word/类型指针）→ 执行构造方法。

**4. 怎么判定垃圾？四种引用？** ⭐⭐
引用计数（有循环引用缺陷）vs **可达性分析**（GC Roots：虚拟机栈引用、静态变量、常量、本地方法栈）。四种引用：强（不回收）、软（内存不足才回收）、弱（下次必回收）、虚（跟踪回收状态）。

**5. GC 算法？** ⭐⭐⭐
标记-清除（碎片）→ 标记-整理（老年代）→ 复制（新生代，Eden→Survivor）→ 分代收集（新生代复制 + 老年代整理）。

**6. 垃圾收集器怎么选？** ⭐⭐
CMS（低停顿但碎片）、**G1**（Region 化、可预测停顿，JDK9 后默认）、ZGC（超低停顿）。背 G1：化整为零 Region、优先回收垃圾最多的 Region（Garbage First）、Mixed GC。

**7. 双亲委派是什么？为什么？** ⭐⭐⭐
类加载请求先委托父加载器（启动→扩展→应用→自定义），父加载不了才自己加载。**目的：防止核心类被篡改（java.lang.String 不会被自定义同名类顶替）**。打破：SPI（JDBC）、热部署、Tomcat 类隔离。

**8. 类加载过程？** ⭐
加载（字节码→方法区）→ 验证 → 准备（静态变量零值）→ 解析（符号引用→直接引用）→ 初始化（执行 clinit）。

**9. OOM 怎么排查？** ⭐⭐⭐
① 启动加 `-XX:+HeapDumpOnOutOfMemoryError` 自动留 dump ② `jmap -histo` 看大对象、`jstat -gc` 看回收趋势 ③ MAT / VisualVM 分析 dump 找泄漏点（大集合、ThreadLocal、静态 Map）。

**10. CPU 飙高怎么排查？** ⭐⭐⭐
`top` 找到高 CPU 的 Java 进程 → `top -Hp <pid>` 找线程 → 线程 ID 转十六进制 → `jstack <pid>` 搜该线程栈 → 定位死循环/频繁 GC。GC 频繁看 `jstat -gcutil`。

**11. 常用调优参数？** ⭐⭐
`-Xms`/`-Xmx`（堆大小，设成一样防扩容抖动）、`-Xmn`（新生代）、`-XX:MetaspaceSize`、`-XX:+UseG1GC`、`-XX:MaxGCPauseMillis`。

**12. 直接内存和 NIO 了解吗？** ⭐
堆外内存（NIO DirectByteBuffer），减少堆↔内核拷贝（零拷贝），不受 Xmx 管但受物理内存限制，泄漏难查（NMT 工具）。

### 🔗 夺命连环问 A（内存→GC→排查）
> Q：堆里分什么区？→ 追：对象什么时候进老年代？（年龄 15/动态年龄判定/大对象直接进）→ 追：Full GC 频繁怎么查？（jstat 看比例→jmap dump→MAT 找大对象）→ 追：你排查过真实案例吗？（答：项目里遇过 X，工具 Y 定位到 Z——没有就诚实说「有工具链认知，实践少」）

---

## 模块二：Spring 灵魂八股

**1. IoC 是什么？好处？** ⭐⭐⭐
控制反转：对象的创建/依赖交给容器管理。好处：解耦（依赖接口不依赖实现）、统一生命周期、便于测试（注入 mock）。

**2. AOP 底层原理？** ⭐⭐⭐
动态代理：**目标类有接口 → JDK 动态代理**（Proxy + InvocationHandler）；**无接口 → CGLIB**（生成子类，ASM 字节码）。Spring Boot 默认 CGLIB（proxyTargetClass=true）。事务、日志、权限都是 AOP 织入。

**3. Bean 生命周期？** ⭐⭐⭐
实例化（构造器）→ 属性填充（populateBean，循环依赖在此解决）→ Aware 回调 → BeanPostProcessor 前置 → @PostConstruct/init → **BeanPostProcessor 后置（AOP 代理在此生成）** → 使用 → @PreDestroy 销毁。

**4. 循环依赖怎么解决？为什么三级缓存？** ⭐⭐⭐
三级缓存：singletonObjects（成品）→ earlySingletonObjects（半成品）→ singletonFactories（对象工厂）。A 先实例化进三级缓存 → 注入 B → B 注入 A 时从三级缓存拿早期引用。**为什么三级不是二级**：需要 AOP 时提前生成代理（ObjectFactory 延迟决定是否代理）。原型 Bean / 构造器注入的循环依赖解决不了。

**5. @Transactional 失效场景？** ⭐⭐⭐
① 同类 this 自调用（没走代理）② 方法非 public ③ 异常被 try-catch 吞掉没抛出 ④ 抛 checked 异常没配 rollbackFor ⑤ 引擎不支持事务（MyISAM）。修复：自调用注入自身代理 / AopContext.currentProxy()。

**6. 事务传播行为？** ⭐⭐
REQUIRED（默认，加入当前）、REQUIRES_NEW（挂起当前开新事务，记日志常用）、NESTED（保存点回滚）。背前两个即可。

**7. Spring Boot 自动配置原理？** ⭐⭐⭐
@SpringBootApplication = @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan。@EnableAutoConfiguration 通过 `AutoConfiguration.imports`（旧 spring.factories）加载配置类 → 条件注解（@ConditionalOnClass / @ConditionalOnMissingBean）决定是否生效。**约定优于配置**。

**8. MVC 请求流程？** ⭐⭐
DispatcherServlet → HandlerMapping 找到 Handler → HandlerAdapter 调用 Controller → Service（事务）→ Mapper → 返回值经 HttpMessageConverter（Jackson）转 JSON → 响应。

**9. @Autowired vs @Resource？** ⭐⭐
@Autowired（Spring，默认按类型注入，配合 @Qualifier 按名）；@Resource（JSR-250，默认按名称）。构造器注入是官方推荐（可 final、便于测试）。

**10. BeanFactory vs ApplicationContext？** ⭐
BeanFactory 懒加载的基础容器；ApplicationContext（启动即全量初始化、AOP/事件/国际化），日常都用后者。

**11. Spring 用了哪些设计模式？** ⭐⭐
工厂（BeanFactory）、单例（默认 scope）、代理（AOP）、模板方法（JdbcTemplate）、观察者（事件）、适配器（HandlerAdapter）。

**12. 三级缓存和 AOP 的关系？（连环考点）** ⭐⭐
普通对象只用二级缓存就够；**有 AOP 时**需要在属性填充阶段就拿到代理对象 → 第三级 ObjectFactory 延迟生成代理，保证注入的是代理而非原始对象。

### 🔗 夺命连环问 B（启动→生命周期→AOP）
> Q：Spring 启动流程？→ 追：Bean 生命周期说细点 → 追：AOP 代理在生命周期哪一步生成？（postProcessAfterInitialization）→ 追：那 @Transactional 的事务切面怎么织进去的？（AOP + 事务拦截器 TransactionInterceptor，本质是代理调用）→ 追：自调用为什么失效？（this 不走代理，五个失效场景甩出来）

---

## 模块三：高并发必考场景

**1. 库存超卖怎么防？** ⭐⭐⭐
① **SQL 条件更新**（`UPDATE ... SET qty=qty-? WHERE qty>=?`，行锁串行化，受影响行数判成败——**你项目的真实方案**）② 乐观锁 version ③ Redis 预扣 + 异步落库。主动对比 JVM 锁只限单机。

**2. 限流算法有哪些？** ⭐⭐⭐
计数器（临界突刺）、滑动窗口（细粒度）、漏桶（恒速流出）、**令牌桶**（允许突发，最常用）。实现：网关层 / Redis + Lua / Sentinel。

**3. 秒杀系统怎么设计？** ⭐⭐⭐
全链路背下来：**前端限流（按钮置灰/验证码）→ 网关限流 → Redis 预扣库存（原子 DECR）→ MQ 异步削峰 → 消费端幂等落库（条件扣减+唯一索引）→ 库存兜底对账**。每层说清「防什么」。

**4. RocketMQ 削峰的完整代码流程？** ⭐⭐⭐（南威真题）
① Controller 校验+前置限流，库存不足快速失败 ② `rocketMQTemplate.asyncSend` 发消息（带幂等号）③ `@RocketMQMessageListener` 消费：Redis SETNX/唯一键幂等 → @Transactional 内扣库存+生成订单 → 手动 ACK ④ 失败重试队列 → 死信队列 → 定时对账补偿。**四要素：限流前置、幂等、事务边界、失败兜底**。

**5. 为什么 MQ 要放在应用内存队列前面？** ⭐⭐⭐（南威真题）
内存队列无限堆积会 OOM；MQ 有磁盘持久化+堆积能力，天然背压。结构：**网关限流（保护 MQ）→ MQ → 消费者按能力消费**。判断扩容还是限流看 consumer lag、生产/消费 TPS 差。

**6. 负载均衡用 Nginx 还是 Gateway？** ⭐⭐⭐（南威真题）
不是二选一：**Nginx 边缘层**（四层/七层转发、静态资源、抗高 QPS，upstream + 轮询/加权/ip_hash）；**Gateway 应用层**（动态路由、鉴权、限流、lb:// 走注册中心）。链路：客户端 → Nginx → Gateway → 服务。选型理由要能讲。

**7. 接口幂等怎么做？** ⭐⭐⭐
唯一索引/唯一幂等号（下单号）、Token 机制（先取 token 再提交，Redis 校验删除）、状态机（只允许合法单向流转）、乐观锁。**支付/下单类接口必做**。

**8. 分布式锁怎么实现？坑？** ⭐⭐
Redis：`SET key uuid NX EX` + Lua 释放（比对 uuid 防误删）→ Redisson 看门狗自动续期。坑：锁过期业务没完（看门狗）、误删他人锁（uuid+Lua）、Redlock 争议（AP 下主从切换丢锁）。ZK 方案：临时顺序节点（可靠但性能低）。

**9. 线程池参数怎么定？** ⭐⭐⭐
七参数（core/max/keepAlive/unit/queue/factory/handler）；CPU 密集 N+1、IO 密集 2N；**有界队列 + 自定义线程名**；核心业务 CallerRunsPolicy。禁止 Executors（无界队列 OOM）。

**10. MQ 消息丢失/重复/顺序怎么处理？** ⭐⭐⭐
丢失：生产 confirm + broker 持久化 + 消费手动 ACK；重复：消费端幂等（唯一键/SETNX）；顺序：单队列单消费者 + 业务键 sharding（同一订单进同一队列）。

**11. 熔断/降级/限流的区别？** ⭐⭐
限流（进不来）、熔断（下游故障快速失败防雪崩）、降级（返回兜底数据保核心）。Sentinel/Hystrix 按错误率熔断。

**12. 分布式 ID 生成方案？** ⭐
雪花算法（时间戳+机器 ID+序列号，时钟回拨问题）、号段模式（美团 Leaf）、Redis 自增、UUID（无序不推荐做主键）。

### 🔗 夺命连环问 C（秒杀全链）
> Q：秒杀怎么设计？→ 追：Redis 预扣之后挂了怎么办？（对账补偿/回滚超时订单）→ 追：MQ 消息丢了呢？（三段确认）→ 追：重复消费呢？（幂等）→ 追：为什么不在 JVM 里扣？（多实例不共享 + 重启丢数据）→ 追：那直接 DB 扣不行吗？（热点行锁扛不住，预扣削峰才是目的）

---

## 模块四：Redis 深度陷阱

**1. Redis 为什么快？** ⭐⭐⭐
纯内存 + 单线程避免上下文切换/锁竞争 + IO 多路复用（epoll）+ 高效数据结构（SDS、跳表、压缩列表）。（6.0 后网络 IO 多线程，命令执行仍单线程。）

**2. 数据结构与使用场景？** ⭐⭐⭐
String（缓存/计数器 INCR）、Hash（对象字段）、List（队列/最新 N 条）、Set（去重/交集差集）、ZSet（排行榜/延时队列）、Bitmap（签到）、HyperLogLog（UV 去重）、Stream（轻量消息队列）。

**3. 缓存雪崩 / 击穿 / 穿透？** ⭐⭐⭐（必背三连）
- **雪崩**：大量 key 同时过期/Redis 宕机 → 过期时间加随机值、集群高可用、限流降级
- **击穿**：热点 key 过期瞬间并发打 DB → 互斥锁（SETNX）、逻辑过期、不过期
- **穿透**：查不存在的数据（缓存永空）→ 布隆过滤器、缓存空值、参数校验

**4. 持久化 RDB vs AOF？** ⭐⭐⭐
RDB：定时快照，恢复快、可能丢几分钟数据；AOF：追加写命令（everysec 丢 1 秒、文件大）；**混合持久化**（aof-use-rdb-preamble，RDB 头 + AOF 尾）兼顾速度与安全。

**5. Redis 挂了怎么恢复？** ⭐⭐⭐
单机：重启加载 RDB/AOF。生产：**主从 + 哨兵**（自动故障转移）或 **Cluster**（分片+副本）。业务侧必须做**缓存降级**：回源 DB + 限流保护 DB，防击穿雪崩连锁。

**6. 缓存和数据库一致性怎么保证？** ⭐⭐⭐
**先更新 DB，再删缓存**（Cache Aside）；强一致难（双写不原子）→ 延迟双删 / Canal 订阅 binlog 异步刷缓存。追问「为什么删缓存不更新缓存」：避免并发写导致旧值覆盖。

**7. 分布式锁的坑？** ⭐⭐
见模块三第 8 题。补充：Redis 主从切换丢锁（Redlock 争点）、业务执行超时（看门狗续期）、不可重入（Redisson 解决）。

**8. 大 key / 热 key 问题？** ⭐⭐
大 key：删除/传输阻塞（用 UNLINK 异步删、拆分）；热 key：单节点打满（本地缓存、key 打散、读写分离）。

**9. Redis 集群原理？** ⭐⭐
16384 个 slot 分配到节点，`CRC16(key) % 16384` 定位 slot；MOVED 重定向（slot 迁移完成）、ASK（迁移中）。节点间 Gossip 协议通信。

**10. 内存淘汰策略？** ⭐
内存满时：noeviction（默认不淘汰报错）、allkeys-lru（通用缓存推荐）、volatile-lru、allkeys-random 等 8 种。缓存用 allkeys-lru。

**11. Redis 事务和 Lua？** ⭐⭐
MULTI/EXEC 事务**不支持回滚**（命令错误照常执行其他）、不保证原子隔离；**Lua 脚本**才是原子执行的正确姿势（秒杀扣减、解锁脚本都用它）。

**12. 单线程为什么不用多线程？（连环点）** ⭐⭐
瓶颈在网络 IO 不在 CPU；多线程带来锁/切换复杂度不值得。6.0 把网络读写拆多线程、命令执行仍单线程保原子性。

### 🔗 夺命连环问 D（Redis 三连）
> Q：项目里 Redis 做了什么？→ 追：缓存和数据库怎么保持一致？（Cache Aside + 为什么删不更新）→ 追：Redis 挂了业务怎么办？（降级回源 + 限流 + 哨兵切换）→ 追：那缓存击穿呢？（互斥锁/逻辑过期）→ 追：用的什么持久化？（混合）——**这条链就是你 Redis 问题的死亡路径，五环全背下来**

---

## 模块五：MySQL 必考题库

**1. 为什么用 B+ 树不用 B 树/哈希/红黑树？** ⭐⭐⭐
B+ 树非叶节点只存键 → 单页存更多索引 → 树更矮 → IO 更少；叶子链表相连 → **范围查询快**；哈希不支持范围；红黑树树高太高（磁盘 IO 多）。

**2. 聚簇索引 / 二级索引 / 回表 / 覆盖索引？** ⭐⭐⭐
聚簇索引：叶子存整行（主键）；二级索引：叶子存主键值 → 查整行要**回表**；**覆盖索引**：查询列全在索引里，免回表（explain 的 Using index）。

**3. 最左前缀原则 & 索引失效？** ⭐⭐⭐
联合索引 (a,b,c) 命中 a / a,b / a,b,c，跳过 a 失效。失效：左模糊 `like '%x'`、对索引列用函数/运算、隐式类型转换（varchar 列传数字）、范围条件后的列、or 连接非索引列。

**4. explain 怎么看？** ⭐⭐⭐
盯三样：**type**（至少 ref/range，ALL 全表扫要命）、**key**（实际用的索引）、**rows**（扫描行数）。Extra：Using index（覆盖索引）、Using filesort（排序没走索引，要优化）。

**5. 事务 ACID 与隔离级别？** ⭐⭐⭐
ACID：原子/一致/隔离/持久。隔离级别：读未提交（脏读）→ 读已提交（不可重复读）→ **可重复读（MySQL 默认，幻读靠间隙锁缓解）** → 串行化。三类读问题要能举例。

**6. MVCC 原理？** ⭐⭐⭐
每行隐含 trx_id + roll_pointer，版本链挂 undo log；读操作用 **ReadView**（活跃事务列表）判断可见性 → 实现非锁定读。RC 每次读生成新 ReadView，RR 只在事务首次读生成。

**7. MySQL 锁有哪些？** ⭐⭐⭐
行锁/表锁/间隙锁（防幻读，RR 下 Next-Key Lock）/意向锁。InnoDB 行锁**加在索引上**——不走索引则升级表锁（经典追问）。死锁：`SHOW ENGINE INNODB STATUS` 看死锁日志，按序加锁预防。

**8. 深分页怎么优化？** ⭐⭐⭐
`LIMIT 100000,10` 慢在扫前 100 万行丢弃。方案：**延迟关联**（子查询先走覆盖索引拿 id 再回表）、**游标分页**（`WHERE id > lastId`，不支持跳页）、业务禁深页、ES 承接搜索。

**9. redo / undo / binlog 区别？** ⭐⭐
redo log（InnoDB，物理日志，崩溃恢复保持久性，循环写）；undo log（回滚 + MVCC 版本链）；binlog（Server 层，逻辑日志，主从复制 + 数据恢复，追加写）。

**10. 主从复制原理？** ⭐⭐
主库写 binlog → 从库 IO 线程拉取写 relay log → SQL 线程重放。异步有**主从延迟**（读旧数据）→ 半同步、强制走主库（关键读写同连接）。

**11. 慢 SQL 优化步骤？** ⭐⭐⭐
① 开慢日志定位 ② explain 看 type/key/rows/filesort ③ 优化：加/改索引（覆盖索引）、改写 SQL（避免 SELECT *、子查询改 JOIN）、拆大事务 ④ 架构：缓存/读写分离/分库分表。

**12. 分库分表？** ⭐⭐
垂直（按业务拆库拆表）、水平（按分片键拆，如 user_id hash）。难点：跨分片查询/分页/全局 ID/分布式事务。中间件 ShardingSphere。

### 🔗 夺命连环问 E（慢 SQL 链）
> Q：一条 SQL 变慢怎么查？→ 追：explain 的 type 有哪些？（system>const>eq_ref>ref>range>index>ALL）→ 追：索引为什么失效？（四种）→ 追：建了索引还不走？（回表代价大、优化器选错、区分度低）→ 追：那只能分库分表了吗？（先缓存/读写分离，最后才是拆）

---

## 附：20 天刷法（按你面试失败的优先级）

| 优先级 | 模块 | 理由 | 时间 |
|--------|------|------|------|
| **P0** | 模块三 高并发场景 + 模块四 Redis | 你面试挂的直接重灾区，南威真题全在这 | 6 天 |
| **P0** | 五条「夺命连环问」 | 面试的真正杀招，练到链条打不断 | 贯穿每天 |
| P1 | 模块五 MySQL | 开发岗必问，你有基础只需深挖 | 5 天 |
| P1 | 模块二 Spring | 一面常规深挖区 | 5 天 |
| P2 | 模块一 JVM | 高频但可半答，「了解+排查工具链」即可保底 | 4 天 |

**使用规则**：① 每题先背结论，再背「为什么」② 每条连环问至少完整走 3 遍 ③ 答不出的题抄进手机备忘录，碎片时间过 ④ 最后关头只看 ⭐⭐⭐ 和连环问。
