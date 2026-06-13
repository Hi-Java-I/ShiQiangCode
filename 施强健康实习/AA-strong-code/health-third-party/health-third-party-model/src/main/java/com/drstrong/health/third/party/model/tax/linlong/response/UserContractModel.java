package com.drstrong.health.third.party.model.tax.linlong.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 15:40
 */
@Data
public class UserContractModel implements Serializable {
    private static final long serialVersionUID = -6250512926282676192L;

    private Long signTime;

    private Long createTime;

    private String contractUrl;

    private String contractTemplateCode;

    private Integer contractType;

    private String contractNo;

    private String contractName;

    private String contractFrom;

    private String contractTo;

    private Integer tenantId;
}
