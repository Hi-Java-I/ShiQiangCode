package com.drstrong.health.common.response.doctorassistant;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/25 11:21
 * @ClassName: CallInfoVO
 * @Description : 电话信息VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallInfoVO {

    @ApiModelProperty("已通话时长")
    private Integer tcccDuration;

    @ApiModelProperty("配置总时长")
    private Integer tocalConfigDuration;

    @ApiModelProperty("剩余时长")
    private Integer tcccRemainDuration;
}
