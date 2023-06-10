package com.yang.controller;


import cn.hutool.core.bean.BeanUtil;

import com.yang.annotation.OptLogger;
import com.yang.domian.dto.LoginFormDTO;
import com.yang.domian.dto.Result;
import com.yang.domian.dto.UserDTO;

import com.yang.domian.entity.User;
import com.yang.domian.entity.UserInfo;

import com.yang.service.IUserInfoService;
import com.yang.service.IUserService;

import com.yang.utils.UserHolder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import static com.yang.Constants.OptTypeConstant.KICK;
import static com.yang.Constants.OptTypeConstant.UPLOAD;


/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
@Slf4j
@Api("用户模块")
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    @Resource
    private IUserInfoService userInfoService;


    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param session session信息
     * @return 发送的验证码
     */
    @PostMapping("code")
    @ApiOperation(value = "发送短信验证码")
    public Result sendCode(@RequestParam("phone") String phone, HttpSession session) {
        return userService.sendCode(phone,session);
    }

    /**
     * 用户登录功能
     * @param loginForm 封装号的短信验证码等信息
     * @param session session信息
     * @return 返回创建的token信息
     */
    @PostMapping("/login")
    @ApiOperation(value = "用户登录")
    public Result login(@RequestBody LoginFormDTO loginForm, HttpSession session){
        return userService.login(loginForm,session);
    }

    /**
     * 用户登出功能
     * @return 推出结果
     */
    @PostMapping("/logout")
    @OptLogger(value = KICK)
    @ApiOperation(value = "用户登出功能")
    public Result logout(){
        UserHolder.removeUser();
        return Result.ok();
    }

    /**
     * 返回自己的信息
     * @return 信息
     */
    @GetMapping("/me")
    @ApiOperation(value = "返回自己的信息")
    public Result me(){
        UserDTO user = UserHolder.getUser();
        return Result.ok(user);
    }

    /**
     * 根据id查询用户简略信息
     * @param userId 用户id
     * @return 返回userDTO信息
     */
    @GetMapping("{id}")
    @ApiOperation(value = "根据id查询用户简略信息")
    public Result queryUserById(@PathVariable("id") Long userId){
        // 查询详情
        User user = userService.getById(userId);
        if (user == null){
            return Result.ok();
        }
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        // 返回
        return Result.ok(userDTO);
    }

    /**
     * 根据id查询用户详细信息
     * @param userId 用户id
     * @return 返回userDTO信息
     */
    @GetMapping("/info/{id}")
    @ApiOperation(value = "根据id查询用户详细信息")
    public Result info(@PathVariable("id") Long userId){
        // 查询详情
        UserInfo info = userInfoService.getById(userId);
        if (info == null) {
            // 没有详情，应该是第一次查看详情
            return Result.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        // 返回
        return Result.ok(info);
    }

    /**
     * 用户签到功能
     * @return 签到结果
     */
    @PostMapping("/sign")
    @ApiOperation(value = "用户签到功能")
    public Result sign(){
        return userService.sign();
    }

    /**
     * 统计本月签到的天数
     * @return 返回签到的天数
     */
    @GetMapping("/sign/count")
    @ApiOperation(value = "统计本月签到的天数")
    public Result signCount(){
        return userService.signCount();
    }

}
