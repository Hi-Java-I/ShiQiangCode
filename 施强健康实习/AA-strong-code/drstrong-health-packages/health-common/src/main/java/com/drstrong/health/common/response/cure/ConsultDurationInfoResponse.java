package com.drstrong.health.common.response.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问诊时长信息")
public class ConsultDurationInfoResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("会议ID")
    private String roomId;

    @ApiModelProperty("问诊id")
    private String consultId;

    @ApiModelProperty("总时长(秒)")
    private Long totalDuration;

    @ApiModelProperty("剩余时长(秒)")
    private Long remainingDuration;

}
