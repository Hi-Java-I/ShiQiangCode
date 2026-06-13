package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 医生资质信息VO
 *
 * @author 王泽浩
 * @since 1.0.0
 */
@Data
@ApiModel(value = "MedicalLicenseVO", description = "医生资质信息 VO")
public class MedicalLicenseVO  implements java.io.Serializable {

    private static final long serialVersionUID = -8540982402633413447L;

    /**
     * 职业资格证号
     */
    @ApiModelProperty(value = "医生执业证号")
    private String licenseNumber;

    /**
     * 图片地址有序集合：<code>urls</code>
     */
    @ApiModelProperty(value = "图片地址有序集合")
    private List<String> urls;

}
