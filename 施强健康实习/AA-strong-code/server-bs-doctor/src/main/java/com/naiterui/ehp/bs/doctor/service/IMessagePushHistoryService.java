package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bs.doctor.dto.DoctorWeeklyRequest;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/27 11:44
 */
public interface IMessagePushHistoryService extends IService<MessagePushHistory> {

    void sendProjectDoctorNotice(List<Long> ucDoctorIds, ActivityManageInfoResponse projectDetail);


    void sendProjectCommonDataWeekly(DoctorWeeklyRequest request);

}
