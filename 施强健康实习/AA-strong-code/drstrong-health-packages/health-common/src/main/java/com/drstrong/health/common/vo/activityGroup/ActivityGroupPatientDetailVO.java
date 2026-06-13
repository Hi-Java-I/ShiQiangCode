package com.drstrong.health.common.vo.activityGroup;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liping
 * @since 2023/3/29
 */
@Data
public class ActivityGroupPatientDetailVO implements Serializable {

    /**
     * 临观模板ID
     */
    private Long activityTemplateId;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 关联医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 关联医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 关联患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 是否推送标识：0-推送，1-不推送
     */
    private Integer pushFlag;

    /**
     * 入组符合：0-已入组，1-未符合入组，2-待判定
     */
    private Integer effective;

    /**
     * 病例状态：0-有效  1-无效  2-待判定
     */
    private Integer caseStatus;

    /**
     * 患者在组状态：0-正常，1-到期退组，2-人工移除组
     */
    private Integer groupStatus;

    /**
     * 入组时间
     */
    private Date joinGroupAt;

    /**
     * 退组时间
     */
    private Date quitGroupAt;

    /**
     * 创建时间（4.1入组时间）
     */
    private Date createdAt;

}
