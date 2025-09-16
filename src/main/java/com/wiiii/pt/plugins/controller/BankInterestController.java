package com.wiiii.pt.plugins.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.BankInterest;
import com.wiiii.pt.plugins.service.bank.IBankInterestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 用户利息结算明细表 前端控制器
 * </p>
 *
 * @author Dope
 * @since 2025-03-05
 */
@Slf4j
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/bankInterest")
public class BankInterestController {

    private final IBankInterestService bankInterestService;

    /**
     * 分页查询利息信息
     *
     * @param pageReq
     * @return
     */
    @RequestMapping("pageList")
    public ResultVO<IPage<BankInterest>> pageList(@RequestBody PageReq<BankInterest> pageReq) {
        return bankInterestService.pageList(pageReq);
    }


}
