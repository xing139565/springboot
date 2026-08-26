package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import com.example.demo.dto.UserCreateDTO;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.vo.UserVO;

@Service
public class UserService {
    private final UserRepository userRepository;

    UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserVO addUser(UserCreateDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空！");
        }

        if (!userRepository.findByUsername(dto.getUsername()).isEmpty()) {
            throw new IllegalArgumentException("用户名已存在！");
        }

        User user = new User(dto.getUsername(), dto.getEmail());

        User saveUser = userRepository.save(user);

        return new UserVO(saveUser.getId(), saveUser.getUsername(), saveUser.getEmail());
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUser() {
        return userRepository.findAll();
    }

}
