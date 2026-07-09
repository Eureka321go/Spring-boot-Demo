package com.example.demo.user;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** GET /users：返回全部用户。 */
    @GetMapping
    public List<User> list() {
        return userService.findAll();
    }

    /** GET /users/{id}：返回指定 ID 的用户，不存在则返回 404。 */
    @GetMapping("/{id}")
    public ResponseEntity<User> get(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok) //有值就转换，空则保持空
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** POST /users：创建用户，返回 201 及 Location 响应头。 */
    @PostMapping
    public ResponseEntity<User> create(@RequestBody CreateUserRequest request) {
        User created = userService.create(request.name(), request.email());
        URI location = URI.create("/users/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    /** PUT /users/{id}：更新指定 ID 的用户，不存在则返回 404。 */
    @PutMapping("/{id}")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody CreateUserRequest request) {
        return userService.update(id, request.name(), request.email())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** DELETE /users/{id}：删除指定 ID 的用户，成功返回 204，不存在返回 404。 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (userService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /** POST/PUT /users 的请求体。 */
    public record CreateUserRequest(String name, String email) {
    }
}