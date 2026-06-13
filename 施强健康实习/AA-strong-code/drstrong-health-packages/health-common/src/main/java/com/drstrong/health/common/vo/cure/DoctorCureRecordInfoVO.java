package com.drstrong.health.common.vo.cure;

import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description DoctorCureRecordInfoVO
 * @since 2025/9/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("医生端问诊记录信息")
public class DoctorCureRecordInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("问诊ID")
    private Long id;

    @ApiModelProperty("问诊开始时间")
    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private LocalDateTime startTime;

    @ApiModelProperty("1-未接诊,2-进行中,3-已完成,4-超时退款")
    private Integer status;

    @ApiModelProperty("退款标识 0-未退款 1-退款")
    private Integer refundStatus;

    @ApiModelProperty("问诊费用")
    private BigDecimal price;

    @ApiModelProperty("患者ucid")
    private Long patientUcId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别")
    private Integer patientGender;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;

    @ApiModelProperty("群聊ID")
    private String groupId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("咨询类型")
    private Integer consultType;
}
