package com.drstrong.health.common.vo.workBench;

import com.drstrong.health.common.model.PageResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 复诊预约明细数据
 *
 * @author zhangzhenwu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitAppointmentDetailVO {

    @ApiModelProperty("1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("预约线上复诊数")
    private Integer appointmentOnlineCnt;

    @ApiModelProperty("预约线下复诊数")
    private Integer appointmentOfflineCnt;

    @ApiModelProperty("复诊确认数")
    private Integer appointmentConfirmCnt;

    @ApiModelProperty("预约线上未复诊人数")
    private Integer noReserveCntOnline;

    @ApiModelProperty("预约线上已复诊人数")
    private Integer reserveCntOnline;

    @ApiModelProperty("预约线下未复诊人数")
    private Integer noReserveCntOffline;

    @ApiModelProperty("预约线下已复诊人数")
    private Integer reserveCntOffline;

    @ApiModelProperty("患者列表")
    private PageResult<VisitAppointmentPatientInfoVO> patientInfoList;
    @ApiModelProperty("未复诊详情")
    private PageResult<UnCompleteDetailVO> reserveUnDetails;
    @ApiModelProperty("已复诊详情")
    private PageResult<CompleteDetailAgainVO> reserveDetails;

}
