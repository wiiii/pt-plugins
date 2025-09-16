package com.wiiii.pt.plugins.common.req;

import lombok.Data;

@Data
public class PageReq<T> {

    private int pageNum = 1;

    private int pageSize = 10;

    private T condition;

}
