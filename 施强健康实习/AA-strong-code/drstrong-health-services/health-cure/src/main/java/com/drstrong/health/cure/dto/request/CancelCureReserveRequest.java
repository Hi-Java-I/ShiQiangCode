package com.drstrong.health.cure.dto.request;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NonNull;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName CancelCureReserveRequest
 * @Description
 * @Author xuchenkang
 * @Date 2024/4/8 13:51
 */
@Data
@ApiModel(value = "CancelCureReserveRequest", description = "核销预约单参数")
public class CancelCureReserveRequest implements Serializable {
    private static final long serialVersionUID = 202404081353523523L;

    @ApiModelProperty(value = "患者id")
    @NotNull(message = "患者不能为空")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生id")
    @NotNull(message = "医生不能为空")
    private Long ucDoctorId;

    @ApiModelProperty(value = "核销人用户中心id")
    @NotNull(message = "核销人用户中心id")
    private Long ucUserId;

    @ApiModelProperty(value = "登录账号的用户类型")
    private Integer role;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "复诊日期", required = true)
    @NotNull(message = "复诊日期不能为空")
    private String cancelReserveDate;

    @ApiModelProperty(value = "核销源类型：1-扫码，2-问诊")
    @NotNull(message = "来源渠道不能为空")
    private Integer sourceBusinessType;

    @ApiModelProperty(value = "核销源业务id：扫码id，问诊id")
    @NotNull(message = "核销源业务id不能为空")
    private String sourceBusinessId;

    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "有预约单id，就核销当前预约单")
    private Long cancelReserveId;



    /****************************************专门为核销预约单设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "线下病历")
    private PatientDiseaseDTO patientDisease;

    @ApiModelProperty(value = "处方")
    private MedicationRecommendDTO recom;

    /****************************************专门为复诊提醒工单质检场景设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "是否取消自动完成/失效工单逻辑")
    private Boolean completeOrInvalidWorkOrder = Boolean.TRUE;

}
