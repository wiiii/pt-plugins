package com.wiiii.pt.plugins.service.bank;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.BankMonthInterest;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wiiii.pt.plugins.entity.DetailVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-07
 */
public interface IBankMonthInterestService extends IService<BankMonthInterest> {
    // 发放月利息
    void settleMonthInterest(Long userId, BigDecimal interest);

    // 获取用户获得的总利息
    BigDecimal getMonthInterest(Long userId);

    List<DetailVO> getMonthInterestDetailList(Long userId);

    /**
     * 分页查询月利息结算列表
     *
     * @param pageReq
     * @return
     */
    ResultVO<IPage<BankMonthInterest>> pageList(PageReq<BankMonthInterest> pageReq);

}
