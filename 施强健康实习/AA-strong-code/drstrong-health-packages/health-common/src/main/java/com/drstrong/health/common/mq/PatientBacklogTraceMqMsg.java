package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/10 9:54
 * @ClassName: PatientBacklogTraceMqMsg
 * @Description : 患者待办埋点MQ消息体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("患者待办埋点MQ消息体")
public class PatientBacklogTraceMqMsg extends BaseMessage {

    @ApiModelProperty("患者待办ID")
    private Long patientBacklogId;

    /**
     * @see com.drstrong.health.common.enums.PatientBacklogEventBusinessTypeEnum
     */
    @ApiModelProperty("患者待办埋点业务场景类型")
    private Integer patientBacklogEventBusinessType;

}
