package com.wiiii.pt.plugins.service.lucky;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.lucky.PluginsPrizeReceiptRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wiiii.pt.plugins.entity.nexus.vo.PluginsPrizeReceiptRecordVo;

/**
 * <p>
 * 奖品领取记录表 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-07-02
 */
public interface IPluginsPrizeReceiptRecordService extends IService<PluginsPrizeReceiptRecord> {

    ResultVO<String> add(PluginsPrizeReceiptRecord pluginsPrizeReceiptRecord);


    ResultVO<String> getReward();

    ResultVO<String> join();

    ResultVO<IPage<PluginsPrizeReceiptRecordVo>> getRecordsByPage(PageReq<PluginsPrizeReceiptRecordVo> pageReq);

    void calculateEveryDayPrizeReceiptRecord();

    ResultVO<Integer> getCountJoin();

}
