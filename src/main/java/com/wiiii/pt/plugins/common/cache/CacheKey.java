package com.wiiii.pt.plugins.common.cache;

public interface CacheKey {
    // 创建账号key
    String CREATE_ACCOUNT_KEY = "create_account_key_%s";
    // 存款key
    String DEPOSIT_KEY = "deposit_key_%s";
    // 提款key
    String DRAWN_KEY = "drawn_key_%s";

    /**
     * 贷款key
     */
    String LOAN_INFO = "LOAN_INFO:%s";

    /**
     * 银行统计信息
     */
    String BANK_STAT_INFO = "BANK:STAT:INFO";
}
