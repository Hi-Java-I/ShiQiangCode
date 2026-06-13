package com.drstrong.health.user.vo.activity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName ActivityProjectPatientGroupSimpleVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/14 18:17
 */
@Data
public class ActivityProjectPatientGroupSimpleVO implements Serializable {
    private static final long serialVersionUID = 202503141818523523L;

    private static final Date MIN_VALID_DATE;

    static {
        // 设置判断的基准时间 2000-01-01 00:00:00
        MIN_VALID_DATE = new Date(946656000000L);
    }

    /**
     * 主键
     */
    private Long id;
    /**
     * 关联活动项目ID
     */
    private Long projectId;
    /**
     * 关联活动项目Code
     */
    private String projectCode;
    /**
     * 关联机构ID
     */
    private Long orgId;
    /**
     * 关联组id
     */
    private Long activityGroupId;
    /**
     * 微信用户唯一标识
     */
    private String unionId;
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
    /**
     * 入组规则等信息JSON 格式
     */
    private String detail;
    /**
     * 入组状态：0：正常 1：退出
     */
    private Integer patientGroupStatus;
    /**
     * 入组标签3-处方购买类型入组，4-补充诊疗记录入组
     */
    private Integer joinBusinessType;
    /**
     * 患者入组时间
     */
    private Date patientJoinTime;

    /**
     * 业务结算统计入组时间
     */
    private Date businessJoinTime;

    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 更新时间
     */
    private Date changedAt;
    /**
     * 更新人
     */
    private Long changedBy;
    /**
     * 删除标记：0-正常未删除 1-已删除
     */
    private Integer deleteFlag;

    public void setBusinessJoinTime(Date businessJoinTime) {
        // 如果传入时间为 null，或者小于2000-01-01，且 patientJoinTime 不为空，则赋值为 patientJoinTime
        if (businessJoinTime == null || businessJoinTime.before(MIN_VALID_DATE)) {
            if (this.patientJoinTime != null) {
                this.businessJoinTime = this.patientJoinTime;
            } else {
                this.businessJoinTime = businessJoinTime;
            }
        } else {
            this.businessJoinTime = businessJoinTime;
        }
    }

    /**
     * 设置患者入组时间
     */
    public void setPatientJoinTime(Date patientJoinTime) {
        this.patientJoinTime = patientJoinTime;

        // 如果 businessJoinTime 不合法，则自动赋值为 patientJoinTime
        if (this.businessJoinTime == null || this.businessJoinTime.before(MIN_VALID_DATE)) {
            this.businessJoinTime = patientJoinTime;
        }
    }
}
