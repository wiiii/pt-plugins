package com.wiiii.pt.plugins.service.bank;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.BankInterest;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * <p>
 * 用户利息结算明细表 服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
public interface IBankInterestService extends IService<BankInterest> {

    // 计算用户日利息
    void calculateUserInterest();

    // 结算月利息
    void settleMonthInterest();

    // 发放月利息
    boolean sendMonthInterest(Long userId, BigDecimal interest);

    /**
     * 分页查询利息信息
     *
     * @param pageReq
     * @return
     */
    ResultVO<IPage<BankInterest>> pageList(PageReq<BankInterest> pageReq);

}
