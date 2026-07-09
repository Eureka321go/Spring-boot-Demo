package com.example.demo.user;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

/**
 * 演示用的内存用户存储。生产环境请替换为仓库/数据库实现。
 */
@Service
public class UserService {

    private final ConcurrentHashMap<Long, User> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<User> findAll() {
        return List.copyOf(store.values());
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public User create(String name, String email) {
        long id = sequence.incrementAndGet();
        User user = new User(id, name, email);
        store.put(id, user);
        return user;
    }

    /** 更新指定 ID 的用户；存在则返回更新后的用户，不存在则返回空。 */
    public Optional<User> update(Long id, String name, String email) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        User updated = new User(id, name, email);
        store.put(id, updated);
        return Optional.of(updated);
    }

    /** 删除指定 ID 的用户；删除成功返回 true，不存在返回 false。 */
    public boolean delete(Long id) {
        return store.remove(id) != null;
    }
}
