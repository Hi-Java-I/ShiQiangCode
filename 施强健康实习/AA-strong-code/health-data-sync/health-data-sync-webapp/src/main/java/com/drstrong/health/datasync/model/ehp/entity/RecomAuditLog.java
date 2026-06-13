package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.util.Date;
import java.io.Serializable;

import com.drstrong.health.datasync.annotation.EhpJoin;
import com.drstrong.health.datasync.annotation.EhpJoins;
import com.drstrong.health.datasync.model.hainanehp.entity.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-03
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("recom_audit_log")
public class RecomAuditLog extends Model<RecomAuditLog> {

    private static final long serialVersionUID=1L;


    /** 审核状态-通过 */
    public static final int CHECKING_STATUS_PASS = 1;


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @EhpJoin(value = "id",clazz = HaiNanRecomAuditLog.class)
    private Long id;

    /**
     * 处方ID
     */
    @EhpJoins({
            @EhpJoin(value = "id",clazz = HaiNanDrMedicationRecom.class),
            @EhpJoin(value = "recommend_id",clazz = HaiNanDrMedicationRecomInfo.class),
            @EhpJoin(value = "recommend_id",clazz = HaiNanRecommPrescription.class),
            @EhpJoin(value = "recommend_id",clazz = HaiNanDrMedicationRecomDetail.class)
    })
    private Long recomId;

    /**
     * 处方编号
     */
    private String serialNumber;

    /**
     * 医生ID
     */
    @EhpJoins({
            @EhpJoin(value = "id",clazz = HaiNanDoctor.class),
            @EhpJoin(value = "doctor_id",clazz = HaiNanDrPatientRemarkname.class)
    })
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者ID
     */
    @EhpJoins({
            @EhpJoin(value = "id",clazz = HaiNanPatient.class),
            @EhpJoin(value = "patient_id",clazz = HaiNanDrPatientRemarkname.class)
    })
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
