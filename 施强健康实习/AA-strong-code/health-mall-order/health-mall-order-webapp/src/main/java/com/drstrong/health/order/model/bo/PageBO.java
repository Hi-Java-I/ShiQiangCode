package com.drstrong.health.order.model.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/16 16:16
 */
@Data
public class PageBO implements Serializable {
    private static final long serialVersionUID = -490455253583537781L;

    private Integer pageNo;

    private Integer pageSize;
}
