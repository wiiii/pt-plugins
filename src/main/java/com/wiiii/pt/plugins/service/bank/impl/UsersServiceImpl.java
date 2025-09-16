package com.wiiii.pt.plugins.service.bank.impl;

import com.wiiii.pt.plugins.common.mapstruct.UserMapper;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.vo.UsersVo;
import com.wiiii.pt.plugins.mapper.UsersMapper;
import com.wiiii.pt.plugins.service.bank.IUsersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-06
 */
@Slf4j
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users> implements IUsersService {

    @Override
    public boolean checkDeposit(Long userId, BigDecimal amount) {
        Users userInfo = lambdaQuery().eq(Users::getId, userId).one();
        if (userInfo == null) {
            throw new BankException("用户不存在");
        }
        return userInfo.getSeedbonus().compareTo(amount) >= 0;
    }

    @Override
    public void deposit(Long userId, BigDecimal amount) {
        // 使用乐观锁机制，防止并发问题
        Users userInfo = lambdaQuery().eq(Users::getId, userId).one();
        if (userInfo == null) {
            throw new BankException("用户不存在");
        }

        BigDecimal seedBonus = userInfo.getSeedbonus();
        BigDecimal subtract = seedBonus.subtract(amount);
        if (subtract.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("用户余额不足，userId: {}, 当前余额: {}, 存款金额: {}", userId, seedBonus, amount);
            throw new BankException("用户余额不足");
        }

        userInfo.setSeedbonus(subtract);

        // 更新用户信息，使用乐观锁版本号进行更新
        boolean updateSuccess = updateById(userInfo);
        if (!updateSuccess) {
            log.error("更新用户信息失败，userId: {}", userId);
            throw new BankException("更新用户信息失败");
        }

        log.info("存款成功，userId: {}, 存款金额: {}", userId, amount);
    }

    @Override
    public void drawn(Long userId, BigDecimal amount) {
        // 参数校验
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BankException("无效的用户ID或取款金额");
        }

        Users userInfo = lambdaQuery().eq(Users::getId, userId).one();
        if (userInfo == null) {
            throw new BankException("用户不存在");
        }

        try {
            BigDecimal seedBonus = userInfo.getSeedbonus();
            BigDecimal added = seedBonus.add(amount);
            userInfo.setSeedbonus(added);

            boolean b = updateById(userInfo);
            if (!b) {
                log.warn("更新用户取款信息失败，userId: {}", userId);
                throw new BankException("更新用户信息失败");
            }
        } catch (ArithmeticException e) {
            log.error("取款金额计算出错，userId: {}, amount: {}", userId, amount, e);
            throw new BankException("取款金额计算出错");
        }

        log.info("取款成功，userId: {}, 取款金额: {}", userId, amount);
    }

    @Override
    public UsersVo getUserInfo(long userId) {
        Users userInfo = lambdaQuery().eq(Users::getId, userId).one();
        if (userInfo == null) {
            return null;
        }
        UsersVo usersVo = UserMapper.INSTANCE.toVo(userInfo);
        return usersVo;
    }

    /**
     * 更新用户魔力
     *
     * @param userId   用户id
     * @param seedbonus 存款金额
     */
    @Override
    public boolean editMagic(Long userId, BigDecimal seedbonus) {
        Users one = this.lambdaQuery().eq(Users::getId, userId).one();
        if (one == null) {
            throw new BankException("用户不存在");
        }
        return lambdaUpdate()
                .setSql("seedbonus = seedbonus + " + seedbonus)
                .eq(Users::getId, userId)
                .update();
    }

    @Override
    public boolean editUploaded(Long userId, BigDecimal uploaded) {
        Users one = this.lambdaQuery().eq(Users::getId, userId).one();
        if (one == null) {
            throw new BankException("银行账户不存在");
        }
        return lambdaUpdate()
                .setSql("uploaded = uploaded + " + uploaded)
                .eq(Users::getId, userId)
                .update();
    }
}
