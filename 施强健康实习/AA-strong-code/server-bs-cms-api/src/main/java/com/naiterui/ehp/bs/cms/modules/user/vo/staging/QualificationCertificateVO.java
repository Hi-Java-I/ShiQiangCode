package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 医师资格证 vo
 * @author 王泽浩
 * @since 1.0.0
 */
@Data
@ApiModel(value = "QualificationCertificateVO", description = "医师资格证 vo")
public class QualificationCertificateVO implements java.io.Serializable {

    private static final long serialVersionUID = 6829696401959750329L;

    /**
     * 职业资格证号
     */
    @ApiModelProperty(value = "资格证编号")
    private String quaNumber;

    @ApiModelProperty(value = "图片地址有序集合")
    private List<String> urls;

}
