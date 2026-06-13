package com.drstrong.health.user.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * PatientFollowPhaseDetailDTO
 *
 * @author 吴恒
 * @since 2025-03-13 09:27:24
 */
@Data
public class PatientFollowPhaseDetailDTO implements Serializable {
    private static final long serialVersionUID = 219732814949644861L;

    /**
     * 随访发送时间
     */
    @ApiModelProperty(value = "随访开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date phaseBeginTime;
    /**
     * 随访提交时间
     */
    @ApiModelProperty(value = "随访完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date phaseCompleteTime;

    /**
     * 随访状态 0 待发送  1已发送 2已完成 (患者已填写)
     */
    @ApiModelProperty(value = "随访状态 0 待发送  1已发送 2已完成 (患者已填写)")
    private Integer phaseStatus;
    /**
     * 量表模版id
     */
    @ApiModelProperty(value = "量表模版id")
    private Long scaleId;
    /**
     * 量表模版名称
     */
    @ApiModelProperty(value = "量表模版名称")
    private String scaleName;
    /**
     * 量表url
     */
    @ApiModelProperty(value = "量表url")
    private String scaleNameUrl;
    /**
     * 量表记录id
     */
    @ApiModelProperty(value = "量表记录id")
    private Long scaleRecordId;
    /**
     * 量表记录状态
     */
    @ApiModelProperty(value = "量表记录状态")
    private Integer scaleRecordStaus;
    /**
     * 患者ucUserId
     */
    @ApiModelProperty(value = "患者ucUserId")
    private Long ucPatientId;
    /**
     * 患者Id
     */
    @ApiModelProperty(value = "患者Id")
    private Long patientId;
    /**
     * 医生ucUserId
     */
    @ApiModelProperty(value = "医生ucUserId")
    private Long ucDoctorId;
    /**
     * 医生Id
     */
    @ApiModelProperty(value = "医生Id")
    private Long doctorId;
    /**
     * 阶段
     */
    @ApiModelProperty(value = "阶段")
    private Integer phase;
    /**
     * 阶段
     */
    @ApiModelProperty(value = "不良反应标识 0 良  1 不良")
    private Integer badnessFlag;
    /**
     * 量表识别图片
     */
    private List<String> scaleImages;
    /**
     * 不需要校验规则数据（入组列表使用）
     */
    @ApiModelProperty(value = "不需要校验 False 校验  True 不校验")
    private Boolean verifyFlag;



}

