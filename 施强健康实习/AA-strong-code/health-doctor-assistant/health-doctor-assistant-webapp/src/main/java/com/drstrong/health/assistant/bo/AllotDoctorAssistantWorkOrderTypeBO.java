package com.drstrong.health.assistant.bo;

import com.drstrong.health.assistant.entity.DaDoctorPatientRelationEntity;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @version 1.0
 * @title AllotDoctorAssistantBO
 * @description
 * @create 2023/11/16
 */
@Data
public class AllotDoctorAssistantWorkOrderTypeBO {

    /**
     * 在线健管列表
     */
    private List<AllotDoctorAssistantBO> onDutyDoctorAssistantList;

    /**
     * 分配工单列表
     */
    private List<AllotWorkOrderBO> allotWorkOrderList;

    /**
     * 有效关联关系集合
     */
    private List<DaDoctorPatientRelationEntity> relationEntityList;

    /**
     * 指针指向的健管所在list下标
     */
    private Integer allotIndex;

    /**
     * 是否存在关联关系标识
     */
    private Boolean existRelationFlag;

    /**
     * 健管缓存池工单阈值
     */
    private Integer workOrderBufferPoolThresholdValue;

    /**
     * 分配任务结束标识
     */
    private Boolean allotEndFlag;

    public void indexDeal() {
        if (allotIndex < onDutyDoctorAssistantList.size() - 1) {
            allotIndex++;
        } else {
            allotIndex = 0;
        }
    }

}
