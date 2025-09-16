package com.wiiii.pt.plugins.service.bank;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.BankUserDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
public interface IBankUserDetailService extends IService<BankUserDetail> {

    /**
     * 根据用户id判断是否开户
     * userId 用户id
     * @return true 已经开户 false 未开户
     */
    boolean checkHadAccount(long userId);

    /**
     * 创建用户账户 银行开户
     * @param userId 用户id
     * @return 创建结果 成功返回户号 失败返回失败原因
     */
    ResultVO<String> createAccount(Long userId);

    /**
     * 存款
     * @param userId 用户id
     * @param amount 存款金额
     */
    void depositMana(Long userId, BigDecimal amount);

    /**
     * 检查userId下的银行账户存款余额是否充足 - 取款场景
     * @param userId 用户id
     * @param amount 存款金额
     * @return true 表示充足 false 表示不足
     */
    boolean checkDepositMana(Long userId, BigDecimal amount);

    /**
     * 取款 扣除银行账户的存款
     * @param userId 用户id
     * @param amount 取款金额
     */
    void drawnMana(Long userId, BigDecimal amount);

}
