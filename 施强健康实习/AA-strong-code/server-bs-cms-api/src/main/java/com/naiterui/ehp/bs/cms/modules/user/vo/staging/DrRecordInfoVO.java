package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 医生备案信息查看 vo
 * @author 王泽浩
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "DrRecordInfoVO", description = "医生备案信息查看 vo")
public class DrRecordInfoVO implements java.io.Serializable {
    private static final long serialVersionUID = -8391574352174666290L;

    /**
     * 身份证信息
     */
    @ApiModelProperty(value = "身份证信息")
    private IdCardVO idCard;

    /**
     * 医师资格证
     */
    @ApiModelProperty(value = "医师资格证")
    private QualificationCertificateVO qualificationCertificate;

    /**
     * 职称证书
     */
    @ApiModelProperty(value = "职称证书")
    private String titleCertificateUrl;

}
