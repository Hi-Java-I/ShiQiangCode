package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author xck
 * @date 2022/4/15 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LeTaoTaskRemoteMqMsg extends BaseMessage {

    @ApiModelProperty(value = "预约单ID")
    private Long reserveId;

    @ApiModelProperty(value = "预约订单号")
    private String reserveSn;

    @ApiModelProperty(value = "操作人id")
    private Long operatorId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("预约日期")
    private Date reserveDate;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.reserveSn);
    }
}
