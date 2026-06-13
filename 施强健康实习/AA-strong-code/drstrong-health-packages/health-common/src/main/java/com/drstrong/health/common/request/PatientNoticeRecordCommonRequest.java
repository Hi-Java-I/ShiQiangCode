package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者工作台患者通知记录列表请求对象")
public class PatientNoticeRecordCommonRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("通知记录ID")
    @NotNull(message = "通知记录ID不能为空")
    private Long patientNoticeRecordId;

    @ApiModelProperty("currentUcUserId")
    private Long currentUcUserId;

    @ApiModelProperty("currentRole")
    private Integer currentRole;

}
