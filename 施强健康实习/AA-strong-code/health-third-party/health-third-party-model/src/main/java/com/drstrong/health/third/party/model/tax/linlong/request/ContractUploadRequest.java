package com.drstrong.health.third.party.model.tax.linlong.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 14:48
 */
@Data
public class ContractUploadRequest implements Serializable {
    private static final long serialVersionUID = -1198882106114575235L;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;

    private Integer contractTemplateId;

    @NotEmpty(message = "contractTemplateCode不能为空")
    private String contractTemplateCode;

    @NotEmpty(message = "userName不能为空")
    private String fileUrl;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;

    private String text;

    private String userName;
}
