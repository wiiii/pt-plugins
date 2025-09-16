package com.wiiii.pt.plugins.service.bank.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wiiii.pt.plugins.common.ResultVO;
import com.wiiii.pt.plugins.common.cache.CacheKey;
import com.wiiii.pt.plugins.common.enums.LoanInfoStatusEnum;
import com.wiiii.pt.plugins.common.req.PageReq;
import com.wiiii.pt.plugins.config.exception.BankException;
import com.wiiii.pt.plugins.entity.BankConfig;
import com.wiiii.pt.plugins.entity.BankLoanInfo;
import com.wiiii.pt.plugins.entity.BankUserDetail;
import com.wiiii.pt.plugins.entity.Users;
import com.wiiii.pt.plugins.mapper.BankLoanInfoMapper;
import com.wiiii.pt.plugins.service.bank.IBankConfigService;
import com.wiiii.pt.plugins.service.bank.IBankLoanInfoService;
import com.wiiii.pt.plugins.service.bank.IBankUserDetailService;
import com.wiiii.pt.plugins.service.bank.IUsersService;
import com.wiiii.pt.plugins.utils.DateUtil;
import com.wiiii.pt.plugins.utils.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 银行-用户贷款信息表 服务实现类
 * </p>
 *
 * @author wiiii
 * @since 2025-04-26
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BankLoanInfoServiceImpl extends ServiceImpl<BankLoanInfoMapper, BankLoanInfo> implements IBankLoanInfoService {

    private final IUsersService usersService;

    private final IBankConfigService bankConfigService;

    private final IBankUserDetailService bankUserDetailService;

    private final RedissonClient redissonClient;

    @Override
    @Transactional
    public ResultVO<String> add(BankLoanInfo bankLoanInfo) {
        String lockKey = String.format(CacheKey.LOAN_INFO, bankLoanInfo.getUserId());
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 尝试获取锁，最多等待1秒，持有时间为10秒
            if (!lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                return ResultVO.errorMsg("请勿频繁操作!");
            }
            log.info("新增贷款入参:{}", JSONUtil.toJsonStr(bankLoanInfo));
            Users users = UserContext.get();
            long userId = users.getId();
            bankLoanInfo.setUserId(userId);
            BigDecimal loanAmt = bankLoanInfo.getLoanAmt();
            Users one = usersService.lambdaQuery().eq(Users::getId, userId).one();
            BigDecimal seedbonus = one.getSeedbonus();
            if (seedbonus.compareTo(BigDecimal.ZERO) <= 0) {
                return ResultVO.errorMsg("当前魔力不足,不允许贷款!");
            }
            BigDecimal seedPoints = one.getSeedPoints();
            BigDecimal multiply = seedPoints.multiply(new BigDecimal("3"));
            // 贷款金额必须小于3倍做种积分
            if (loanAmt.compareTo(multiply) > 0) {
                return ResultVO.errorMsg("当前做种积分:{},最多只能贷款:{}", seedPoints, multiply);
            }
            BankLoanInfo bankLoanInfo1 = this.lambdaQuery()
                    .eq(BankLoanInfo::getUserId, bankLoanInfo.getUserId())
                    .in(BankLoanInfo::getLoanStatus,
                            LoanInfoStatusEnum.NORMAL.getCode(),
                            LoanInfoStatusEnum.OVERDUE.getCode())
                    .one();
            if (!ObjectUtils.isEmpty(bankLoanInfo1)) {
                return ResultVO.errorMsg("您已存在一条贷款记录,贷款日期:{},贷款金额:{}。",
                        bankLoanInfo1.getLoanStartDate(),
                        bankLoanInfo1.getLoanAmt());
            }

            BankConfig bankConfig = bankConfigService.lambdaQuery().one();
            if (bankConfig == null) {
                return ResultVO.errorMsg("银行配置信息为空。请联系管理员先配置!");
            }

            BigDecimal initMana = bankConfig.getInitMana();
            if (initMana.compareTo(loanAmt) < 0) {
                return ResultVO.errorMsg("银行当前魔力池不够,请联系管理员补充魔力!");
            }
            String loanTerm = bankLoanInfo.getLoanTerm();
            String loanStartDate = DateUtil.formatDate(LocalDate.now());
            String loanEndDate = DateUtil.formatDate(LocalDate.now().plusMonths(Long.parseLong(loanTerm)));
            bankLoanInfo.setLoanStartDate(loanStartDate);
            bankLoanInfo.setLoanEndDate(loanEndDate);
            bankLoanInfo.setLoanStatus(LoanInfoStatusEnum.NORMAL);
            boolean save = save(bankLoanInfo);
            if (save) {
                // 保存成功后更新银行魔力池
                BigDecimal subtract = initMana.subtract(loanAmt);
                bankConfig.setInitMana(subtract);
                bankConfigService.updateById(bankConfig);
                // 更新客户贷款信息
                bankUserDetailService
                        .lambdaUpdate()
                        .setSql("loan_mana = loan_mana + " + loanAmt)
                        .eq(BankUserDetail::getUserId, userId)
                        .update();
                // 更新用户魔力
                usersService
                        .lambdaUpdate()
                        .setSql("seedbonus = seedbonus + " + loanAmt)
                        .eq(Users::getId, userId)
                        .update();
                return ResultVO.success("贷款新增成功!");
            } else {
                return ResultVO.errorMsg("贷款新增失败");
            }
        } catch (Exception e) {
            log.error("取款操作失败", e);
            throw new BankException("系统繁忙，请稍后再试");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 计算每天的贷款利息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateLoanInterest() {
        try {
            // 获取银行配置
            BankConfig bankConfig = bankConfigService.lambdaQuery().one();
            if (ObjectUtils.isEmpty(bankConfig)) {
                log.error("请先进行银行配置初始化!");
                return;
            }
            BigDecimal interestRate = bankConfig.getInterestRate();
            // 查询出所有的未结清的借据信息
            List<BankLoanInfo> list = this.lambdaQuery().in(BankLoanInfo::getLoanStatus, LoanInfoStatusEnum.NORMAL,
                    LoanInfoStatusEnum.OVERDUE).list();
            if (CollectionUtils.isEmpty(list)) {
                log.info("当前需要计算利息的贷款信息为空");
                return;
            }
            log.info("<=================开始计算贷款利息:{}=================>", DateUtil.getNowDateTimeStr());
            for (BankLoanInfo bankLoanInfo : list) {
                String loanEndDate = bankLoanInfo.getLoanEndDate();
                BigDecimal loanAmt = bankLoanInfo.getLoanAmt();
                Long userId = bankLoanInfo.getUserId();
                BigDecimal loanInterest = bankLoanInfo.getLoanInterest() == null ? BigDecimal.ZERO : bankLoanInfo.getLoanInterest();
                // 借据结束时结算利息
                BigDecimal divisor = interestRate.divide(new BigDecimal("36500"), 6, RoundingMode.HALF_UP);
                // 当天的贷款利息
                BigDecimal interestToday = loanAmt.multiply(divisor);
                loanInterest = loanInterest.add(interestToday).setScale(1, RoundingMode.HALF_UP);
                log.info("<=================开始计算用户:{},截止到今日的贷款利息总和:{}=================>", userId, loanInterest);
                if (LocalDate.now().isEqual(DateUtil.parseDate(loanEndDate))) {
                    // 扣除魔力
                    log.info("开始更新用户:{},当前利息:{}", userId, loanInterest);
                    Users one = usersService.lambdaQuery().eq(Users::getId, userId).one();
                    BigDecimal seedbonus = one.getSeedbonus();
                    BigDecimal loanTotal = loanInterest.add(loanAmt);
                    BigDecimal seedPoints = one.getSeedPoints();
                    // 魔力不够, 扣除做种积分
                    log.info("用户:{},当前魔力:{},总还款:{},做种积分:{}", userId, seedbonus, loanTotal, seedPoints);
                    if (seedbonus.compareTo(loanTotal) < 0) {
                        log.info("用户:{},当前魔力不足:{},总还款:{},做种积分:{}", userId, seedbonus, loanTotal, seedPoints);
                        one.setSeedbonus(BigDecimal.ZERO);
                        BigDecimal decimal = loanTotal.subtract(seedbonus);
                        BigDecimal subtract = seedPoints.subtract(decimal);
                        one.setSeedPoints(subtract);
                    } else {
                        one.setSeedbonus(seedbonus.subtract(loanTotal));
                    }
                    usersService.updateById(one);
                    log.info("结束更新用户:{},当前利息:{}", userId, loanInterest);

                    // 增加银行魔力值
                    log.info("开始更新银行魔力池,当前魔力池总计为:{}", bankConfig.getInitMana());
                    LambdaUpdateWrapper<BankConfig> wrapper = new LambdaUpdateWrapper<>();
                    wrapper.eq(BankConfig::getId, bankConfig.getId());
                    wrapper.set(BankConfig::getInitMana, bankConfig.getInitMana().add(loanTotal));
                    bankConfigService.update(wrapper);
                    log.info("结束更新银行魔力池,当前魔力池总计为:{}", bankConfig.getInitMana().add(loanTotal));

                    // 更新用户贷款信息
                    BankUserDetail bankUserDetail = bankUserDetailService.lambdaQuery().eq(BankUserDetail::getUserId, userId).one();
                    log.info("开始更新用户:{},贷款信息,:{}", bankUserDetail.getUserId(), bankUserDetail.getLoanMana());
                    bankUserDetail.setLoanMana(BigDecimal.ZERO);
                    bankUserDetailService.updateById(bankUserDetail);
                    log.info("结束更新用户:{},贷款信息,:{}", bankUserDetail.getUserId(), bankUserDetail.getLoanMana());

                    // 更新当前贷款信息为已结清
                    bankLoanInfo.setLoanStatus(LoanInfoStatusEnum.SETTLED);
                }
                bankLoanInfo.setLoanInterest(loanInterest);
                this.updateById(bankLoanInfo);
                log.info("<=================结束计算用户:{},截止到今日的贷款利息总和:{}=================>", userId, loanInterest);
            }
            log.info("<=================结束计算贷款利息:{}=================>", DateUtil.getNowDateTimeStr());
        } catch (Exception e) {
            e.printStackTrace();
            log.error("计算利息失败:{}", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new BankException("利息计算失败!联系管理员!");
        }

    }

    @Override
    public ResultVO<BankLoanInfo> show() {
        Users users = UserContext.get();
        Long id = users.getId();
        BankLoanInfo one = lambdaQuery()
                .eq(BankLoanInfo::getUserId, id)
                .in(BankLoanInfo::getLoanStatus,
                        LoanInfoStatusEnum.NORMAL,
                        LoanInfoStatusEnum.OVERDUE).one();
        return ResultVO.success(one);
    }


    @Override
    public ResultVO<IPage<BankLoanInfo>> pageList(PageReq<BankLoanInfo> pageReq) {
        Users users = UserContext.get();
        Page<BankLoanInfo> page = new Page<>(pageReq.getPageNum(), pageReq.getPageSize());
        LambdaQueryWrapper<BankLoanInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper
                .eq(BankLoanInfo::getUserId, users.getId())
                .orderByDesc(BankLoanInfo::getCreateTime);
        Page<BankLoanInfo> bankLoanInfoPage = baseMapper.selectPage(page, lambdaQueryWrapper);
        return ResultVO.success(bankLoanInfoPage);
    }
}
