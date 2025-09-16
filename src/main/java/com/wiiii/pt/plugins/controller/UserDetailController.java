package com.wiiii.pt.plugins.controller;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.vo.UsersVo;
import com.wiiii.pt.plugins.service.bank.impl.UsersServiceImpl;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 用户账户信息 前端控制器
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/userInfo")
public class UserDetailController {


    private final UsersServiceImpl usersService;

    /**
     * 获取用户信息
     *
     * @return ResultVO 创建结果
     */
    @PostMapping("/getUserInfo")
    public ResultVO<UsersVo> getUserInfo() {
        Users users = UserContext.get();
        long userId = users.getId();
        return ResultVO.success(usersService.getUserInfo(userId));
    }



}
