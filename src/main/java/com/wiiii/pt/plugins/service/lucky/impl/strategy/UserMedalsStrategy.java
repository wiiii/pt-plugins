package com.wiiii.pt.plugins.service.lucky.impl.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wiiii.pt.plugins.common.constant.ConstantUtils;
import com.wiiii.pt.plugins.common.enums.PrizeTypeEnum;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.entity.lucky.Medals;
import com.wiiii.pt.plugins.entity.lucky.UserMedals;
import com.wiiii.pt.plugins.mapper.MedalsMapper;
import com.wiiii.pt.plugins.mapper.UserMedalsMapper;
import com.wiiii.pt.plugins.service.lucky.DrawStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserMedalsStrategy implements DrawStrategy {

    private static final String LOG_DRAW_START = "用户{}抽奖，获得{}枚勋章";

    private static final String LOG_DRAW_SUCCESS = "用户{}抽奖，获得{}勋章成功";

    private final UserMedalsMapper userMedalsMapper;

    private final MedalsMapper medalsMapper;

    private final MagicValueStrategy magicValueStrategy;


    @Override
    public PrizeTypeEnum getType() {
        return PrizeTypeEnum.USER_MEDALS;
    }


    public void draw(Users user, Long value) {
        log.info(LOG_DRAW_START, user.getId(), value);

        LocalDateTime now = LocalDateTime.now();

        // 查询用户当前拥有的勋章ID集合
        List<UserMedals> userMedals = getUserMedalsByUid(user.getId());
        Set<Integer> medalIds = userMedals.stream()
                .map(UserMedals::getMedalId)
                .collect(Collectors.toSet());

        // 查询所有展示的勋章
        List<Medals> medalsList = getAllDisplayedMedals();

        handleUserMedals(user, now, medalsList, medalIds);
    }

    public List<UserMedals> getUserMedalsByUid(Long uid) {
        LambdaQueryWrapper<UserMedals> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserMedals::getUid, uid);
        queryWrapper.select(UserMedals::getUid, UserMedals::getMedalId, UserMedals::getExpireAt);
        return userMedalsMapper.selectList(queryWrapper);
    }

    public List<Medals> getAllDisplayedMedals() {
        LambdaQueryWrapper<Medals> medalsLambdaQueryWrapper = new LambdaQueryWrapper<>();
        medalsLambdaQueryWrapper.eq(Medals::getDisplayOnMedalPage, "1")
                .eq(Medals::getGetType, 1);
        return medalsMapper.selectList(medalsLambdaQueryWrapper);
    }

    public void handleUserMedals(Users user, LocalDateTime now, List<Medals> medalsList, Set<Integer> medalIds) {
        Medals newMedal = medalsList.stream()
                .filter(x -> !medalIds.contains(x.getId().intValue()))
                .min((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                .orElse(null);

        if (newMedal != null) {
            insertUserMedal(user, newMedal, now);
        } else {
            magicValueStrategy.draw(user, ConstantUtils.L_100000);
        }
    }

    public void insertUserMedal(Users user, Medals medal, LocalDateTime now) {
        UserMedals userMedal = new UserMedals();
        userMedal.setUid(user.getId().intValue());
        userMedal.setMedalId(medal.getId().intValue());
        userMedal.setCreatedAt(now);
        userMedal.setUpdatedAt(now);
        userMedal.setStatus(0);

        int result = userMedalsMapper.insert(userMedal);
        if (result > 0) {
            log.info(LOG_DRAW_SUCCESS, user.getId(), medal.getId());
        } else {
            log.error("插入勋章记录失败，用户ID: {}, 勋章ID: {}", user.getId(), medal.getId());
        }
    }

}
