package com.drstrong.health.cure.vo.reserve;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;


@Data
@Slf4j
public class CureReserveDayVO {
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
     * 复诊方式类型：0-线下，1-线上
     */
    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    /**
     * 复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午
     */
    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;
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


    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;



    /**
     * 预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约
     */
    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约")
    private Integer reserveType;
    /**
     * 预约日期
     */
    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    /**
     * 预约日期
     */
    @ApiModelProperty(value = "星期")
    private String week;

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
     * 医生id
     */
    @ApiModelProperty(value = "医生id")
    private Long doctorId;


    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty(value = "备注")
    private String remark;

}
