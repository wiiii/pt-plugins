package com.wiiii.pt.plugins.service.bank.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.cache.CacheKey;
import com.wiiii.pt.plugins.common.enums.LoanInfoStatusEnum;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.*;
import com.wiiii.pt.plugins.entity.vo.BankDepositAndDrawnVo;
import com.wiiii.pt.plugins.entity.vo.BankStatInfoVo;
import com.wiiii.pt.plugins.entity.vo.BankUserDetailVo;
import com.wiiii.pt.plugins.mapper.SuperBankMapper;
import com.wiiii.pt.plugins.service.bank.*;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SuperBankServiceImpl implements ISuperBankService {
    private final IUsersService usersService;
    private final RedissonClient redissonClient;
    private final IBankConfigService bankConfigService;
    private final IBankDrawnService bankDrawnService;
    private final IBankDepositService bankDepositService;
    private final IBankUserDetailService bankUserDetailService;
    private final IBankInterestService bankInterestService;
    private final IBankLoanInfoService bankLoanInfoService;
    private final SuperBankMapper superBankMapper;

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<String> deposit(Long userId, BigDecimal amount) {
        log.info("superBankService.deposit userId:{}, amount:{}", userId, amount);

        // 校验用户是否开户
        boolean hadAccount = bankUserDetailService.checkHadAccount(userId);
        if (!hadAccount) {
            return ResultVO.errorMsg("请先进行银行开户");
        }

        // 校验魔力值余额
        boolean hasAmountTag = usersService.checkDeposit(userId, amount);
        if (!hasAmountTag) {
            return ResultVO.errorMsg("余额不足");
        }

        String lockKey = String.format(CacheKey.DEPOSIT_KEY, userId);
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，最多等待1秒，持有时间为10秒
            if (!lock.tryLock(1, 10, TimeUnit.SECONDS)) {
                return ResultVO.errorMsg("请勿频繁操作");
            }

            // 对余额进行扣除
            usersService.deposit(userId, amount);

            // 更新银行账户存款金额
            bankUserDetailService.depositMana(userId, amount);

            // 更新魔力池
            bankConfigService.addMana(amount);

            // 添加日志
            bankDepositService.addDepositDetail(userId, amount);
            log.info("superBankService.deposit success userId:{}, amount:{}", userId, amount);
            return ResultVO.success();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取锁时发生中断", e);
            throw new BankException("系统繁忙，请稍后再试");
        } catch (Exception e) {
            log.error("存款操作失败", e);
            throw new BankException("系统繁忙，请稍后再试");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO<String> drawn(Long userId, BigDecimal amount) {
        log.info("superBankService.drawn userId:{}, amount:{}", userId, amount);
        // 校验用户是否开户
        boolean hadAccount = bankUserDetailService.checkHadAccount(userId);
        if (!hadAccount) {
            return ResultVO.errorMsg("请先进行银行开户");
        }
        // 检查银行账户存款余额
        if (!bankUserDetailService.checkDepositMana(userId, amount)) {
            return ResultVO.errorMsg("存款余额不足，无法提取");
        }
        String lockKey = String.format(CacheKey.DRAWN_KEY, userId);
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，最多等待1秒，持有时间为10秒
            if (!lock.tryLock(1, 10, TimeUnit.SECONDS)) {
                return ResultVO.errorMsg("请勿频繁操作");
            }
            // 首先对银行账户进行魔力值扣除
            bankUserDetailService.drawnMana(userId, amount);
            // 对魔力池进行魔力值减少
            bankConfigService.deductMana(amount);
            // 然后对用户进行魔力值增加
            usersService.drawn(userId, amount);
            // 添加日志
            bankDrawnService.addDrawnDetail(userId, amount);
            // 对单笔存款进行细化扣款操作
            bankDepositService.drawnMana(userId, amount);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取锁时发生中断", e);
            throw new RuntimeException("系统繁忙，请稍后再试");
        } catch (Exception e) {
            log.error("取款操作失败", e);
            throw new RuntimeException("系统繁忙，请稍后再试");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return ResultVO.success();
    }


    @Override
    public IPage<BankDepositAndDrawnVo> getDepositAndDrawnRecords(PageReq<BankDepositAndDrawnVo> pageReq) {
        Users users = UserContext.get();
        BankDepositAndDrawnVo condition = pageReq.getCondition();
        if (condition == null) {
            condition = new BankDepositAndDrawnVo();
        }
        condition.setUserId(users.getId());
        Page<BankDepositAndDrawnVo> page = new Page<>(pageReq.getPageNum(), pageReq.getPageSize());
        return superBankMapper.getDepositAndDrawnRecordsByPage(page, condition);
    }


    @Override
    public ResultVO<BankUserDetailVo> getUserBankDetail() {
        Users users = UserContext.get();
        long userId = users.getId();
        if (userId == 0) {
            return ResultVO.errorMsg("userId不能为空");
        }
        if (bankUserDetailService.checkHadAccount(userId)) {
            BankUserDetail one = bankUserDetailService.lambdaQuery().eq(BankUserDetail::getUserId, userId).one();
            if (one == null) {
                return ResultVO.errorMsg("该用户未开户");
            }
            BankUserDetailVo bankUserDetailVo = new BankUserDetailVo();
            BeanUtils.copyProperties(one, bankUserDetailVo);
            // 查询用户信息
            Users one1 = usersService.lambdaQuery().eq(Users::getId, userId).one();
            if (one1 != null) {
                bankUserDetailVo.setUserName(one1.getUsername());
                bankUserDetailVo.setSeedBonus(one1.getSeedbonus());
            }
            // 查询存款利息
            BigDecimal interestMana = Optional.ofNullable(bankInterestService
                            .lambdaQuery()
                            .eq(BankInterest::getUserId, userId)
                            .eq(BankInterest::getSendTag, false)
                            .list())
                    .orElse(Collections.emptyList())
                    .stream()
                    .map(BankInterest::getInterestMana)
                    .filter(Objects::nonNull) // 去除 null 值
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bankUserDetailVo.setDepositInterest(interestMana);
            // 查询贷款利息
            BigDecimal loanInterest = Optional.ofNullable(bankLoanInfoService
                            .lambdaQuery()
                            .eq(BankLoanInfo::getUserId, userId)
                            .in(BankLoanInfo::getLoanStatus,
                                    LoanInfoStatusEnum.NORMAL, LoanInfoStatusEnum.OVERDUE)
                            .list()).orElse(Collections.emptyList())
                    .stream()
                    .map(BankLoanInfo::getLoanInterest)
                    .filter(Objects::nonNull) // 去除 null 值
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            bankUserDetailVo.setLoanInterest(loanInterest);
            return ResultVO.success(bankUserDetailVo);
            // 查询贷款利息
        }
        return ResultVO.errorMsg("该用户未开户");
    }

    @Override
    public ResultVO<BankStatInfoVo> getBankStatInfo() {
        try {

            String bankStr = (String) redisTemplate.opsForValue().get(CacheKey.BANK_STAT_INFO);
            if (StringUtils.hasText(bankStr)) {
                BankStatInfoVo bankStatInfoVo = JSONUtil.toBean(bankStr, BankStatInfoVo.class);
                return ResultVO.success(bankStatInfoVo);
            } else {
                BankConfig bankConfig = bankConfigService.lambdaQuery().one();
                List<BankUserDetail> bankUserDetails = Optional.ofNullable(bankUserDetailService
                                .lambdaQuery()
                                .list())
                        .orElse(Collections.emptyList());

                long totalUserNum = bankUserDetails.size();

                BigDecimal totalDeposit = bankUserDetails
                        .stream()
                        .filter(Objects::nonNull)
                        .map(BankUserDetail::getDepositMana)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal totalLoan = bankUserDetails
                        .stream()
                        .filter(Objects::nonNull)
                        .map(BankUserDetail::getLoanMana)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                long totalDepositNum = Optional
                        .ofNullable(bankDepositService
                                .lambdaQuery()
                                .eq(BankDeposit::getAllDrawnTag, false)
                                .list())
                        .orElse(Collections.emptyList())
                        .stream()
                        .filter(Objects::nonNull)
                        .map(BankDeposit::getUserId)
                        .distinct()
                        .count();

                long totalLoanNum = Optional.ofNullable(bankLoanInfoService
                                .lambdaQuery()
                                .in(BankLoanInfo::getLoanStatus, LoanInfoStatusEnum.NORMAL, LoanInfoStatusEnum.OVERDUE)
                                .list())
                        .orElse(Collections.emptyList())
                        .stream()
                        .filter(Objects::nonNull)
                        .map(BankLoanInfo::getUserId)
                        .distinct()
                        .count();
                BankStatInfoVo bankStatInfoVo = new BankStatInfoVo();
                bankStatInfoVo.setTotalMagicPool(bankConfig.getInitMana());
                bankStatInfoVo.setTotalUserNum(totalUserNum);
                bankStatInfoVo.setTotalDeposit(totalDeposit);
                bankStatInfoVo.setTotalDepositNum(totalDepositNum);
                bankStatInfoVo.setTotalLoan(totalLoan);
                bankStatInfoVo.setTotalLoanNum(totalLoanNum);
                bankStatInfoVo.setDepositRate(bankConfig.getDepositRate());
                bankStatInfoVo.setInterestRate(bankConfig.getInterestRate());
                redisTemplate.opsForValue().set(CacheKey.BANK_STAT_INFO,
                        JSONUtil.toJsonStr(bankStatInfoVo),
                        5, TimeUnit.MINUTES);
                return ResultVO.success(bankStatInfoVo);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("取款操作失败,{}", e.getMessage());
            return ResultVO.errorMsg("查询银行信息失败!");
        }
    }
}
