package com.wiiii.pt.plugins.service.nexus;

import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.entity.nexus.Shoutbox;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author wiiii
 * @since 2025-07-13
 */
public interface IShoutboxService extends IService<Shoutbox> {

    ResultVO<String> shout(Shoutbox shoutbox);


}
