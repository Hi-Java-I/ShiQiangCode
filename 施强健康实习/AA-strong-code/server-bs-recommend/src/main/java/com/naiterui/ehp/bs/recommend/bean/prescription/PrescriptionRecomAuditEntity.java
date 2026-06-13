package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 推荐处方审核记录表
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024-06-11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName(value = "prescription_recom_audit", autoResultMap = true)
public class PrescriptionRecomAuditEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 推荐处方表ID
     */
    private Long prescriptionId;

    /**
     * 处方编码
     */
    private String prescriptionSn;

    /**
     * 1-协定方 4-推荐处方
     * @see PrescriptionBusinessTypeEnum
     */
    private Integer prescriptionType;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生UCID
     */
    private Long ucDoctorId;

    /**
     * 审核类型(1:系统, 2:人工)
     */
    private Integer auditType;

    /**
     * 审核前状态(0:待审核,1:通过,2:不通过)
     */
    private Integer beforeAuditStatus;

    /**
     * 审核后状态(0:待审核,1:通过,2:不通过)
     */
    private Integer auditStatus;

    /**
     * 审核人角色
     */
    private String auditRole;

    /**
     * 审核人userId
     */
    private String auditUserId;

    /**
     * 审核人姓名
     */
    private String auditName;

    /**
     * 审核备注
     */
    private String remark;

    /**
     * 删除标记：0-正常未删除，1-已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新时间
     */
    private Date changedAt;

    /**
     * 更新人
     */
    private String changedBy;


}
