package com.drstrong.health.common.mq.im;

import com.drstrong.health.common.mq.BaseMessage;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/8/22 17:59
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("处方信息变动通知的消息体")
public class UpdateRecommendInfoMsg extends BaseMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("联合处方编号")
    private String parentInstanceSn;

    private Long ucDoctorId;

    private Long ucPatientId;

    @ApiModelProperty("处方状态")
    private Integer status;

    @ApiModelProperty("是否作废")
    private Integer invalid;
}
