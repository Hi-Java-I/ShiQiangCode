package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 分享病例
 * </p>
 *
 * @author lx
 * @since 2023-03-23
 */
@Data
@TableName("share_disease_case")
public class ShareDiseaseCase implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 病例名称
     */
    private String caseName;

    /**
     * 病例描述
     */
    private String caseDesc;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者名字
     */
    private String patientName;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生名字
     */
    private String doctorName;

    /**
     * 创建人类型：2医生、3销售bd、4医生助手
     */
    private Integer createdByType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;


}
