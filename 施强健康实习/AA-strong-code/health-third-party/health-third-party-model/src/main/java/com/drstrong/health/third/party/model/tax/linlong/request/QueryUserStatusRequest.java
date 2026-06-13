package com.drstrong.health.third.party.model.tax.linlong.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/16 14:02
 */
@Data
public class QueryUserStatusRequest implements Serializable {
    private static final long serialVersionUID = 5943456150075018274L;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;

    @NotEmpty(message = "userName不能为空")
    private String userName;
}
