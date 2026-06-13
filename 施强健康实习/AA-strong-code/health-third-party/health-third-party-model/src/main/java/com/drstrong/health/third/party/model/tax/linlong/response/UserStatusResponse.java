package com.drstrong.health.third.party.model.tax.linlong.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 19:34
 */
@Data
public class UserStatusResponse implements Serializable {
    private static final long serialVersionUID = -969359064093482236L;

    private String userName;

    private String idNo;

    private Integer tenantId;

    private Integer aicStatus;

    private Integer auditStatus;

    private Integer entrustConStatus;

    private BizConStatusModel bizConStatusModel;

    private String remarks;

    private String thirdAuthUrl;

    private String thirdAuthUrlRefresh;
}
