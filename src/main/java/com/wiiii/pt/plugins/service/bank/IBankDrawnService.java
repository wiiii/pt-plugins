package com.wiiii.pt.plugins.service.bank;

import com.wiiii.pt.plugins.entity.BankDrawn;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wiiii.pt.plugins.entity.DetailVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 取款明细表 服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
public interface IBankDrawnService extends IService<BankDrawn> {
    /**
     * 添加一条取款明细
     * @param userId 用户ID
     * @param drawnMana 取款金额
     */
    void addDrawnDetail(Long userId, BigDecimal drawnMana);

    List<DetailVO> getDrawnDetailList(Long userId);
}
