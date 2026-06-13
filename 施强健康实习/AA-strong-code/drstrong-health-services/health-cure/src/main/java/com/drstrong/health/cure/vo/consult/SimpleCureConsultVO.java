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
@ApiModel()
public class SimpleCureConsultVO {

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long consultId;

    @ApiModelProperty("问诊订单 id")
    private Long consultOrderId;

    @ApiModelProperty("问诊订单临时表 id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long consultOrderRelationId;
}
