package com.drstrong.health.assistant.bo;

import lombok.Data;

/**
 * @author liping
 * @version 1.0
 * @title AllotWorkOrderBO
 * @description
 * @create 2023/11/8
 */
@Data
public class AllotWorkOrderBO {

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 工单标签
     */
    private Integer allocateTag;

    /**
     * 上一次分配的健管乐号
     */
    private Long preAllotDoctorAssistantLetaoUserId;

    /**
     * 上一次分配的健管erp编号
     */
    private String preAllotDoctorAssistantErpId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 是否为转交分配：true-是；false-否，默认为非转交分配
     */
    private Boolean hasTransmit;

}
