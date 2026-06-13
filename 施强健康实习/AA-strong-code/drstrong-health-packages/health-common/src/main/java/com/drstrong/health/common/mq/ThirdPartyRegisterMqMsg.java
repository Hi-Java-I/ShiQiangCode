package com.drstrong.health.common.mq;

import com.drstrong.health.common.vo.doctor.DoctorDetailsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThirdPartyRegisterMqMsg extends BaseMessage{

    @ApiModelProperty("触发业务节点 1cms添加医生 2医生注册 3失败重试")
    private Integer businessNode;

    @ApiModelProperty("三方类型 ThirdPartyEnum")
    private Integer thirdPartyType;

    @ApiModelProperty("注册医生列表")
    private DoctorDetailsVO doctorDetailsVOS;
}
