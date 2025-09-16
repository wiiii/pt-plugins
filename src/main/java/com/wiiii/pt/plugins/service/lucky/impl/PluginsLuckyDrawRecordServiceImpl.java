package com.wiiii.pt.plugins.service.lucky.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.PluginsLuckyDrawRecord;
import com.wiiii.pt.plugins.entity.lucky.vo.PluginsLuckyDrawRecordVo;
import com.wiiii.pt.plugins.mapper.PluginsLuckyDrawRecordMapper;
import com.wiiii.pt.plugins.service.lucky.IPluginsLuckyDrawRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.utils.UserContext;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 抽奖记录表 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-05-24
 */
@Service
public class PluginsLuckyDrawRecordServiceImpl extends ServiceImpl<PluginsLuckyDrawRecordMapper, PluginsLuckyDrawRecord> implements IPluginsLuckyDrawRecordService {

    @Override
    public ResultVO<IPage<PluginsLuckyDrawRecordVo>> getRecordsByPage(PageReq<PluginsLuckyDrawRecordVo> pageReq) {
        Users user = UserContext.get();
        // 构建分页对象
        Page<PluginsLuckyDrawRecord> page = new Page<>(pageReq.getPageNum(), pageReq.getPageSize());

        // 查询数据（可加查询条件）
        LambdaQueryWrapper<PluginsLuckyDrawRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PluginsLuckyDrawRecord::getUserId, user.getId());
        wrapper.orderByDesc(PluginsLuckyDrawRecord::getCreateTime);

        // 执行分页查询
        Page<PluginsLuckyDrawRecord> recordPage = this.page(page, wrapper);

        // 转换为 VO 分页对象
        Page<PluginsLuckyDrawRecordVo> voPage = (Page<PluginsLuckyDrawRecordVo>) recordPage.convert(record -> {
            PluginsLuckyDrawRecordVo vo = new PluginsLuckyDrawRecordVo();
            // 逐个赋值字段（或使用 BeanUtils.copyProperties 等工具类）
            BeanUtils.copyProperties(record, vo);
            // 其他字段...
            return vo;
        });
        return ResultVO.success(voPage);
    }

}
