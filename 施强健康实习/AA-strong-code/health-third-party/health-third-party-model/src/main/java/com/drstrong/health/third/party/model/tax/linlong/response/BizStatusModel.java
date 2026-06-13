package com.drstrong.health.third.party.model.tax.linlong.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 20:41
 */
@Data
public class BizStatusModel implements Serializable {
    private static final long serialVersionUID = 4830026004763913920L;

    private Integer status;

    private String message;

    private Integer code;

    private String codeDesc;

    private String idNo;
}
