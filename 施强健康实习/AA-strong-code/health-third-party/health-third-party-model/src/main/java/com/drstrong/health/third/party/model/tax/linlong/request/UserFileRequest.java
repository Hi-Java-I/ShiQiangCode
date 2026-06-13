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
public class UserFileRequest implements Serializable {
    private static final long serialVersionUID = -1198882106114575235L;
    @NotEmpty(message = "userName不能为空")
    private String userName;

    @NotEmpty(message = "idNo不能为空")
    private String idNo;

    @NotEmpty(message = "file")
    private String file;

    @NotNull(message = "tenantId不能为空")
    private Integer tenantId;
}
