package com.drstrong.health.common.request.cure;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName CureReserveWriteOffAndCancelRequest
 * @Description 先核销再取消预约单实体类
 * @Author xuchenkang
 * @Date 2024/8/14 20:00
 */
@Data
public class CureReserveWriteOffAndCancelRequest implements Serializable {
    private static final long serialVersionUID = 202408142001523523L;

    @ApiModelProperty(value = "患者id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "核销人用户中心id")
    private Long ucUserId;

    @ApiModelProperty(value = "登录账号的用户类型")
    private Integer role;

    @ApiModelProperty(value = "核销源类型：1-扫码，2-问诊")
    private Integer sourceBusinessType;

    @ApiModelProperty(value = "核销源业务id：扫码id，问诊id")
    private String sourceBusinessId;

    /****************************************专门为核销预约单设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "线下病历")
    private PatientDiseaseDTO patientDisease;

    @ApiModelProperty(value = "处方")
    private MedicationRecommendDTO recom;

    /****************************************专门为复诊提醒工单质检场景设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "是否取消自动完成/失效工单逻辑")
    private Boolean completeOrInvalidWorkOrder = Boolean.TRUE;


}
