package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
@Data
@ApiModel(value = "IdCardVO", description = "医生身份证信息 vo")
public class IdCardVO  implements java.io.Serializable {

    private static final long serialVersionUID = -6270424004742086891L;

    /**
     * 身份证号
     */
    @ApiModelProperty(value = "身份证号")
    private String number;

    /**
     * 图片地址有序集合：<code>urls</code>
     */
    @ApiModelProperty(value = "图片地址有序集合")
    private List<String> urls;

}
