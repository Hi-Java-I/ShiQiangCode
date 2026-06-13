package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *    管理员账户密码
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-07-06 13:49
 * @since 1.0.0
 */
@Data
public class WarehouseManageVO {

    @ApiModelProperty(value = "账户")
    private String userName;

    @ApiModelProperty(value = "密码")
    private String password;
}
