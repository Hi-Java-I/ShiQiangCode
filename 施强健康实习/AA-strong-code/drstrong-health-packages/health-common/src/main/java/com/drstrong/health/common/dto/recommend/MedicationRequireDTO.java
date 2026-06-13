package com.drstrong.health.common.dto.recommend;

import com.drstrong.health.common.enums.MedicationRequireApplySubStatusEnum;
import lombok.Data;

import java.util.Date;

@Data
public class MedicationRequireDTO {
    /**
     * 求药回复状态-全部(接口查询用)
     */
    public static final int REQUIRE_STATUS_ALL = 0;
    /**
     * 求药回复状态-待处理
     */
    public static final int REQUIRE_STATUS_NO_REPLY = 1;
    /**
     * 求药回复状态 -已回复
     */
    public static final int REQUIRE_STATUS_ALREADY_REPLY = 2;
    /**
     * 求药回复状态-待支付
     */
    public static final int REQUIRE_STATUS_WAIT_REPAY = 3;
    /**
     * 求药回复状态-已通过
     */
    public static final int REQUIRE_STATUS_CONFIRM_REPAY = 4;

    /**
     * 求药申请状态-新申请
     */
    public static final int APPLY_STATUS_DEFAULT = 0;
    /**
     * 求药申请状态-已续方
     */
    public static final int APPLY_STATUS_REPEAT = 1;
    /**
     * 求药申请状态-已暂停用药
     */
    public static final int APPLY_STATUS_SUSPEND = 2;
    /**
     * 求药申请状态-自动过期
     */
    public static final int APPLY_STATUS_EXPIRE = 3;
    public static final String APPLY_STATUS_SUSPEND_NAME = "暂停用药";

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 8218298712746794035L;
    private Long id;
    private Long doctorId;
    private Long patientId;
    private Integer status;
    private Date expireAt;// 求药过期时间
    private Date spaceAt;// 求药间隔时间
    private String extId;
    private Date createdAt;
    private Date changedAt;
    private Long ucPatientId;
    private Long ucDoctorId;

    private Long formerRecommendId;// 原推荐单id add version 2.14

    private String parentInstanceSn;

    /**
     * 申请状态：0:新申请（默认），1：已续方，2：暂停用药
     */
    private Integer applyStatus;

    /**
     * 暂停用药备注
     */
    private String remark;

    /**
     * 问诊ID(医患存在沟通则不为空)
     */
    private Long consultId;

    /**
     * @see MedicationRequireApplySubStatusEnum
     */
    private Integer applySubStatus;

    /**
     * 新的治疗方案编号
     */
    private String newParentInstanceSn;
}
