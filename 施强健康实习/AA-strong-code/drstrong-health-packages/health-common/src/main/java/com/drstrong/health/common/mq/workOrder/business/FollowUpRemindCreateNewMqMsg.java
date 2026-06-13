package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * @ClassName: NewFollowUpRemindCreateMqMsg
 */

/**
 * 新复诊提醒（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowUpRemindCreateNewMqMsg extends CommonCreateWorkOrderMqMsg {

    @ApiModelProperty("复诊数量")
    private String remindNum;

    @ApiModelProperty("预约单IDS")
    private Set<Long> cureReserveIds;

}
