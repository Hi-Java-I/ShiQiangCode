package com.drstrong.health.common.request.cure;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("确认咨询预约")
public class ConfirmConsultReservationRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("操作人ucId")
    private Long operatorId;

    @ApiModelProperty("操作人角色")
    private Integer role;

    @ApiModelProperty("确认时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date confirmTime;

    @ApiModelProperty("问诊Id")
    @NotNull(message = "问诊Id不能为空")
    private Long consultId;

    @ApiModelProperty("预约信息Id")
    private Long consultReservationInfoId;

    @ApiModelProperty("完成情况")
    private Integer completionStatus;

    @ApiModelProperty("补充说明")
    private String additionalNotes;
}
