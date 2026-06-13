package com.drstrong.health.common.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class CureConsultResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 问诊ID
     */
    private Long id;

    /**
     * 群组ID
     */
    private String groupId;

    /**
     * 问诊类型：0图文、1音视频
     */
    private Integer consultType;

    /**
     * 问诊来源：0在线问诊、1预约挂号、6医生主动续方、7患者申请续方等
     */
    private Integer consultSource;

    /**
     * 问诊状态：0待支付、1进行中、2结束、3超时自动取消、4手动取消、5待接诊等
     */
    private Integer consultStatus;

    /**
     * 发起人类型：0患者、1医生、2医助
     */
    private Integer creatorType;

    /**
     * 医生用户中心ID
     */
    private Long doctorId;

    /**
     * 患者用户中心ID
     */
    private Long patientId;

    /**
     * 医助ID
     */
    private Long doctorAssistantId;

    /**
     * 是否免费：0是，1否
     */
    private Integer free;

    /**
     * 价格（单位：分）
     */
    private Integer price;

    /**
     * 开始时间（付费问诊从支付时间算起；免费问诊等于创建时间）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date changedAt;

    /**
     * 所属互联网医院（如 1-海南，2-桐庐）
     */
    private Integer agencyId;

    // ================== 可扩展字段 ===================

    /**
     * 患者昵称（如果需要前端展示）
     */
    private String patientNickname;

    /**
     * 医生姓名（可选）
     */
    private String doctorName;

    /**
     * 问诊标签、状态中文、剩余时间等
     */
    private String consultStatusText;

    /**
     * 是否可续方、补充资料等
     */
    private Boolean canReconsult;

    /**
     * 医患群聊ID（如果前端需要跳转）
     */
    private String imGroupId;
}
