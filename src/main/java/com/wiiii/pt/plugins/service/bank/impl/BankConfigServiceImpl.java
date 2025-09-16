package com.wiiii.pt.plugins.service.bank.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.BankConfig;
import com.wiiii.pt.plugins.mapper.BankConfigMapper;
import com.wiiii.pt.plugins.service.bank.IBankConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.locks.ReentrantLock;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-03
 */
@Slf4j
@Service
public class BankConfigServiceImpl extends ServiceImpl<BankConfigMapper, BankConfig> implements IBankConfigService {
    private final ReentrantLock lock = new ReentrantLock();
    @Override
    public void addMana(BigDecimal mana) {
        // 获取银行配置
        BankConfig bankConfig = this.getOne(new QueryWrapper<>()); // 明确查询条件

        // 空指针检查
        if (bankConfig == null) {
            log.error("无银行基础配置");
            throw new IllegalStateException("配置获取失败");
        }

        // 参数校验
        if (mana == null || mana.compareTo(BigDecimal.ZERO) < 0) {
            log.error("魔力池魔力增加失败: {}", mana);
            throw new IllegalArgumentException("操作失败");
        }

        // 更新 initMana
        lock.lock();
        try {
            BigDecimal currentMana = bankConfig.getInitMana();
            bankConfig.setInitMana(currentMana.add(mana).setScale(1, RoundingMode.HALF_UP)); // 限制精度
        } finally {
            lock.unlock();
        }

        // 更新数据库
        try {
            this.updateById(bankConfig);
            log.info("成功更新 initMana 为: {}", bankConfig.getInitMana());
        } catch (Exception e) {
            log.error("更新 initMana 失败", e);
            throw new BankException("操作失败");
        }
    }


    @Transactional
    public void deductMana(BigDecimal mana) {
        // 获取银行配置
        BankConfig bankConfig = this.getOne(null);
        if (bankConfig == null) {
            log.error("银行配置未找到");
            throw new BankException("银行配置未找到");
        }

        // 检查输入合法性
        if (mana == null || mana.signum() < 0) {
            log.error("无效的魔力值: {}", mana);
            throw new BankException("无效的魔力值");
        }

        BigDecimal currentMana = bankConfig.getInitMana();
        if (currentMana == null) {
            log.error("当前魔力值为空");
            throw new BankException("当前魔力值为空");
        }

        if (currentMana.compareTo(mana) < 0) {
            log.error("魔力不足: {}", currentMana);
            throw new BankException("银行资金不足，请稍后再来");
        }

        try {
            bankConfig.setInitMana(currentMana.subtract(mana));
            this.updateById(bankConfig);
            log.info("成功扣除魔力值:  {}", bankConfig.getInitMana());
        } catch (RuntimeException e) {
            log.error("扣除魔力值失败, 错误信息: {}", e.getMessage(), e);
            throw new BankException("操作失败", e);
        }
    }

}
