package com.naiterui.ehp.bs.emr.entity.mysql;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 检查单主表
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class Checklist extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 患者Id
     */
    private Long patientId;

    /**
     * 患者名字
     */
    private String patientName;

    /**
     * 用户中心的患者用户ID
     */
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    /**
     * 检查单状态 0 未上传 1 未录入 2 已录入
     */
    private Integer checklistStatus;


    /**
     * 上传人类型 1 患者 医生
     */
    private Integer uploadType;

    /**
     * 处方Id
     */
    private Long recommendId;


    /**
     * 处方类型 0 线上  1线下
     * */
   private Integer recommendType;
    /**
     * 处方戳
     */
    private String serialNumber;

    /**
     * 编辑人名称(医助名称)
     */
    private String editName;


    /**
     * 上传时间
     */
    private Date uploadTime;

    /**
     * 编辑时间
     */
    private Date editTime;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 来源：1-医助推送 2-病历(处方) 3-BD推送 4-医生推送 5-系统推送 6-平台随访 7-临观随访 8-医生随访
     */
    private Integer source;

    /**
     * 病历id
     */
    private String caseId;
}
