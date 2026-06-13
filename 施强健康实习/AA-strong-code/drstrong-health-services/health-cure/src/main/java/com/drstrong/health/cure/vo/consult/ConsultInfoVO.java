package com.drstrong.health.cure.vo.consult;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ConsultInfoVO {

    /**
     * 问诊id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    @ApiModelProperty("问诊id")
    private Long consultId;

    /**
     * 距离问诊结束剩余毫秒数
     * 前端倒计时用
     */
    @ApiModelProperty("距离问诊结束剩余毫秒数")
    private Long leftMillisecond;

    /**
     * 医生是否授权医助
     */
    @ApiModelProperty("医生是否授权医助")
    private Boolean isShowAuthorize = true;


}
