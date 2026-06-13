package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.drstrong.health.common.enums.PrescriptionEffectivenessSourceEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * <p>
 * 处方有效性统计表
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-05
 */
@Data
@Accessors(chain = true)
public class PrescriptionEffectiveness {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 被判定的处方笺编号
     */
    private String serialNumber;

    /**
     * 处方类型：1-线上西药处方 2-线上中药处方
     */
    private Integer prescriptionType;

    /**
     * 如果是系统判定的话，判定的依据处方
     */
    private String determineBySerialNumber;

    /**
     * 推荐处方模板ID
     */
    private Long prescriptionRecomId;

    /**
     * 推荐处方是否修改：0-未修改  1-修改
     */
    private Integer prescriptionRecomModified;

    /**
     * 用药周期计划表ID patient_medication_schedule
     */
    private Long medicationScheduleId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 用药周期
     */
    private Integer medicationCycle;

    /**
     * 人工判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效
     * @see PresCureStatusEnum
     */
    private Integer manualResult;

    /**
     * 系统判定结果：0-未判定 2-治愈 3-失访 4-无效 5-有效
     * @see PresCureStatusEnum
     */
    private Integer systemResult;

    /**
     * 最终判定结果: 0-未判定 2-治愈 3-失访 4-无效 5-有效
     * @see PresCureStatusEnum
     */
    private Integer finalResult;

    /**
     * 判定人ID
     */
    private Long determinedId;

    /**
     * 判定人类型：0-系统  1-患者 2-医生  3-BD 4-健管 5 合作医院 6 cms
     */
    private Integer determinedType;

    /**
     * 修改人ID
     */
    private Long modifierId;

    /**
     * 修改人类型：0-系统  1-患者 2-医生  3-BD 4-健管 5 合作医院 6 cms
     */
    private Integer modifierType;

    /**
     * 修改判定时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date modifiedTime;

    /**
     * 初始数据来源：1-系统判定 2-系统非续方 3-BD工单 4-BD其他  5-健管工单 6-健管其他
     * @see PrescriptionEffectivenessSourceEnum
     */
    private Integer originalSource;

    /**
     * 处方开具时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date recomCreatedAt;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    @TableLogic
    private Boolean deleteFlag;


}
