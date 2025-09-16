package com.wiiii.pt.plugins.common.enums;

/**
 * @description: 
 * @author wiiii
 * @date 2025/6/7 18:02
 * @version 1.0
 */
public enum LoanInfoStatusEnum implements EnumInterface{

    NORMAL("01", "正常"),

    OVERDUE("02", "逾期"),

    SETTLED("03", "结清"),
    ;

    private String code;
    private String name;


    LoanInfoStatusEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
