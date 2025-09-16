package com.wiiii.pt.plugins.service.bank;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.vo.UsersVo;

import java.math.BigDecimal;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author Dope
 * @since 2025-03-06
 */
public interface IUsersService extends IService<Users> {
    /**
     * 校验用户是否能存该金额存款
     *
     * @param userId 用户id
     * @param amount 存款金额
     * @return true 可以进行存款 false 不可以进行存款
     */
    boolean checkDeposit(Long userId, BigDecimal amount);

    /**
     * 存款 （魔力扣减）
     *
     * @param userId 用户id
     * @param amount 存款金额
     */
    void deposit(Long userId, BigDecimal amount);

    /**
     * 取款 （魔力增加）
     *
     * @param userId 用户id
     * @param amount 取款金额
     */
    void drawn(Long userId, BigDecimal amount);

    /**
     * 获取用户信息
     *
     * @param userId
     * @return
     */
    UsersVo getUserInfo(long userId);

    /**
     * 修改魔力值
     * @param userId 用户id
     * @param seedbonus 存款金额
     */
    boolean editMagic(Long userId, BigDecimal seedbonus);

    /**
     * @description: 
     * @author wiiii
     * @date 2025/7/13 16:27
     * @version 1.0
     */
    boolean editUploaded(Long userId, BigDecimal uploaded);

}
