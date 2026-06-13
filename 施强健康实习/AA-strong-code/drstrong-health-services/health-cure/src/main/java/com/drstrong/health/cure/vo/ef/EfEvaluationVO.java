package com.drstrong.health.cure.vo.ef;

import com.drstrong.health.cure.vo.reserve.CureReserveLogs;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author lx
 * @date 2022/4/2 10:33
 */
@Data
@ApiModel
public class EfEvaluationVO {

    @ApiModelProperty("评价id")
    private Long id;

    @ApiModelProperty("评价状态：0待评价，1已评价")
    private Integer evaluateStatus;

    @ApiModelProperty("评价状态：0待评价，1已评价 2 审过通过 3审过不通过 4 精选")
    private String evaluateStatusString;

    @ApiModelProperty("分值")
    private BigDecimal score;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("头像url")
    private String headUrl;

    @ApiModelProperty("评价内容")
    private String content;

    /**
     * 认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善
     */
    @ApiModelProperty("认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善")
    private Integer status;


    @ApiModelProperty("职称")
    private String academicTitle;

    @ApiModelProperty("科室")
    private String departmentName;

    @ApiModelProperty(value = "操作日志")
    private List<CureReserveLogs> operationLog;

    @ApiModelProperty("患者名字")
    private String patientName;

    @ApiModelProperty("患者头像")
    private String patientHeadUrl;


    @ApiModelProperty("患者年龄")
    private String age;

    @ApiModelProperty("患者性别")
    private String gender;

    @ApiModelProperty("问诊Id")
    private String cureId;

    @ApiModelProperty("评价时间")
    private Date evaluateTime;

    @ApiModelProperty("评价人")
    private String evaluatorName;

    /**
     * 评价人类型 1 系统评价 2 患者  3 医助
     * */
    @ApiModelProperty("评价人类型 1 系统评价 2 患者  3 医助")
    private Integer evaluatorType;

    @ApiModelProperty("患者实名状态 0 未实名 1实名")
    private Integer patientStatus;
}
