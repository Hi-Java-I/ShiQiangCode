package com.drstrong.health.third.party.model.tax.linlong.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 15:38
 */
@Data
public class UserContractListQueryRequest implements Serializable {
    private static final long serialVersionUID = 232398358376163420L;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;

    @NotEmpty(message = "userName不能为空")
    private String idNo;

    @NotEmpty(message = "userName不能为空")
    private String userName;
}
