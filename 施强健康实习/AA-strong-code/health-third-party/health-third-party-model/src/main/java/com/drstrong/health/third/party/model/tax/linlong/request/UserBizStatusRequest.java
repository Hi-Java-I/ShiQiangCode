package com.drstrong.health.third.party.model.tax.linlong.request;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 20:39
 */
@Data
public class UserBizStatusRequest implements Serializable {
    private static final long serialVersionUID = 6316869562889672846L;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;
}
