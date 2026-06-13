package com.drstrong.health.third.party.model.tax.linlong.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 15:27
 */
@Data
public class ContractApplyRequest implements Serializable {
    private static final long serialVersionUID = 8903676866082117453L;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;

    private Integer contractType;

    private Integer contractTemplateId;

    @NotEmpty(message = "contractTemplateCode不能为空")
    private String contractTemplateCode;

    @NotEmpty(message = "userName不能为空")
    private String userName;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;

    private String contractFrom;

    private String contractTo;
}
