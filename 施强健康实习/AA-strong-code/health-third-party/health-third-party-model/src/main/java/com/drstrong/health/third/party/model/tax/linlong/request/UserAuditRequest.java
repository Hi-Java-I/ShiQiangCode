package com.drstrong.health.third.party.model.tax.linlong.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/16 16:18
 */
@Data
public class UserAuditRequest implements Serializable {
    private static final long serialVersionUID = -310815276962354770L;

    @NotEmpty(message = "userName不能为空")
    private String userName;

    @NotEmpty(message = "mobile不能为空")
    private String mobile;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;

    @NotEmpty(message = "idFront不能为空")
    private String idFront;

    @NotEmpty(message = "idBack不能为空")
    private String idBack;

    private String bankNo;

    @NotEmpty(message = "facePic不能为空")
    private String facePic;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;
}
