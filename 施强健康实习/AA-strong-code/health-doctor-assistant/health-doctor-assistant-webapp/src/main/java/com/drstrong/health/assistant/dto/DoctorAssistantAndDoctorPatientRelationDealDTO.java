package com.drstrong.health.assistant.dto;

import lombok.Data;

/**
 * @author liping
 * @version 1.0
 * @title DoctorAssistantAndDoctorPatientRelationDealDTO
 * @description
 * @create 2023/11/22
 */
@Data
public class DoctorAssistantAndDoctorPatientRelationDealDTO {

    /**
     * 医生助手用户中心id
     */
    private Long doctorAssistantUcUserId;

    /**
     * 医生助手乐桃用户id
     */
    private Long doctorAssistantLetaoUserId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

}
