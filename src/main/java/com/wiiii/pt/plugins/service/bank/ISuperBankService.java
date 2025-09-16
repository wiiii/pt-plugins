package com.wiiii.pt.plugins.service.bank;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.vo.BankDepositAndDrawnVo;
import com.wiiii.pt.plugins.entity.vo.BankStatInfoVo;
import com.wiiii.pt.plugins.entity.vo.BankUserDetailVo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public interface ISuperBankService {

    IPage<BankDepositAndDrawnVo> getDepositAndDrawnRecords(PageReq<BankDepositAndDrawnVo> pageRequest);

    /**
     * 存款
     *
     * @param userId 用户id
     * @param amount 金额
     * @return ResultVO
     */
    ResultVO<String> deposit(@NotNull(message = "用户ID不能为空") Long userId, @NotNull(message = "操作金额不能为空")
    @Min(value = 100, message = "操作金额不能小于100") BigDecimal amount);

    ResultVO<String> drawn(@NotNull(message = "用户ID不能为空") Long userId, @NotNull(message = "操作金额不能为空")
    @Min(value = 100, message = "操作金额不能小于100") BigDecimal amount);

    /**
     * 获取用户银行详情
     *
     * @return ResultVO<BankUserDetailVo>
     */
    ResultVO<BankUserDetailVo> getUserBankDetail();


    /**
     * 获取银行统计信息
     *
     * @return ResultVO<BankStatInfoVo>
     */
    ResultVO<BankStatInfoVo> getBankStatInfo();

}
