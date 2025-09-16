package com.wiiii.pt.plugins.service.bank.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.cache.CacheKey;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.BankUserDetail;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.mapper.BankUserDetailMapper;
import com.wiiii.pt.plugins.service.bank.IBankUserDetailService;
import com.wiiii.pt.plugins.service.bank.IUsersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BankUserDetailServiceImpl extends ServiceImpl<BankUserDetailMapper, BankUserDetail> implements IBankUserDetailService {

    private final RedisTemplate<String, Object> redisTemplate;

    private final IUsersService usersService;

    @Override
    public boolean checkHadAccount(long userId) {
        return this.lambdaQuery().eq(BankUserDetail::getUserId, userId).count() > 0;
    }

    @Override
    public ResultVO<String> createAccount(Long userId) {
        String createAccountKey = String.format(CacheKey.CREATE_ACCOUNT_KEY, userId);
        Boolean b = redisTemplate.opsForValue().setIfAbsent(createAccountKey, "1", 1L, TimeUnit.MINUTES);
        if (Boolean.FALSE.equals(b)) {
            return ResultVO.errorMsg("请一分钟后再进行操作");
        }
        Long count = this.lambdaQuery().eq(BankUserDetail::getUserId, userId).count();
        if (count > 0) {
            return ResultVO.errorMsg("该用户已开户:{}", userId);
        }
        // 没有用户时不让创建
        Users userInfo = usersService.lambdaQuery().eq(Users::getId, userId).one();
        if (userInfo == null) {
            return ResultVO.errorMsg("未找到该用户:{}", userId);
        }
        BankUserDetail bankUserDetail = new BankUserDetail();
        bankUserDetail.setAccount(generateBankAmount());
        bankUserDetail.setUserId(userId);
        bankUserDetail.setDepositMana(BigDecimal.valueOf(0L));
        bankUserDetail.setLoanMana(BigDecimal.valueOf(0L));
        boolean save = this.save(bankUserDetail);
        if (save) {
            return ResultVO.success(bankUserDetail.getAccount());
        }
        return ResultVO.errorMsg("银行开户失败");
    }

    @Override
    public void depositMana(Long userId, BigDecimal amount) {
        BankUserDetail bankUserDetail = this.lambdaQuery().eq(BankUserDetail::getUserId, userId).one();
        if (bankUserDetail == null) {
            throw new BankException("银行账户不存在，请先进行开户");
        }
        BigDecimal depositMana = bankUserDetail.getDepositMana();
        BigDecimal added = depositMana.add(amount);
        bankUserDetail.setDepositMana(added);
        boolean update = this.updateById(bankUserDetail);
        if (!update) {
            throw new BankException("存款失败，请稍后重试");
        }
    }

    @Override
    public boolean checkDepositMana(Long userId, BigDecimal amount) {
        BankUserDetail bankUserDetail = this.lambdaQuery().eq(BankUserDetail::getUserId, userId).one();
        if (bankUserDetail == null) {
            throw new BankException("银行账户不存在，请先进行开户");
        }
        BigDecimal depositMana = bankUserDetail.getDepositMana();
        return depositMana.compareTo(amount) >= 0;
    }

    @Override
    public void drawnMana(Long userId, BigDecimal amount) {

        // 参数有效性检查
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankException("取款金额必须为正数");
        }

        try {
            // 查询用户账户信息
            BankUserDetail bankUserDetail = this.lambdaQuery()
                    .eq(BankUserDetail::getUserId, userId)
                    .one();

            if (bankUserDetail == null) {
                throw new BankException("银行账户不存在，请先进行开户");
            }

            // 检查余额是否足够
            BigDecimal depositMana = bankUserDetail.getDepositMana();
            if (depositMana.compareTo(amount) < 0) {
                throw new BankException("余额不足");
            }

            BigDecimal newDepositMana = depositMana.subtract(amount);
            bankUserDetail.setDepositMana(newDepositMana);

            // 更新用户账户信息
            boolean update = this.updateById(bankUserDetail);
            if (!update) {
                throw new BankException("取款失败，请稍后重试");
            }

            log.info("用户 {} 成功取款 {}", userId, amount);

        } catch (Exception e) {
            log.error("取款过程中发生异常: ", e);
            throw new BankException("取款过程中发生异常，请稍后重试");
        }
    }



    // 使用UUID创建银行账户
    private String generateBankAmount() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }
}
