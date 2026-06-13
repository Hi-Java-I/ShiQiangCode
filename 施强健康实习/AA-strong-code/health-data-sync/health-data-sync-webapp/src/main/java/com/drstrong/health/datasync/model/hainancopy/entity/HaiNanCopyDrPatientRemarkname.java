package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.DrPatientRemarkname;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 医生下患者备注名表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_patient_remarkname")
@SourceTable(DrPatientRemarkname.class)
public class HaiNanCopyDrPatientRemarkname extends Model<HaiNanCopyDrPatientRemarkname> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 备注名
     */
    private String remarkName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 最后修改时间
     */
    private Date changedAt;

    /**
     * 性别  0女 1男 2未知
     */
    private Integer gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 联系电话
     */
    private String phone;

    /**
     * 地址
     */
    private String address;

    /**
     * 医生是否编辑过患者资料：0.未编辑 1.编辑过
     */
    private Integer edited;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 用户中心的医生用户ID
     */
    private Long ucDoctorId;

    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
