package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/6/24 11:15
 */
@Data
public class FollowupPatientPushMqMsg extends BaseMessage {

    /**
     * 组织ID
     */
    @ApiModelProperty("组织ID")
    private Long orgId;

    /**
     * 组织患者ID
     */
    @ApiModelProperty("组织患者ID")
    private String orgPatientId;

    /**
     * 患者姓名
     */
    @ApiModelProperty("患者姓名")
    private String patientName;

    /**
     * 性别 0:保密;1:男;2:女;
     */
    @ApiModelProperty("性别 0:保密;1:男;2:女;")
    private Integer patientGender;

    /**
     * 年龄
     */
    @ApiModelProperty("年龄")
    private Integer patientAge;

    /**
     * 身高
     */
    @ApiModelProperty("身高")
    private String height;

    /**
     * 体重
     */
    @ApiModelProperty("体重")
    private String weight;

    /**
     * 婚姻状况：0未婚；1已婚
     */
    @ApiModelProperty("婚姻状况：0未婚；1已婚")
    private Integer maritalStatus;

    /**
     * 身份证号码
     */
    @ApiModelProperty("身份证号码")
    private String idCard;

    /**
     * 患者手机号码
     */
    @ApiModelProperty("患者手机号码")
    private String patientMobile;

    /**
     * 地址
     */
    @ApiModelProperty("地址")
    private String address;

    /**
     * 患者类型 1-住院 2-门诊
     */
    @ApiModelProperty("患者类型 1-住院 2-门诊")
    private Integer patientType;

    @ApiModelProperty("业务编号")
    private String businessId;

    @ApiModelProperty("业务类型 1-补充诊疗记录id 2-处方编号")
    private Integer businessType;

    /**
     * 就诊日期
     */
    @ApiModelProperty("就诊日期")
    private Date visitDate;

    /**
     * 科室id
     */
    @ApiModelProperty("科室id")
    private Integer departmentId;

    /**
     * 科室名称
     */
    @ApiModelProperty("科室名称")
    private String departmentName;

    /**
     * 下次复诊日期
     */
    @ApiModelProperty("下次复诊日期")
    private Date nextReserveDate;

    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * 医生名称
     */
    @ApiModelProperty("医生名称")
    private String doctorName;

    /**
     * 诊断
     */
    @ApiModelProperty("诊断")
    private List<TempMessageDTO> diagnosis;

    /**
     * 药品
     */
    @ApiModelProperty("药品")
    private List<TempMessageDTO> medicationInfos;


    @Data
    public static class TempMessageDTO implements Serializable {

        /**
         * 编码
         */
        @ApiModelProperty("编码")
        public String code;

        /**
         * 文本名称
         */
        @ApiModelProperty("文本名称")
        public String name;

    }

}
