package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;


/**
 * 处方实例推送request
 *
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionInstancePushReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方实例父编号")
    private String preInstanceParentSn;

    @ApiModelProperty("处方实例父ID")
    private Long preInstanceParentId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生UC_ID")
    private Long ucDoctorId;

    @ApiModelProperty("是否强制推荐")
    private Boolean force;

    @ApiModelProperty("问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "医生免签授权状态")
    private Integer authorizeSign;

    @ApiModelProperty(value = "内部发送使用", hidden = true)
    private Boolean combinationSend;

    @ApiModelProperty("外部组合发送")
    private Boolean externalCombinationSend;

    @ApiModelProperty(value = "联合处方", hidden = true)
    private Boolean unionPrescriptionSend;

    @ApiModelProperty("处方实例ID")
    private Long recomId;

    @ApiModelProperty("有效期")
    private Date expireAt;

    @ApiModelProperty(value = "推荐方模板编号列表")
    private List<String> recomTemplateSnList;

    @ApiModelProperty(value = "处方审核版本兼容", hidden = true)
    private String preAuditVersion;

    @ApiModelProperty(value = "是否为自动续方")
    private Boolean autoRequire = Boolean.FALSE;
}
