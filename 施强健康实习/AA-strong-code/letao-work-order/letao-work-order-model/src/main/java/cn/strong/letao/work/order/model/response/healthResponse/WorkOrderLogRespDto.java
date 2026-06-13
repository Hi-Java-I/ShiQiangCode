package cn.strong.letao.work.order.model.response.healthResponse;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单日志dto
 * @author wangjie
 * 2023/2/6 19:47
 */
@ApiModel("工单日志及信息")
@Data
public class WorkOrderLogRespDto implements Serializable {

    @ApiModelProperty("工单记录id")
    private Long id;

    @ApiModelProperty("工单id")
    private Long workorderId;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("工单创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime workOrderCreatedOn;

    @ApiModelProperty("工单过期时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String ucPatientName;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String ucDoctorName;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("工单状态")
    private Integer processState;

    @ApiModelProperty("工单子状态")
    private String subState;

    @ApiModelProperty("状态记录时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

}
