package com.drstrong.health.assistant.cycle.msg;

import com.drstrong.health.common.mq.BaseMessage;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2024/11/13 09:23
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("开启全病程周期的 MQ 消息体")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class StopDiseaseCourseCycleMqMsg extends BaseMessage implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("患者ucId")
    @NotNull(message = "患者ucId不能为空")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    @NotNull(message = "医生ucId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("业务发生时间，格式 yyyy-MM-dd HH:mm:ss")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "业务发生时间不能为空")
    private Date businessTime;

    @ApiModelProperty("业务类型,参照 DiseaseCourseCycleBusinessTypeEnum")
    @NotNull(message = "业务类型不能为空")
    private Integer businessType;

    @ApiModelProperty("具体业务来源")
    @NotNull(message = "业务来源信息不能为空")
    private CureReserveInfoMsg cureReserveInfoMsg;
}
