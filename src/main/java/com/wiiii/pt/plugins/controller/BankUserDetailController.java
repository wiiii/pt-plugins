package com.wiiii.pt.plugins.controller;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.service.bank.IBankUserDetailService;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  用户银行账户 前端控制器
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/bankUserDetail")
public class BankUserDetailController {

    private final IBankUserDetailService bankUserDetailService;

    /**
     * 创建银行账户
     * @return ResultVO 创建结果
     */
    @PostMapping("/createAccount")
    public ResultVO<String> createAccount() {
        Users users = UserContext.get();
        long userId = users.getId();
        log.info("开始开户:{}", userId);
        return bankUserDetailService.createAccount(userId);
    }

    /**
     * 判断是否已开户
     * @return 是否已开户
     */
    @GetMapping("/checkHadAccount")
    public ResultVO<Boolean> checkHadAccount() {
        Users users = UserContext.get();
        long userId = users.getId();
        log.info("校验账号:{}", userId);
        return ResultVO.success(bankUserDetailService.checkHadAccount(userId));
    }
}
