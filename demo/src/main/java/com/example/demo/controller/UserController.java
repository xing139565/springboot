package com.example.demo.controller;

import com.example.demo.dto.UserCreateDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public UserVO addUser(@Valid @RequestBody UserCreateDTO dto) {
        return userService.addUser(dto);
    }

    @PutMapping("/{id}")
    public UserVO updateUser(@PathVariable Long id, @Valid @RequestBody UserCreateDTO dto) {
        return userService.updateUser(id, dto);
    }

    /**
     * GET /api/user/{id} → 根据 ID 查询用户
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        Map<String, Object> response = new HashMap<>();
        response.put("status", 200);
        response.put("message", "删除成功");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }


    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Page<User> getPageUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Page<User> userPage = userService.getPageListUser(page,size);
        return userPage;
    }

    /**
     * 模糊查询姓名
     */
    @GetMapping("/search")
    public List<UserVO> getUserByNameOrEmail(@RequestParam String keyword) {
        return userService.searchUserOrEmail(keyword);
    }

    /**
     * 判断是否有这个用户名
     */
    @GetMapping("/check-username")
    public Map<String, Object> checkUsername(@RequestParam String username) {
        boolean available = userService.isUsernameAvailable(username);
        Map<String, Object> response = new HashMap<>();
        response.put("username", username.trim());
        response.put("available", available);
        return response;
    }


    /**
     * 判断是否有这个email
     */
    @GetMapping("/check-email")
    public Map<String, Object> checkEmail(@RequestParam String email) {
        boolean available = userService.isEmailAvailable(email);
        Map<String, Object> response = new HashMap<>();
        response.put("email", email.trim());
        response.put("available", available);
        return response;
    }



}
