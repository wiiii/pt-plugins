package com.wiiii.pt.plugins.service.bank;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.BankLoanInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 银行-用户贷款信息表 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-04-26
 */
public interface IBankLoanInfoService extends IService<BankLoanInfo> {

    ResultVO<String> add(BankLoanInfo bankLoanInfo);

    void calculateLoanInterest();

    /**
     * 查询贷款信息
     *
     * @return
     */
    ResultVO<BankLoanInfo> show();


    /**
     * 分页查询贷款信息
     *
     * @param pageReq
     * @return
     */
    ResultVO<IPage<BankLoanInfo>> pageList(PageReq<BankLoanInfo> pageReq);
}
