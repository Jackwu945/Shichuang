package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.LoginDTO;
import com.cherrysigma.practise.dto.RegistrationDTO;
import com.cherrysigma.practise.entity.User;
import com.cherrysigma.practise.service.UserService;
import com.cherrysigma.practise.util.JwtUtil;
import com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ResultVO<User>> register(@Valid @RequestBody RegistrationDTO registrationDTO) {
        User user = userService.register(registrationDTO);
        // Don't return sensitive information like password and salt
        user.setPassword(null);
        user.setSalt(null);
        return ResponseEntity.ok(ResultVO.success(user));
    }
    @GetMapping("/role")
    public ResponseEntity<ResultVO<String>> getUserRole(@RequestHeader("Authorization") String token) {
        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Extract role from token
        String role;
        try {
            role = JwtUtil.getRoleFromToken(token);
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("无效的Token", errors));
        }

        return ResponseEntity.ok(ResultVO.success(role));
    }
@PostMapping("/login")
public ResponseEntity<ResultVO<Map<String, Object>>> login(@Valid @RequestBody LoginDTO loginDTO) {
    String token = userService.login(loginDTO);  // Login successful
    User user = userService.getUserByName(loginDTO.getLoginName());

    // Remove sensitive information
    user.setPassword(null);
    user.setSalt(null);

    // Prepare response data
    Map<String, Object> result = new HashMap<>();
    result.put("token", token);
    result.put("user", user); // User will be serialized to JSON automatically

    return ResponseEntity.ok(ResultVO.success(result));
}

    @GetMapping("/{id}")
    public ResponseEntity<ResultVO<User>> getUserById(@PathVariable("id") Integer id) {
        User user = userService.getUserById(id);
        if (user != null) {
            // Don't return sensitive information
            user.setPassword(null);
            user.setSalt(null);
            return ResponseEntity.ok(ResultVO.success(user));
        } else {
            return ResponseEntity.ok(ResultVO.fail("用户不存在", errors));
        }
    }
    @GetMapping("/my")
    public ResponseEntity<ResultVO<User>> getCurrentUser(@RequestHeader("Authorization") String token) {
        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Extract user ID from token
        Integer userId;
        try {
            userId = JwtUtil.validateToken(token).getUserId();
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("无效的Token", errors));
        }

        User user = userService.getUserById(userId);

        if (user != null) {
            // Don't return sensitive information
            user.setPassword(null);
            user.setSalt(null);
            return ResponseEntity.ok(ResultVO.success(user));
        } else {
            return ResponseEntity.ok(ResultVO.fail("用户不存在", errors));
        }
    }
    @PostMapping("/avatar")
    public ResponseEntity<ResultVO<User>> updateUserAvatar(@RequestHeader("Authorization") String token,String avatarUrl) {
        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Extract user ID from token
        Integer userId;
        try {
            userId = JwtUtil.validateToken(token).getUserId();
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("无效的Token", errors));
        }

        // Update user avatar
        User user = userService.updateUserAvatar(userId, avatarUrl);
        if (user != null) {
            // Don't return sensitive information
            user.setPassword(null);
            user.setSalt(null);
            return ResponseEntity.ok(ResultVO.success(user));
        } else {
            return ResponseEntity.ok(ResultVO.fail("用户不存在或更新失败", errors));
        }
    }
    @PostMapping("/update")
    public ResponseEntity<ResultVO<String>> updateUser(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody User user) {
        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Extract user ID from token
        Integer userId;
        try {
            userId = JwtUtil.validateToken(token).getUserId();
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("无效的Token", errors));
        }

        // Update user information
        userService.updateUser(userId, user);
        return ResponseEntity.ok(ResultVO.success("用户信息更新成功"));
    }

    @PostMapping("/verify/email")
    public ResponseEntity<ResultVO<String>> verifyEmail(
            @RequestParam("userId") Integer userId,
            @RequestParam("code") String code) {
        userService.verifyEmail(userId, code);
        return ResponseEntity.ok(ResultVO.success("邮箱验证成功"));
    }

    @PostMapping("/verify/phone")
    public ResponseEntity<ResultVO<String>> verifyPhone(
            @RequestParam("userId") Integer userId,
            @RequestParam("code") String code) {
        userService.verifyPhone(userId, code);
        return ResponseEntity.ok(ResultVO.success("手机号验证成功"));
    }

    @PostMapping("/verify/identity")
    public ResponseEntity<ResultVO<String>> verifyIdentity(
            @RequestParam("userId") Integer userId,
            @RequestParam("identityCard") String identityCard,
            @RequestParam("name") String name) {
        userService.verifyIdentity(userId, identityCard, name);
        return ResponseEntity.ok(ResultVO.success("身份验证成功"));
    }
    @GetMapping("/info")
    public ResponseEntity<ResultVO<User>> getUserInfo(@RequestHeader("Authorization") String token) {
        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Extract user ID from token
        Integer userId;
        try {
            userId = JwtUtil.validateToken(token).getUserId();
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("无效的Token", errors));
        }

        User user = userService.getUserById(userId);

        if (user != null) {
            // Don't return sensitive information
            user.setPassword(null);
            user.setSalt(null);
            return ResponseEntity.ok(ResultVO.success(user));
        } else {
            return ResponseEntity.ok(ResultVO.fail("用户不存在", errors));
        }
    }
    @PostMapping("/changePassword")
    public ResponseEntity<ResultVO<String>> changePassword(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> request) {
        // Remove "Bearer " prefix if present
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
    
        // Extract user ID from token
        Integer userId;
        try {
            userId = JwtUtil.validateToken(token).getUserId();
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("无效的Token", errors));
        }
    
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        
        userService.changePassword(userId, oldPassword, newPassword);
        return ResponseEntity.ok(ResultVO.success("密码修改成功"));
    }
}