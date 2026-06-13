package com.drstrong.health.assistant.bo;

import com.drstrong.health.assistant.entity.DaDoctorPatientRelationEntity;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author liping
 * @version 1.0
 * @title AllotDoctorAssistantWorkOrderBO
 * @description
 * @create 2023/11/8
 */
@Data
public class AllotDoctorAssistantWorkOrderBO {

    /**
     * 所有在线健管列表
     */
    private List<AllotDoctorAssistantBO> allOnDutyDoctorAssistantList;

    /**
     * 正式健管分配Bo
     */
    private AllotDoctorAssistantWorkOrderTypeBO formalAllotBo;

    /**
     * 测试健管分配Bo
     */
    private AllotDoctorAssistantWorkOrderTypeBO testAllotBo;

    /**
     * 在线健管工单缓冲池
     */
    private Map<String, List<AllotWorkOrderBO>> onDutyDoctorAssistantBufferPool;

    /**
     * 测试医生账号集合
     */
    private Set<Long> testUcDoctorIdSet;

    /**
     * 已经分配的工单id集合
     */
    private Set<Long> havePreAllotWorkIdSet;

    /**
     * 每次调用查询中台limit阈值
     */
    private Integer queryWorkOrderLimit;

    /**
     * 分配任务结束标识
     */
    private Boolean allotEndFlag;

    public void buildAllotEndFlag() {
        allotEndFlag = formalAllotBo.getAllotEndFlag() && testAllotBo.getAllotEndFlag();
    }

}
