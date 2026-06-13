package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 医生图文咨询收费设置表
 * </p>
 *
 * @author lixing
 * @since 2021-09-08
 */
@Data
@Builder
@Accessors(chain = true)
@TableName("dr_message_consult_charge")
@NoArgsConstructor
@AllArgsConstructor
public class DrMessageConsultCharge {

    private static final long serialVersionUID = 1L;
    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 用户中心医生ID
     */
    private Long ucDoctorId;

    /**
     * 用户中心患者ID
     */
    private Long ucPatientId;

    /**
     * 收费金额（单位分）
     */
    private Integer charge;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;
}
