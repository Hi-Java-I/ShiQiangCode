package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.RecomAuditLog;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("recom_audit_log")
@SourceTable(RecomAuditLog.class)
public class HaiNanCopyRecomAuditLog extends Model<HaiNanCopyRecomAuditLog> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 处方ID
     */
    private Long recomId;

    /**
     * 处方编号
     */
    private String serialNumber;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 审核状态(0:待审核,1:通过,2:不通过,3:取消审核)
     */
    private Integer status;

    /**
     * 审核类型(1:系统,2:人工)
     */
    private Integer auditType;

    /**
     * 审核备注
     */
    private String remark;

    /**
     * 审核药师id
     */
    private Long pharmacistId;

    /**
     * 审核药师姓名
     */
    private String pharmacistName;

    /**
     * 审核时间
     */
    private Date auditTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
