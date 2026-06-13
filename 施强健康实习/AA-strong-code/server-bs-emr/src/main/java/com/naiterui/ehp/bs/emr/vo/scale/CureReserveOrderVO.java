package com.naiterui.ehp.bs.emr.vo.scale;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author xialiang
 * @Description
 * @date Created in 17:02 2021/9/9
 */
@Data
@Slf4j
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
     * 复诊方式类型：0-线下，1-线上
     */
    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;
    /**
     * 医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
     */
    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;
    /**
     * 患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
     */
    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;
    /**
     * 医生意向复诊日期
     */
    @ApiModelProperty(value = "医生意向复诊日期")
    private Date doctorIntentionDate;
    /**
     * 医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午
     */
    @ApiModelProperty(value = "医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午")
    private Integer doctorIntentionDateDetail;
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
    /**
     * 预约类型0：门诊预约 1：检查预约 2：手术预约 3：线下挂号
     */
    @ApiModelProperty(value = "预约类型0：门诊预约 1：检查预约 2：手术预约 3：线下挂号")
    private Integer reserveType;
    /**
     * 预约日期
     */
    @ApiModelProperty(value = "预约日期")
    private String reserveDate;

    /**
     * 原预约就诊时间
     */
    @ApiModelProperty(value = "原预约就诊时间")
    private String oldReserveDate;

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
     * 医院名称
     */
    @ApiModelProperty(value = "医院经纬度坐标值")
    private String coordinate;
    /**
     * 医院地址信息
     */
    @ApiModelProperty(value = "医院地址信息")
    private String address;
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

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty(value = "医生头像URL")
    private String doctorHeadUrl;

    @ApiModelProperty(value = "患者头像URL")
    private String patientHeadUrl;

    @ApiModelProperty(value = "问诊id")
    private Long cureId;

    @ApiModelProperty(value = "1是海南公众号   2是桐庐公众号")
    private Integer agencyId;

    @ApiModelProperty(value = "1是海南公众号   2是桐庐公众号")
    private String agencyHospitalName;

    /**
     * 销售用户中心Id
     */
    private Long bdUserId;

    @ApiModelProperty(value = "原因type：0: 正常  \\r\\n取消预约理由：\\r\\n1 已有其他安排，无法接诊  \\r\\n2 患者计划有变，提出取消\\r\\n3 其他\\r\\n未就诊理由：\\r\\n11：当前时间正在忙，无法接诊  \\r\\n12：患者计划有变，提出取消\\r\\n13：其他")
    private Integer failReasonType;

    @ApiModelProperty(value = "失败原因")
    private String failReasonContent;

    @ApiModelProperty(value = "业务id")
    private String businessSourceId;
}
