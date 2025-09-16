package com.wiiii.pt.plugins.config.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

@EqualsAndHashCode(callSuper = true)
@Data
public class BankException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = -8523050713224068809L;

    private String msg;
    private int code = -1;

    public BankException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public BankException(String msg, Throwable e) {
        super(msg, e);
        this.msg = msg;
    }

    public BankException(String msg, int code) {
        super(msg);
        this.msg = msg;
        this.code = code;
    }

    public BankException(String msg, int code, Throwable e) {
        super(msg, e);
        this.msg = msg;
        this.code = code;
    }
}
