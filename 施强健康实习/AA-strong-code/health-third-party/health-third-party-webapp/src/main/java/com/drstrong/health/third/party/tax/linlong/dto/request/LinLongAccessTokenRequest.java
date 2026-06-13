package com.drstrong.health.third.party.tax.linlong.dto.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 15:14
 */
@Data
public class LinLongAccessTokenRequest extends LinLongRequest implements Serializable {
    private static final long serialVersionUID = 636361158865678900L;

    private String signature;

    private String timeStamp;
}
