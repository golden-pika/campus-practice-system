package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.common.Result;
import com.hnkj.campuspracticesystem.entity.User;
import com.hnkj.campuspracticesystem.entity.UserVO;
import com.hnkj.campuspracticesystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 处理所有与用户相关的 HTTP 请求
 */
@RestController
@RequestMapping("/user") // 基础路径：/user
@CrossOrigin(origins = "*") // 允许跨域请求（开发阶段方便前端调用）
@Tag(name = "用户管理", description = "用户相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 1. 查询所有用户
     * GET /user/list
     */
    @GetMapping("/list")
    public Result<List<User>> list() {
        List<User> users = userService.list();
        return Result.ok(users);
    }

    /**
     * 2. 根据 ID 查询单个用户
     * GET /user/{id}
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Integer id) {
        User user = userService.getById(id);
        if (user != null) {
            return Result.ok(user);
        } else {
            return Result.fail("未找到该用户");
        }
    }

    /**
     * 3. 新增用户
     * POST /user
     * Body: { "username": "...", "password": "...", ... }
     */
    @PostMapping
    public Result<String> add(@RequestBody User user) {
        boolean success = userService.save(user);
        if (success) {
            return Result.ok("用户添加成功");
        } else {
            return Result.fail("用户添加失败");
        }
    }

    /**
     * 4. 修改用户
     * PUT /user
     * Body: { "id": 1, "username": "...", ... }
     */
    @PutMapping
    public Result<String> update(@RequestBody User user) {
        boolean success = userService.updateById(user);
        if (success) {
            return Result.ok("用户修改成功");
        } else {
            return Result.fail("用户修改失败");
        }
    }

    /**
     * 5. 删除用户
     * DELETE /user/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Integer id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.ok("用户删除成功");
        } else {
            return Result.fail("用户删除失败");
        }
    }

    /**
     * /**
     * 6. 用户登录
     */
    @PostMapping("/login")
    public Result<UserVO> login(@RequestBody User loginUser) {
        System.out.println("=== 收到登录请求 ===");
        System.out.println("用户名: " + loginUser.getUsername());
        // 注意：实际生产中不要打印明文密码，这里仅用于调试
//        System.out.println("密码: " + loginUser.getPassword());

        // 调用 Service
        User user = userService.login(loginUser.getUsername(), loginUser.getPassword());

        System.out.println("=== 查询结果 ===");
        if (user == null) {
            System.out.println("结果为 NULL");
            return Result.fail(401, "用户名或密码错误");
        } else {
            // 现在有了手写的 toString，这里能打印出完整信息
            System.out.println("结果不为 NULL，对象内容: " + user.toString());
            UserVO userVO = new UserVO();
            userVO.setId(user.getId());
            userVO.setUsername(user.getUsername());
            userVO.setRole(user.getRole());

            // 未来如果要返回 Token，可以在这里添加: userVO.setToken(token);

            // 返回安全的 VO 对象
            return Result.ok(userVO);
        }
    }

}