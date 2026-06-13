package com.drstrong.health.cure.service;

import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;

import java.util.Date;

/**
 * @author zws
 * 服务记录
 */
public interface ILeTaoService {

    /**
     * 创建日程、代办
     */
    void sendLeTaoTaskRemote(TaskCreateEventRequest request);

    /**
     * 失效日程、代办
     */
    void invalidLeTaoTaskRemote(TaskDealEventRequest request);

    /**
     * 通过BizId获取任务ID
     */
    Long queryLeTaoTaskId(String bizId);

    /**
     * 通过BizId失效日程、代办
     */
    void invalidTaskRemoteByBizId(String bizId, Long operatorId);

    /**
     * 通过医生和时间失效日程、代办
     */
    void invalidTaskRemoteByUcDoctorIdAndDate(Long ucDoctorId, Date reserveDate, Long operatorId ,Integer reserveDateDetail);
}
