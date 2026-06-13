package com.drstrong.health.cure.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/3/17 10:09
 * @ClassName: ConsultationPushScaleRequest
 * @Description : 问诊推送量表Request请求
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultationPushScaleRequest {

    @ApiModelProperty("医患群聊ID(获取医患关系)")
    private String doctorPatientGroupId;

    @ApiModelProperty("问诊ID")
    private Long consultId;
}
