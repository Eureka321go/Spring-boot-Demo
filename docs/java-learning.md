# Java 语言知识点（随项目积累）

这里记录在写本项目 `user` 模块时遇到的 Java 语法/API，方便回顾。

## Optional：优雅处理“可能没有值”

`Optional<T>` 是 Java 8 引入的容器类，表示“**可能有值，也可能没有值**”，是对“可能为 null”的显式封装。

本项目 `UserService.findById`：

```java
public Optional<User> findById(Long id) {
    return Optional.ofNullable(store.get(id));
}
```

- Map 里有这个 id → 返回 `Optional[User]`（有值）
- 没有 → 返回 `Optional.empty()`（空）

**为什么用它**：如果直接返回 `User`，查不到时返回 `null`，调用方一旦忘记判空，`.name()` 就会抛 `NullPointerException`（空指针，Java 最常见的 bug）。`Optional` 把“可能没值”写进方法签名，强制调用方处理空的情况。

在 `UserController` 里的消费方式：

```java
return userService.findById(id)
        .map(ResponseEntity::ok)                              // 有值：包成 200 OK
        .orElseGet(() -> ResponseEntity.notFound().build());  // 空：返回 404
```

常用方法：

| 方法 | 作用 |
|---|---|
| `Optional.ofNullable(x)` | x 可能为 null 时用它包装 |
| `Optional.of(x)` | x 保证非 null（为 null 会抛异常） |
| `Optional.empty()` | 显式的“空” |
| `isPresent()` / `isEmpty()` | 判断有没有值 |
| `get()` | 取值（空时抛异常，尽量少用） |
| `map(f)` | 有值就转换，空则保持空 |
| `orElse(默认值)` | 有值返回值，空返回默认值 |
| `orElseGet(供应函数)` | 同上，但默认值延迟计算，更省资源 |

## AtomicLong：线程安全的自增计数器

`AtomicLong` 在 `java.util.concurrent.atomic` 包下，包装了一个 `long`，提供**原子操作**——多线程下也保证操作不被打断、结果正确。

本项目用它生成用户 ID：

```java
private final AtomicLong sequence = new AtomicLong();  // 初始值 0

public User create(String name, String email) {
    long id = sequence.incrementAndGet();  // 原子地 +1 并返回新值：1, 2, 3...
    ...
}
```

**为什么用它**：普通的 `id++` 分“读取 → 加 1 → 写回”三步，多个线程并发时可能读到同一个旧值，导致生成**重复 ID**（竞态条件）。Controller 是单例、请求会并发调用 `create`，`AtomicLong` 底层用 CPU 的 CAS 指令把“读-改-写”合并成不可分割的原子动作，无需加锁就线程安全，性能也更好。

常用方法：

| 方法 | 作用 |
|---|---|
| `incrementAndGet()` | 先 +1，返回新值（相当于 `++i`） |
| `getAndIncrement()` | 返回旧值，再 +1（相当于 `i++`） |
| `get()` | 读取当前值 |
| `addAndGet(n)` | 加 n 并返回新值 |

> 它和 `ConcurrentHashMap`（线程安全的 Map）是配套的，都为了让内存存储在并发请求下不出错。这只是演示用——真实项目里 ID 通常交给数据库自增主键或序列，不用自己维护 `AtomicLong`。

## ConcurrentHashMap：线程安全的 HashMap

`ConcurrentHashMap` 在 `java.util.concurrent` 包下，是**线程安全版本的 `HashMap`**——多个线程同时读写它不会出错。

本项目用它当内存用户表：

```java
private final ConcurrentHashMap<Long, User> store = new ConcurrentHashMap<>();
```

**为什么用它**：Spring 的 Controller/Service 都是单例，Web 请求会**并发**访问同一个 Map。普通 `HashMap` 在多线程同时写入时可能数据错乱、丢数据，甚至（历史上）死循环。`ConcurrentHashMap` 用**分段锁 + CAS** 机制保证并发安全，同时比“给整个 `HashMap` 加 `synchronized` 锁”性能高得多——读操作基本不加锁，写操作只锁很小的范围，多个线程能真正并行。

三种 Map 对比：

| 类型 | 线程安全 | 性能 | 适用场景 |
|---|---|---|---|
| `HashMap` | ❌ 否 | 高 | 单线程，或已在外部保证同步 |
| `Collections.synchronizedMap` | ✅ 是 | 低（整表一把锁） | 并发少、简单场景 |
| `ConcurrentHashMap` | ✅ 是 | 高（分段/CAS） | 高并发读写（推荐） |

常用方法（大多和 `HashMap` 一样）：

| 方法 | 作用 |
|---|---|
| `put(k, v)` | 放入键值对 |
| `get(k)` | 取值，不存在返回 `null` |
| `remove(k)` | 删除并返回旧值，不存在返回 `null` |
| `containsKey(k)` | 是否包含某个 key |
| `values()` / `keySet()` | 所有值 / 所有 key |
| `computeIfAbsent(k, f)` | key 不存在时才计算并放入（原子操作） |

> 注意：`ConcurrentHashMap` 保证**单个操作**（如一次 `put`、一次 `get`）是原子安全的，但“先 `get` 判断再 `put`”这种**组合操作**仍可能有竞态，需要用 `computeIfAbsent`、`putIfAbsent` 等原子方法。它也**不允许** key 或 value 为 `null`。
