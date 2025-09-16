package com.wiiii.pt.plugins.service.bank;

import com.wiiii.pt.plugins.entity.BankConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-03
 */
public interface IBankConfigService extends IService<BankConfig> {
    /**
     * 添加积分
     * @param mana 积分
     */
    void addMana(BigDecimal mana);

    /**
     * 扣除积分
     * @param mana 积分
     */
    void deductMana(BigDecimal mana);
}
