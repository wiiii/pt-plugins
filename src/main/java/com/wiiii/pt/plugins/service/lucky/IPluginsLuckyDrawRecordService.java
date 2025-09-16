package com.wiiii.pt.plugins.service.lucky;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyDrawRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wiiii.pt.plugins.entity.lucky.vo.PluginsLuckyDrawRecordVo;

/**
 * <p>
 * 抽奖记录表 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
public interface IPluginsLuckyDrawRecordService extends IService<PluginsLuckyDrawRecord> {


    ResultVO<IPage<PluginsLuckyDrawRecordVo>> getRecordsByPage(PageReq<PluginsLuckyDrawRecordVo> pageReq);

}
