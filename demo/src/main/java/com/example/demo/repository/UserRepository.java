package com.example.demo.repository;

import com.example.demo.entity.User;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 继承了JPA的CRUD方法
    // JpaRepository提供了以下方法：
    // findAll()
    // findById(Long id)
    // save(User user)
    // delete(User user)
    // count()

    // 自定义查询方法
    List<User> findByUsername(String username);
}
