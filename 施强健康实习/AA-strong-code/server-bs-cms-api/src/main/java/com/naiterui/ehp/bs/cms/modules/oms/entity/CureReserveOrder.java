package com.naiterui.ehp.bs.cms.modules.oms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Calendar;
import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 17:02 2021/9/9
 */
@Data
@Slf4j
@TableName("cure_reserve_information")
@ApiModel("预约订单")
public class CureReserveOrder {
    @ApiModelProperty("id")
    private Long id;
    /**
     * 生成规则
     * 门诊预约：C+日期+3位随机+4位自增，如C2109082350001
     * 体检预约：T+日期+3位随机+4位自增，如T2109082340001
     * 手术预约：O+日期+3位随机+4位自增，如T2109082350001
     */
    @ApiModelProperty("预约订单号")
    private String reserveSn;
    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;
    /**
     * 患者ucid
     */
    @ApiModelProperty("患者ucid")
    private Long ucPatientId;
    /**
     * 患者姓名
     */
    @ApiModelProperty("患者姓名")
    private String patientName;
    /**
     * 身份证
     */
    @ApiModelProperty("身份证")
    private String idCard;
    /**
     * 性别
     */
    @ApiModelProperty("性别")
    private Integer gender;
    /**
     * 年龄
     */
    @ApiModelProperty("年龄")
    private Integer age;
    /**
     * 电话
     */
    @ApiModelProperty("电话")
    private Long mobile;
    /**
     * 预约类型0：门诊预约 1：检查预约 2：手术预约
     */
    @ApiModelProperty("预约类型0：门诊预约 1：检查预约 2：手术预约")
    private Integer reserveType;
    /**
     * 预约日期
     */
    @ApiModelProperty("预约日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;
    /**
     * 医院id
     */
    @ApiModelProperty("医院id")
    private Long hospitalId;
    /**
     * 医院名称
     */
    @ApiModelProperty("医院名称")
    private String hospitalName;
    /**
     * 科室
     */
    @ApiModelProperty("科室")
    private String department;
    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;
    /**
     * 医生ucid
     */
    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;
    /**
     * 医生姓名
     */
    @ApiModelProperty("医生姓名")
    private String doctorName;
    /**
     * 职称
     */
    @ApiModelProperty("职称")
    private String academicTitle;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 预约状态 0：待联系 1：已联系  2：已取消
     * */
    @ApiModelProperty("预约状态 0：待联系 1：已联系  2：已取消")
    private Integer reserveState;
}
