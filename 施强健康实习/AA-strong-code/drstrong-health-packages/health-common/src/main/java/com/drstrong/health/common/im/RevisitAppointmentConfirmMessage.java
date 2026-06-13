package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 复诊预约单 （29020 29021 29022 29023）
 * 确认复诊日期, 生成复诊预约单
 * @author xushaohua
 * @date 2024/4/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevisitAppointmentConfirmMessage implements ImMessage {

    @ApiModelProperty(value = "预约ID")
    private Long reserveId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "医院ID")
    private Integer hospitalId;

    @ApiModelProperty(value = "部门名称")
    private String departmentName;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者名称")
    private String patientName;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "就诊时间")
    private Date reserveDate;

    @ApiModelProperty(value = "就诊时间")
    private String reserveDateStr;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
    private Integer businessSourceType;

    @ApiModelProperty(value = "业务id 病历时为病历的mongoId")
    private String businessSourceId;

    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    /**
     * 29020：已确认复诊日期，生成复诊预约单
     * 29021：
     * 29022：
     */
    @ApiModelProperty(value = "文案描述字段：已确认复诊日期，生成复诊预约单")
    private String customDesc;

    @ApiModelProperty(value = "按钮展示标识 0-隐藏  1-展示  为null时默认也展示")
    private Integer buttonFlag = 1;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "卡片下方文案")
    private String underLineDesc;

}
