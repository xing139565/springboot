package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.example.demo.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import com.example.demo.dto.UserCreateDTO;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.vo.UserVO;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserVO addUser(UserCreateDTO dto) {
        String username = dto.getUsername();
        String email = dto.getEmail();

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空！");
        }

        username = username.trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在！");
        }

        if(email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("邮箱不能为空");
        }

        User user = new User(username, dto.getEmail());

        User savedUser = userRepository.save(user);

        return new UserVO(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
    }

    public UserVO updateUser(Long id,UserCreateDTO dto) {
        String username = dto.getUsername();
        String email = dto.getEmail();

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        username = username.trim();

        User user = getUserById(id);

        if(userRepository.existsByUsernameAndIdNot(username, id)) {
            throw new IllegalArgumentException("用户名已被其它用户使用");
        }

        if(email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("邮箱不能为空");
        }

        user.setUsername(username);

        user.setEmail(dto.getEmail());

        User savedUser = userRepository.save(user);

        return new UserVO(savedUser.getId(), savedUser.getUsername(), savedUser.getEmail());
    }

    public User getUserById(Long id) {
        Optional<User> queryResult = userRepository.findById(id);

        if (queryResult.isEmpty()) {
            throw new UserNotFoundException("没有该用户，id：" + id);
        }

        return queryResult.get();
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 模糊查询
     */

    public List<UserVO> searchUserOrEmail(String keyword) {
        if (keyword == null ||keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("搜索关键字不能为空");
        }

        keyword = keyword.trim();

        List<User> users = userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword,keyword);

        List<UserVO> result = new ArrayList<UserVO>();

        for(User user : users) {
            UserVO userVO = new UserVO(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail()
            );

            result.add(userVO);
        }

        return result;
    }

    /**
     * 检查用户名是否可用
     */
    public boolean isUsernameAvailable(String username) {
        //检查用户名
        if(username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        //去除前后空格
        username = username.trim();

        //查询数据库中是否存在这个用户名
        boolean exists = userRepository.existsByUsername(username);

        //存在代表不可用，不存在代表可用
        return !exists;
    }

    /**
     * 检查邮箱是否可用
     */
    public boolean isEmailAvailable(String email) {
        if(email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("email不能为空");
        }

        //去除前后空格
        email = email.trim();

        //查询数据库中是否存在这个邮箱
        boolean exists = userRepository.existsByEmail(email);

        //存在代表不可用，不存在代表可用
        return !exists;
    }

}
