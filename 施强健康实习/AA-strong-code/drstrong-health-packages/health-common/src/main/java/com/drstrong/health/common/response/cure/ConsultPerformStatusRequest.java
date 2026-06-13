package com.drstrong.health.common.response.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
public class ConsultPerformStatusRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("问诊ID")
    private Long consultId;

    @ApiModelProperty("通话进行状态")
    private Integer performStatus;

}
