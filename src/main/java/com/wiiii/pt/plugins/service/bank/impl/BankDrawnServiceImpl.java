package com.wiiii.pt.plugins.service.bank.impl;

import com.wiiii.pt.plugins.entity.BankDrawn;
import com.wiiii.pt.plugins.entity.DetailVO;
import com.wiiii.pt.plugins.mapper.BankDrawnMapper;
import com.wiiii.pt.plugins.service.bank.IBankDrawnService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 取款明细表 服务实现类
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Service
public class BankDrawnServiceImpl extends ServiceImpl<BankDrawnMapper, BankDrawn> implements IBankDrawnService {


    @Override
    public void addDrawnDetail(Long userId, BigDecimal drawnMana) {
        BankDrawn bankDrawn = new BankDrawn();
        bankDrawn.setUserId(userId);
        bankDrawn.setDrawnMana(drawnMana);
        this.save(bankDrawn);
    }

    @Override
    public List<DetailVO> getDrawnDetailList(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<BankDrawn> list = this.lambdaQuery().eq(BankDrawn::getUserId, userId).orderByDesc(BankDrawn::getCreateTime).list();
        if (!list.isEmpty()) {
            return list.stream().map(bankDrawn -> {
                DetailVO detailVO = new DetailVO();
                detailVO.setId(bankDrawn.getId());
                detailVO.setAmount(bankDrawn.getDrawnMana());
                detailVO.setCreateTime(bankDrawn.getCreateTime());
                return detailVO;
            }).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
