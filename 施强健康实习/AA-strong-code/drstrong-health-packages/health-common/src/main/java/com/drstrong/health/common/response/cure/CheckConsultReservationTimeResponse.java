package com.drstrong.health.common.response.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CheckConsultReservationTimeResponse implements Serializable {

    @ApiModelProperty(value = "提醒")
    private Boolean remind;

    @ApiModelProperty(value = "问诊ID")
    private Long consultId;

    @ApiModelProperty(value = "提醒文案")
    private String reminderMsg;

}
