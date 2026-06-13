package com.drstrong.health.common.mq;

import com.drstrong.health.common.dto.doctorassistant.CureReserveBdWorkOrderDTO;
import com.drstrong.health.common.dto.doctorassistant.CureReserveBdWorkOrderListDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 复诊提醒bd工单定时任务创建
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpReminderBdWorkOrderMqMsg extends BaseMessage {


    private List<CureReserveBdWorkOrderListDTO> createFollowUpReminderList;

    private Integer sendPartitionNum;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
