package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author wj
 */
@Data
@ApiModel("复诊提醒失效")
public class ReminderInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("失效类型-1:患者在线问诊或预约挂号 2:新增用药计划 3.bd点击日程-去处理 4.bd私聊/群聊 5.虚拟电话")
    private Integer invalidType;
    @ApiModelProperty("处方id")
    private Long prescriptionId;
    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("新增用药计划时间")
    private Date medicationEndTime;
}
