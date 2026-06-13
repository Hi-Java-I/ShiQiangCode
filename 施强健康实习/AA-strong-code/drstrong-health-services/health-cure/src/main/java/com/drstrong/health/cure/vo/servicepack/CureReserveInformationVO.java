package com.drstrong.health.cure.vo.servicepack;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 患者预约详情
 * @author xialiang
 * @Description
 * @date Created in 11:05 2021/9/7
 */
@Data
@ApiModel
public class CureReserveInformationVO {
    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;
    /**
     *患者姓名
     */
    @ApiModelProperty("患者姓名")
    private String patientName;
    /**
     *患者身份证
     */
    @ApiModelProperty("患者身份证")
    private String patientIdCard;
    /**
     *患者性别
     */
    @ApiModelProperty("患者性别")
    private Integer patientSex;
    /**
     *患者年龄
     */
    @ApiModelProperty("患者年龄")
    private Integer patientAge;
    /**
     *患者电话
     */
    @ApiModelProperty("患者电话")
    private Integer patientPhone;
    /**
     *预预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约
      */
    @ApiModelProperty("预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约")
    private Integer reserveType;
    /**
     *预约时间
     */
    @ApiModelProperty("预约时间")
    private Date reserveDate;
    /**
     *预约医院名称
     */
    @ApiModelProperty("预约医院名称")
    private String reserveHospitalName;
    /**
     *预约科室名称
     */
    @ApiModelProperty("预约科室名称")
    private String  reserveDepartmentName;
    /**
     * 职称
     */
    @ApiModelProperty("职称")
    private String academicTitle;
    /**
     *预约医生id
     */
    @ApiModelProperty("预约医生id")
    private Long reserveDoctorId;
    /**
     *预约医生姓名
     */
    @ApiModelProperty("预约医生姓名")
    private String reserveDoctorName;
}
