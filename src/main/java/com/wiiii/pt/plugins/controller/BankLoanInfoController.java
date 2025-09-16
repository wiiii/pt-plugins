package com.wiiii.pt.plugins.controller;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.BankLoanInfo;
import com.wiiii.pt.plugins.service.bank.IBankLoanInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@Slf4j
@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/bankLoanInfo")
public class BankLoanInfoController {

    private final IBankLoanInfoService bankLoanInfoService;


    @RequestMapping("add")
    public ResultVO<String> add(@RequestBody @Validated BankLoanInfo bankLoanInfo) {
        return bankLoanInfoService.add(bankLoanInfo);
    }

    /**
     * 分页查询
     *
     * @return
     */
    @RequestMapping("pageList")
    public ResultVO<IPage<BankLoanInfo>> pageList(@RequestBody PageReq<BankLoanInfo> pageReq) {
        return bankLoanInfoService.pageList(pageReq);
    }
}
