package com.wiiii.pt.plugins.service.bank.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.BankMonthInterest;
import com.wiiii.pt.plugins.entity.DetailVO;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.mapper.BankMonthInterestMapper;
import com.wiiii.pt.plugins.service.bank.IBankMonthInterestService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-07
 */
@Slf4j
@Service
public class BankMonthInterestServiceImpl extends ServiceImpl<BankMonthInterestMapper, BankMonthInterest> implements IBankMonthInterestService {

    @Override
    public void settleMonthInterest(Long userId, BigDecimal interest) {
        BankMonthInterest bankMonthInterest = new BankMonthInterest();
        bankMonthInterest.setUserId(userId);
        bankMonthInterest.setInterestCount(interest);
        boolean save = this.save(bankMonthInterest);
        if (!save) {
            log.error("用户ID: {}, 存款金额: {} 添加存款明细失败", userId, interest);
            throw new BankException("用户ID: " + userId + ", 存款金额: " + interest + " 添加存款明细失败");
        }
    }

    @Override
    public BigDecimal getMonthInterest(Long userId) {
        return null;
    }

    @Override
    public List<DetailVO> getMonthInterestDetailList(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<BankMonthInterest> list = this.lambdaQuery().eq(BankMonthInterest::getUserId, userId).orderByDesc(BankMonthInterest::getCreateTime).list();
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(bankMonthInterest -> {
            DetailVO detailVO = new DetailVO();
            detailVO.setId(bankMonthInterest.getId());
            detailVO.setAmount(bankMonthInterest.getInterestCount());
            detailVO.setCreateTime(bankMonthInterest.getCreateTime());
            return detailVO;
        }).collect(Collectors.toList());
    }

    @Override
    public ResultVO<IPage<BankMonthInterest>> pageList(PageReq<BankMonthInterest> pageReq) {
        Users users = UserContext.get();
        Page<BankMonthInterest> page = new Page<>(pageReq.getPageNum(), pageReq.getPageSize());
        LambdaQueryWrapper<BankMonthInterest> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper
                .eq(BankMonthInterest::getUserId, users.getId())
                .orderByDesc(BankMonthInterest::getCreateTime);
        Page<BankMonthInterest> bankLoanInfoPage = baseMapper.selectPage(page, lambdaQueryWrapper);
        return ResultVO.success(bankLoanInfoPage);
    }
}
