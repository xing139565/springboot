package com.example.demo.entity;

import jakarta.persistence.*;

@Entity // 标识该类是一个JPA实体类，映射到数据库中的一张表
@Table(name = "user") // 指定实体类对应的表名，如果不写，默认表名与实体类名相同
public class User {
    @Id // 指定实体类的主键映射到数据库表的主键
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 指定主键的生成策略，这里使用自增长
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "email", nullable = false)
    private String email;

    public User() {
    }

    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

}
