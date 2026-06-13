package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xck
 * @date 2025/06/15 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePatientScaleResultMqMsg extends BaseMessage {
    private Long ucPatientId;


    @Override
    public String getSerialNumber() {
        return String.valueOf(this.ucPatientId);
    }
}
