package com.wiiii.pt.plugins.service.bank.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.BankConfig;
import com.wiiii.pt.plugins.entity.BankDeposit;
import com.wiiii.pt.plugins.entity.BankInterest;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.mapper.BankInterestMapper;
import com.wiiii.pt.plugins.service.bank.IBankConfigService;
import com.wiiii.pt.plugins.service.bank.IBankDepositService;
import com.wiiii.pt.plugins.service.bank.IBankInterestService;
import com.wiiii.pt.plugins.service.bank.IUsersService;
import com.wiiii.pt.plugins.utils.DateUtil;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户利息结算明细表 服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BankInterestServiceImpl extends ServiceImpl<BankInterestMapper, BankInterest> implements IBankInterestService {
    private final IBankConfigService bankConfigService;
    private final IBankDepositService depositService;
    private final BankMonthInterestServiceImpl bankMonthInterestServiceImpl;

    private final IUsersService usersService;

    @Override
    public void calculateUserInterest() {
        Map<Long, List<BankDeposit>> userDepositDetails = depositService.getUserDepositDetails();
        if (userDepositDetails == null) {
            log.info("没有需要结算的用户");
            return;
        }
        BankConfig bankConfig = bankConfigService.lambdaQuery().one();
        if (bankConfig == null) {
            log.error("获取配置信息失败");
            return;
        }
        if (bankConfig.getInitMana() == null) {
            log.error("初始魔力值未设置");
            return;
        }
        BigDecimal depositRate = bankConfig.getDepositRate();
        if (depositRate.compareTo(BigDecimal.ZERO) <= 0) {
            log.error("存款利率未设置");
            return;
        }
        // 提前计算 rate，避免重复计算
        BigDecimal rate = depositRate.divide(BigDecimal.valueOf(100L), 8, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(365L), 8, RoundingMode.HALF_UP);
        log.info("计算用户利息开始,今日利率为:{}", rate);
        userDepositDetails.forEach((userId, deposits) -> {
            if (deposits == null || deposits.isEmpty()) {
                return;
            }
            BigDecimal interest = BigDecimal.ZERO;
            for (BankDeposit deposit : deposits) {
                // 满24小时开始计算利息
                if (!DateUtil.isFullDay(deposit.getCreateTime())) {
                    log.info("用户{}的存款{}未满24小时，跳过计算利息", userId, deposit.getId());
                    continue;
                }
                log.info("userId:{},depositMana:{},drawnMana:{}", userId, deposit.getDepositMana(), deposit.getDrawnMana());
                BigDecimal depositMana = deposit.getDepositMana();
                BigDecimal drawnMana = deposit.getDrawnMana();
                if (drawnMana == null) {
                    drawnMana = BigDecimal.valueOf(0L);
                }
                if (depositMana.subtract(drawnMana).compareTo(BigDecimal.ZERO) > 0) {
                    // 计算利息
                    BigDecimal temp = depositMana.subtract(drawnMana).multiply(rate);
                    log.info("用户{}的存款{}计算利息为{}", userId, deposit.getId(), temp);
                    //  计算总利息
                    interest = interest.add(temp);
                }
            }
            // 保存计算的利息到用户账户中
            saveInterestToUserAccount(userId, interest);
        });

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleMonthInterest() {
        List<BankInterest> interestList = this.lambdaQuery().eq(BankInterest::getSendTag, false).list();
        if (CollectionUtils.isEmpty(interestList)) {
            log.info("没有需要结算的利息");
            return;
        }
        try {
            Map<Long, List<BankInterest>> collect = interestList.stream()
                    .collect(Collectors.groupingBy(BankInterest::getUserId));

            List<BankInterest> toUpdate = new ArrayList<>();
            for (Map.Entry<Long, List<BankInterest>> entry : collect.entrySet()) {
                Long userId = entry.getKey();
                List<BankInterest> interests = entry.getValue();

                BigDecimal totalInterest = interests.stream()
                        .map(BankInterest::getInterestMana)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                if (totalInterest.compareTo(BigDecimal.ZERO) <= 0) {
                    log.info("用户{}的利息为0，无需结算", userId);
                    continue;
                }

                boolean success = this.sendMonthInterest(userId, totalInterest);
                if (!success) {
                    log.error("用户{}的利息结算失败", userId);
                    throw new RuntimeException("用户" + userId + "的利息结算失败");
                }

                interests.forEach(interest -> {
                    interest.setSendTag(true);
                    toUpdate.add(interest);
                });
            }
            // 批量更新
            if (!toUpdate.isEmpty()) {
                log.info("批量更新数据量:{}", toUpdate.size());
                this.updateBatchById(toUpdate);
                log.info("settleMonthInterest批量更新完成");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("结算月利息时发生异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw e; // 确保事务回滚
        }
    }

    @Override
    public boolean sendMonthInterest(Long userId, BigDecimal interest) {
        try {
            // 保存利息到用户账户中
            usersService.editMagic(userId, interest);
            // 扣除魔力池的魔力
            bankConfigService.deductMana(interest);
            // 添加月利息记录
            bankMonthInterestServiceImpl.settleMonthInterest(userId, interest);
            return true;
        } catch (Exception e) {
            log.error("保存利息到用户账户失败", e);
            return false;
        }
    }

    private void saveInterestToUserAccount(Long userId, BigDecimal interest) {
        // 将interest保留两位小数
        interest = interest.setScale(1, RoundingMode.HALF_UP);
        if (interest.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("用户{}的利息为0，无需保存", userId);
            return;
        }
        // 实现保存利息到用户账户的逻辑
        try {
            BankInterest bankInterest = new BankInterest();
            bankInterest.setUserId(userId);
            bankInterest.setInterestMana(interest);
            bankInterest.setSendTag(false);
            save(bankInterest);
        } catch (Exception e) {
            log.error("保存利息到用户账户失败", e);
        }
    }


    @Override
    public ResultVO<IPage<BankInterest>> pageList(PageReq<BankInterest> pageReq) {
        Users users = UserContext.get();
        Page<BankInterest> page = new Page<>(pageReq.getPageNum(), pageReq.getPageSize());
        LambdaQueryWrapper<BankInterest> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper
                .eq(BankInterest::getUserId, users.getId())
                .orderByDesc(BankInterest::getCreateTime);
        Page<BankInterest> bankLoanInfoPage = baseMapper.selectPage(page, lambdaQueryWrapper);
        return ResultVO.success(bankLoanInfoPage);
    }
}
