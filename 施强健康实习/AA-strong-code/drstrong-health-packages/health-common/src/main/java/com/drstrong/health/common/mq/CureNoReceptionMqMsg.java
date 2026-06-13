package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zkp
 * @since 2023/02/06
 * 15min医生未接诊系统消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CureNoReceptionMqMsg extends BaseMessage {

    @ApiModelProperty("问诊")
    private Long consultId;

    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("群id")
    private String groupId;

    @Override
    public String getSerialNumber() {
        return this.consultId.toString();
    }

}
