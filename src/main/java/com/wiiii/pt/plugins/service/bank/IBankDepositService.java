package com.wiiii.pt.plugins.service.bank;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wiiii.pt.plugins.entity.BankDeposit;
import com.wiiii.pt.plugins.entity.DetailVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 银行-用户存款明细表 服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
public interface IBankDepositService extends IService<BankDeposit> {

    /**
     * 添加存款记录
     * @param userId 用户ID
     * @param amount 存款金额
     */
    void addDepositDetail(Long userId, BigDecimal amount);

    /**
     * 对存款记录进行扣款明细操作
     * @param userId 用户ID
     * @param amount amount 取款金额
     */
    void drawnMana(Long userId, BigDecimal amount);


    Map<Long, List<BankDeposit>> getUserDepositDetails();

    List<DetailVO> getDepositDetailList(Long userId);
}
