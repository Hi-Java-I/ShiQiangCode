package com.drstrong.health.assistant.performance.workorder;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 工单积分配置表
 */
@Component
@Data
public class WorkOrderPointsNum {

    @Value("${workOrder.points.num.firstRecomOfflineNum:3}")
    public Integer firstRecomOfflineNum;

    @Value("${workOrder.points.num.renewalApplicationNum:1}")
    public Integer renewalApplicationNum;

    @Value("${workOrder.points.num.guideConsultNum:1}")
    public Integer guideConsultNum;

    @Value("${workOrder.points.num.buildRecordNum:1}")
    public Integer buildRecordNum;

    @Value("${workOrder.points.num.reserveMedicalRecordNum:1}")
    public Integer reserveMedicalRecordNum;

    @Value("${workOrder.points.num.reserveNotCompletedNum:2}")
    public Integer reserveNotCompletedNum;

    @Value("${workOrder.points.num.waitReceive:2}")
    public Integer waitReceive;

    @Value("${workOrder.points.num.huihuiPrivateChatNum:2}")
    public Integer huihuiPrivateChatNum;

    @Value("${workOrder.points.num.reminderNum:2}")
    public Integer reminderNum;

    @Value("${workOrder.points.num.followingPush:2}")
    public Integer followingPush;

    @Value("${workOrder.points.num.followingFollow:2}")
    public Integer followingFollow;

    @Value("${workOrder.points.num.effectiveScanCode:2}")
    public Integer effectiveScanCode;

    @Value("${workOrder.points.num.supplementMedicalRecord:1}")
    public Integer supplementMedicalRecord;

    @Value("${workOrder.points.num.followupTrack:2}")
    public Integer followupTrack;

    @Value("${workOrder.points.num.toAddFollowupDate:1}")
    public Integer toAddFollowupDate;

}
