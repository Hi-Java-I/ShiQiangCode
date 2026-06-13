package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author zth
 * @Date 2025/01/24/17:29
 */
@Data
public class CompleteReserveDetailResponse {
    @ApiModelProperty("预约单Id")
    private Long reserveId;
    @ApiModelProperty("患者名")
    private String patientName;
    @ApiModelProperty("预约时间")
    private String reserveDate;
    @ApiModelProperty("核销单号")
    private String reserveSn;
    @ApiModelProperty("预约主键id")
    private String sourceBusinessId;
    @ApiModelProperty("预约来源")
    private String sourceBusinessType;
    @ApiModelProperty("复诊行为")
    private String sourceBusinessTypeName;
    @ApiModelProperty("核销时间")
    private String createdAt;
    @ApiModelProperty("后续复诊时间")
    private String followUpReserveDates;
    @ApiModelProperty("预约表创建人的角色")
    private Integer createdAccountType;
}
