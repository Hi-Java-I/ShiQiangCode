package com.naiterui.ehp.bs.cms.modules.user.vo;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *      下拉药师信息
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-07-29 15:17
 * @since 1.0.0
 */
@Data
public class SelectPharmacistVO {

    @ApiModelProperty(value = "药师ID")
    private Long id;

    @ApiModelProperty(value = "药师姓名")
    private String name;

    @ApiModelProperty(value = "药师手机号")
    private String phone;

}
