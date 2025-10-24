package com.example.demo.Controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController  // 标识为REST接口控制器（返回JSON）
@RequestMapping("/api/auth")  // 所有接口统一前缀
@CrossOrigin  // 允许跨域请求（前端调用必需）
public class LoginController {

    @Autowired  // 注入UserRepository（自动装配）
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        // 1. 校验参数
        if (user.getUsername() == null || user.getPassword() == null) {
            return ResponseEntity.badRequest().body("用户名和密码不能为空");
        }
        // 2. 检查用户名是否已存在
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("用户名已被注册");
        }
        // 3. 保存用户到数据库
        userRepository.save(user);
        return ResponseEntity.ok("注册成功");
    }

    /**
     * 登录接口
     * 请求体: {"username":"test","password":"123"}
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginUser) {
        // 1. 查询用户
        return userRepository.findByUsername(loginUser.getUsername())
                .map(user -> {
                    // 2. 校验密码
                    if (user.getPassword().equals(loginUser.getPassword())) {
                        // 登录成功：返回用户信息（实际项目返回Token）
                        user.setPassword(null);  // 隐藏密码
                        return ResponseEntity.ok(user);
                    } else {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("密码错误");
                    }
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户名不存在"));
    }

    /**
     * 获取用户信息接口
     */
    @GetMapping("/user")
    public ResponseEntity<?> getUserInfo(@RequestParam String username) {
        return userRepository.findByUsername(username)
                .map(user -> {
                    user.setPassword(null);  // 隐藏密码
                    return ResponseEntity.ok(user);
                })
                .orElse(ResponseEntity.notFound().build());  // 404未找到
    }
}
