package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 线下挂号消息卡片（29003，29004）
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfflineRegistrationMessage implements ImMessage {

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "医院ID")
    private Integer hospitalId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者名称")
    private String patientName;

    @ApiModelProperty(value = "患者电话号码")
    private String patientPhone;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "部门名称")
    private String departmentName;

    @ApiModelProperty(value = "预约时间列表")
    private List<Long> reserveDateList;

    @ApiModelProperty(value = "预约ID")
    private Long reserveId;

    @ApiModelProperty(value = "就诊时间")
    private String reserveDate;

    private String consultationTime;

    private String customDesc;

}
