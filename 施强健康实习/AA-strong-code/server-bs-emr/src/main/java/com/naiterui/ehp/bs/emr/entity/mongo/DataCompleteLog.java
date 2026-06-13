package com.naiterui.ehp.bs.emr.entity.mongo;

import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

/**
 * 建管数据完善积分记录表
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "data_complete_log")
public class DataCompleteLog {

    /**
     * 患者ID
     */
    private Long ucPatientId;

    /**
     * 医生助手ID
     */
    private Long ucDoctorAssistantId;

    /**
     * 之前的数据
     */
    private List<Object> beforeData;

    /**
     * 变更后数据
     */
    private List<Object> afterData;

    /**
     * 完善数量
     * 可能存在分值溢出的情况
     */
    private Long num;


    /**
     * 完善数量(最终增加数量)
     */
    private Long realNum;

    /**
     * 操作类型
     * @see DataCompleteTypeConstant
     */
    private Integer operationType;

    /**
     * 创建时间
     */
    private Date createAt;
    /**
     * 创建人
     */
    private Long createBy;
    /**
     * 修改时间
     */
    private Date changedAt;
    /**
     * 修改人
     */
    private Long changeBy;

}
