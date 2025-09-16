package com.wiiii.pt.plugins.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wiiii.pt.plugins.entity.vo.BankDepositAndDrawnVo;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
public interface SuperBankMapper extends BaseMapper<BankDepositAndDrawnVo> {

    IPage<BankDepositAndDrawnVo> getDepositAndDrawnRecordsByPage(Page<BankDepositAndDrawnVo> page,
                                                                 BankDepositAndDrawnVo condition);


}

