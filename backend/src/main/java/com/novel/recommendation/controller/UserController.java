package com.novel.recommendation.controller;

import com.novel.recommendation.entity.User;
import com.novel.recommendation.security.JwtUtils;
import com.novel.recommendation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.File;
import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    private Boolean checkAdminPermission(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.substring(7);
        if (!jwtUtils.validateJwtToken(token)) {
            return false;
        }
        return jwtUtils.getIsAdminFromJwtToken(token);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                                  @RequestParam(defaultValue = "0") int page, 
                                                  @RequestParam(defaultValue = "10") int size) {
        if (!checkAdminPermission(authHeader)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        List<User> users = userService.getAllUsers(page, size);
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user != null) {
            return new ResponseEntity<>(user, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUsername(username);
        if (user != null) {
            return new ResponseEntity<>(user, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        if (user != null) {
            return new ResponseEntity<>(user, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User savedUser = userService.saveUser(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                           @PathVariable Long id, 
                                           @RequestBody Map<String, Object> updateData) {
        if (!checkAdminPermission(authHeader)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        User existingUser = userService.getUserById(id);
        if (existingUser != null) {
            if (updateData.containsKey("username")) {
                existingUser.setUsername((String) updateData.get("username"));
            }
            if (updateData.containsKey("nickname")) {
                existingUser.setNickname((String) updateData.get("nickname"));
            }
            if (updateData.containsKey("email")) {
                existingUser.setEmail((String) updateData.get("email"));
            }
            if (updateData.containsKey("avatarUrl")) {
                existingUser.setAvatarUrl((String) updateData.get("avatarUrl"));
            }
            if (updateData.containsKey("isAdmin")) {
                existingUser.setIsAdmin((Boolean) updateData.get("isAdmin"));
            }
            
            User updatedUser = userService.saveUser(existingUser);
            return new ResponseEntity<>(updatedUser, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/exists/username/{username}")
    public ResponseEntity<Boolean> existsByUsername(@PathVariable String username) {
        boolean exists = userService.existsByUsername(username);
        return new ResponseEntity<>(exists, HttpStatus.OK);
    }

    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Boolean> existsByEmail(@PathVariable String email) {
        boolean exists = userService.existsByEmail(email);
        return new ResponseEntity<>(exists, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                          @PathVariable Long id) {
        if (!checkAdminPermission(authHeader)) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        User existingUser = userService.getUserById(id);
        if (existingUser != null) {
            userService.deleteUser(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping("/{id}/avatar")
    public ResponseEntity<User> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        User existingUser = userService.getUserById(id);
        if (existingUser != null) {
            try {
                String avatarDir = "D:/作业/毕设/项目/avatars/";
                System.out.println("头像保存目录: " + avatarDir);
                
                File directory = new File(avatarDir);
                if (!directory.exists()) {
                    boolean created = directory.mkdirs();
                    System.out.println("创建目录结果: " + created);
                }
                
                String fileName = "avatar_" + id + ".jpg";
                File avatarFile = new File(avatarDir + fileName);
                
                System.out.println("头像保存路径: " + avatarFile.getAbsolutePath());
                
                file.transferTo(avatarFile);
                System.out.println("文件保存成功，大小: " + avatarFile.length() + " bytes");
                
                String avatarUrl = "/avatars/" + fileName;
                existingUser.setAvatarUrl(avatarUrl);
                System.out.println("更新后的头像URL: " + avatarUrl);
                
                User updatedUser = userService.saveUser(existingUser);
                System.out.println("用户信息更新成功: " + updatedUser.getUsername());
                return new ResponseEntity<>(updatedUser, HttpStatus.OK);
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("头像上传失败: " + e.getMessage());
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } else {
            System.out.println("用户不存在: " + id);
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
