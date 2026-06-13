package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName: FollowUpRemindCreateMqMsg
 * @Author:fant
 * @Description: TODO
 * @Date:Create in 16:44 2023/8/26
 * @version: TODO
 */
/**
 * 复诊提醒（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowUpRemindCreateMqMsg extends CommonCreateWorkOrderMqMsg {
    @ApiModelProperty("用药周期id")
    private String patientMedicationScheduleId;

}
