package com.wiiii.pt.plugins.service.bank.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.BankDeposit;
import com.wiiii.pt.plugins.entity.DetailVO;
import com.wiiii.pt.plugins.mapper.BankDepositMapper;
import com.wiiii.pt.plugins.service.bank.IBankDepositService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 银行-用户存款明细表 服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BankDepositServiceImpl extends ServiceImpl<BankDepositMapper, BankDeposit> implements IBankDepositService {

    private final RedissonClient redissonClient;

    @Override
    public void addDepositDetail(Long userId, BigDecimal amount) {
        // 参数校验
        if (userId == null) {
            throw new BankException("用户ID不能为空");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankException("存款金额必须大于0");
        }

        BankDeposit bankDeposit = new BankDeposit();
        bankDeposit.setUserId(userId);
        bankDeposit.setDepositMana(amount);
        bankDeposit.setDrawnMana(BigDecimal.ZERO);
        bankDeposit.setAllDrawnTag(false);

        boolean save = this.save(bankDeposit);
        if (!save) {
            log.error("用户ID: {}, 存款金额: {} 添加存款明细失败", userId, amount);
            throw new BankException("用户ID: " + userId + ", 存款金额: " + amount + " 添加存款明细失败");
        }
    }

    @Override
    public void drawnMana(Long userId, BigDecimal amount) {
        // 取款日志
        log.info("开始取款用户:{}, 金额:{}", userId, amount);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){

        }
        List<BankDeposit> list = this.lambdaQuery().eq(BankDeposit::getUserId, userId).eq(BankDeposit::getAllDrawnTag, false)
                .orderByAsc(BankDeposit::getCreateTime).list();
        // 如果没有存款 则认为是取利息
        if (list.isEmpty()) {
            // 获取该用户发放的利息
            log.error("该用户没有存款,取走利息");
            return;
        }
        // 需要判断当前取款金额和每笔存款金额的大小
        // 是否完成取款标志
        boolean flag = false;
        for (BankDeposit bankDeposit : list) {
            BigDecimal depositMana = bankDeposit.getDepositMana();
            BigDecimal drawnMana = bankDeposit.getDrawnMana();
            // 判断drawMana是否为空或者0
            if (drawnMana == null) {
                drawnMana = BigDecimal.valueOf(0L);
            }
            BigDecimal balance = depositMana.subtract(drawnMana);
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                // 当前余额大于取款金额
                if (balance.compareTo(amount) >= 0) {
                    // 减去金额
                    bankDeposit.setDrawnMana(drawnMana.add(amount));
                    if (bankDeposit.getDepositMana().compareTo(bankDeposit.getDrawnMana()) == 0) {
                        bankDeposit.setAllDrawnTag(true);
                    }
                    boolean update = this.updateById(bankDeposit);
                    if (!update) {
                        log.error("更新存款明细失败:{}", JSONUtil.toJsonStr(bankDeposit));
                    }
                    // 取款完毕,跳出当前循环
                    flag = true;
                } else {
                    // 当前余额小于取款金额
                    amount = amount.subtract(balance);
                    bankDeposit.setDrawnMana(depositMana);
                    bankDeposit.setAllDrawnTag(true);
                    this.updateById(bankDeposit);
                }
            } else if (balance.compareTo(BigDecimal.ZERO) == 0) {
                // 删除
                bankDeposit.setAllDrawnTag(true);
                bankDeposit.setDrawnMana(depositMana);
                this.updateById(bankDeposit);
            }
            if (flag){
                break;
            }
        }
        log.info("取款成功!");
    }

    @Override
    public Map<Long, List<BankDeposit>> getUserDepositDetails() {
        List<BankDeposit> list = this.lambdaQuery().eq(BankDeposit::getAllDrawnTag, false).list();
        if (!list.isEmpty()) {
            return list.stream().collect(
                    Collectors.groupingBy(BankDeposit::getUserId)
            );
        }
        return null;
    }

    @Override
    public List<DetailVO> getDepositDetailList(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<BankDeposit> list = this.lambdaQuery().eq(BankDeposit::getUserId, userId).orderByDesc(BankDeposit::getCreateTime).list();
        if (!list.isEmpty()) {
            return list.stream().map(bankDeposit -> {
                DetailVO detailVO = new DetailVO();
                detailVO.setId(bankDeposit.getId());
                detailVO.setAmount(bankDeposit.getDepositMana());
                detailVO.setCreateTime(bankDeposit.getCreateTime());
                return detailVO;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
