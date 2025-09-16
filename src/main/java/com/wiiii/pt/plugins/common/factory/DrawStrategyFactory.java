package com.wiiii.pt.plugins.common.factory;

import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class DrawStrategyFactory {

    private final Map<PrizeTypeEnum, DrawStrategy> strategyMap = new EnumMap<>(PrizeTypeEnum.class);

    public DrawStrategyFactory(@Autowired List<DrawStrategy> strategies) {
        for (DrawStrategy strategy : strategies) {
            PrizeTypeEnum type = strategy.getType(); // 假设策略类提供一个方法返回对应的 PrizeTypeEnum
            strategyMap.put(type, strategy);
        }
    }

    public DrawStrategy getStrategy(PrizeTypeEnum type) {
        DrawStrategy strategy = strategyMap.get(type);
        if (strategy == null) {
            log.error("获取策略{}", type);
            throw new IllegalArgumentException("不支持的抽奖类型");
        }
        return strategy;
    }
}
