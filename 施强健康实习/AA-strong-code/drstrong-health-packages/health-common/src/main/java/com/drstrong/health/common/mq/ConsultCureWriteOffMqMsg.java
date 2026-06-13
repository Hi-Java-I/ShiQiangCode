package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author lx
 * @date 2022/4/15 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultCureWriteOffMqMsg extends BaseMessage {
    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id")
    @NotNull(message = "患者不能为空")
    private Long ucPatientId;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id")
    @NotNull(message = "医生不能为空")
    private Long ucDoctorId;

    /**
     * 核销人用户中心id
     */
    @ApiModelProperty(value = "核销人用户中心id")
    @NotNull(message = "核销人用户中心id")
    private Long ucUserId;

    /**
     * 登录账号的用户类型
     */
    @ApiModelProperty(value = "登录账号的用户类型")
    private Integer role;

    /**
     * 复诊日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "复诊日期", required = true)
    @NotNull(message = "复诊日期不能为空")
    private String cancelReserveDate;

    /**
     * 核销源类型：1-扫码，2-问诊，3-健管工单，4-补充诊疗记录，5-续方
     */
    @ApiModelProperty(value = "核销源类型：1-扫码，2-问诊，3-健管工单，4-补充诊疗记录，5-续方")
    @NotNull(message = "来源渠道不能为空")
    private Integer sourceBusinessType;

    /**
     * 核销源业务id：扫码id，问诊id，工单id
     */
    @ApiModelProperty(value = "核销源业务id：扫码id，问诊id")
    @NotNull(message = "核销源业务id不能为空")
    private String sourceBusinessId;

    /**
     * 工单id
     */
    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.sourceBusinessId);
    }
}
