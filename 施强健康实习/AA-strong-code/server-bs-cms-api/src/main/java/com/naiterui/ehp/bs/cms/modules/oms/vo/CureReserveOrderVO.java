package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 17:02 2021/9/9
 */
@Data
public class CureReserveOrderVO {
    @ApiModelProperty(value = "id")
    private Long id;


    /**
     * 生成规则
     * 门诊预约：C+日期+3位随机+4位自增，如C2109082350001
     * 体检预约：T+日期+3位随机+4位自增，如T2109082340001
     * 手术预约：O+日期+3位随机+4位自增，如T2109082350001
     */
    @ApiModelProperty(value = "订单号")
    private String reserveSn;
    /**
     * 患者ucid
     */
    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;
    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    /**
     * 预约类型0：门诊预约 1：检查预约 2：手术预约
     */
    @ApiModelProperty(value = "预约类型0：门诊预约 1：检查预约 2：手术预约")
    private Integer reserveType;
    /**
     * 预约日期
     */
    @ApiModelProperty(value = "预约日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date reserveDate;
    /**
     * 预约日期
     */
    @ApiModelProperty(value = "创建日期 开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtFrom;
    /**
     * 预约日期
     */
    @ApiModelProperty(value = "创建日期 截止")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtTo;
    /**
     * 医生ucid
     */
    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;
    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id")
    private Long patientId;
    /**
     * 身份证
     */
    @ApiModelProperty(value = "身份证")
    private String idCard;
    /**
     * 性别
     */
    @ApiModelProperty(value = "性别")
    private Integer gender;
    /**
     * 年龄
     */
    @ApiModelProperty(value = "年龄")
    private Integer age;
    /**
     * 电话
     */
    @ApiModelProperty(value = "电话")
    private Long mobile;
    /**
     * 医院id
     */
    @ApiModelProperty(value = "医院id")
    private Long hospitalId;
    /**
     * 医院名称
     */
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;
    /**
     * 科室
     */
    @ApiModelProperty(value = "科室")
    private String department;
    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id")
    private Long doctorId;
    /**
     * 职称
     */
    @ApiModelProperty(value = "职称")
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
    @ApiModelProperty(value = "预约状态 0：待联系 1：已联系  2：已取消")
    private Integer reserveState;

    @ApiModelProperty(value = "操作日志")
    private List<CureReserveLogs> operationLog;
}
