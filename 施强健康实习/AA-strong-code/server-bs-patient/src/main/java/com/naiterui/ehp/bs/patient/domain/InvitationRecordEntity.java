package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 邀请记录表
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/5/27
 */
@Data
@TableName("invitation_record")
public class InvitationRecordEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 邀请者用户中心ID/ERP_ID
     */
    private Long inviterId;

    /**
     * 邀请者姓名
     */
    private String inviterName;

    /**
     * 邀请者用户类型 1 患者 2 医生 3销售 4医助
     */
    private Integer inviterAccountType;

    /**
     * 受邀者用户中心ID
     */
    private Long inviteeId;

    /**
     * 受邀者姓名
     */
    private String inviteeName;

    /**
     * 受邀者手机号
     */
    private String inviteePhone;

    /**
     * 受邀者绑定医生用户中心ID
     */
    private Long inviteeDoctorId;

    /**
     * 邀请状态：0已邀请，1邀请成功
     */
    private Integer invitationType;

    /**
     * 新老患者标记，0老患者，1新患者
     */
    private Integer patientType;

    /**
     * 发起邀请时间
     */
    private Date invitationTime;

    /**
     * 邀请成功时间
     */
    private Date invitationSuccessTime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    private Integer isDeleted;

}
