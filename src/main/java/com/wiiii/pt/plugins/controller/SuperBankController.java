package com.wiiii.pt.plugins.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.bo.BaseBankOperateBO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.DetailVO;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.vo.BankDepositAndDrawnVo;
import com.wiiii.pt.plugins.entity.vo.BankStatInfoVo;
import com.wiiii.pt.plugins.entity.vo.BankUserDetailVo;
import com.wiiii.pt.plugins.service.bank.IBankDepositService;
import com.wiiii.pt.plugins.service.bank.IBankDrawnService;
import com.wiiii.pt.plugins.service.bank.IBankMonthInterestService;
import com.wiiii.pt.plugins.service.bank.ISuperBankService;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 银行-用户存款明细表 前端控制器
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/bank")
public class SuperBankController {
    private final ISuperBankService superBankService;
    private final IBankDepositService bankDepositService;
    private final IBankDrawnService bankDrawnService;
    private final IBankMonthInterestService bankMonthInterestService;

    /**
     * 存款
     *
     * @param bankOperateBO 用户存款入参封装
     * @return 存款结果
     */
    @PostMapping("/deposit")
    public ResultVO<String> deposit(@RequestBody @Validated BaseBankOperateBO bankOperateBO) {
        Users users = UserContext.get();
        bankOperateBO.setUserId(users.getId());
        if (bankOperateBO.getAmount().compareTo(BigDecimal.valueOf(1000L)) < 0) {
            return ResultVO.errorMsg("存款金额不能小于1000");
        }
        return superBankService.deposit(bankOperateBO.getUserId(), bankOperateBO.getAmount());
    }

    /**
     * 取款
     *
     * @param bankOperateBO - 用户取款入参封装
     * @return 取款结果
     */
    @PostMapping("/drawn")
    public ResultVO<String> drawn(@RequestBody @Validated BaseBankOperateBO bankOperateBO) {
        Users users = UserContext.get();
        bankOperateBO.setUserId(users.getId());
        return superBankService.drawn(bankOperateBO.getUserId(), bankOperateBO.getAmount());
    }

    /**
     * 获取存款明细
     *
     * @return 存款明细
     */
    @GetMapping("/depositDetail")
    public ResultVO<List<DetailVO>> getDepositDetailList() {
        Users users = UserContext.get();
        long userId = users.getId();
        if (userId == 0) {
            return ResultVO.errorMsg("用户ID不能为空");
        }
        return ResultVO.success(bankDepositService.getDepositDetailList(userId));
    }

    /**
     * 获取取款明细
     *
     * @param userId 用户ID
     * @return 取款明细
     */
    @GetMapping("/drawnDetail")
    public ResultVO<List<DetailVO>> getDrawnDetailList(@RequestParam("userId") Long userId) {
        Users users = UserContext.get();
        userId = users.getId();
        if (userId == null) {
            return ResultVO.errorMsg("用户ID不能为空");
        }
        return ResultVO.success(bankDrawnService.getDrawnDetailList(userId));
    }

    /**
     * 获取用户月利息结算信息
     *
     * @param userId 用户id
     * @return 用户月利息结算信息
     */
    @GetMapping("/monthInterestDetail")
    public ResultVO<List<DetailVO>> getMonthInterestDetailList(@RequestParam("userId") Long userId) {
        if (userId == null) {
            return ResultVO.errorMsg("用户ID不能为空");
        }
        return ResultVO.success(bankMonthInterestService.getMonthInterestDetailList(userId));
    }

    /**
     * 获取用户存款贷款明细
     *
     * @return 用户月利息结算信息
     */
    @PostMapping("/getDepositAndDrawnRecords")
    public ResultVO<IPage<BankDepositAndDrawnVo>> getDepositAndDrawnRecords(@RequestBody PageReq<BankDepositAndDrawnVo> pageReq) {
        return ResultVO.success(superBankService.getDepositAndDrawnRecords(pageReq));
    }

    /**
     * 获取用户银行账户信息
     * @return 账户信息
     */
    @GetMapping("/getUserBankDetail")
    public ResultVO<BankUserDetailVo> getUserBankDetail() {
        return superBankService.getUserBankDetail();
    }

    /**
     * 获取用户银行账户信息
     * @return 账户信息
     */
    @GetMapping("/getBankStatInfo")
    public ResultVO<BankStatInfoVo> getBankStatInfo() {
        return superBankService.getBankStatInfo();
    }

}
