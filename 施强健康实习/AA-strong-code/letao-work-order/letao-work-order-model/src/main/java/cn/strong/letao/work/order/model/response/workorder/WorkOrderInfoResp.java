package cn.strong.letao.work.order.model.response.workorder;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("工单信息响应对象")
public class WorkOrderInfoResp implements Serializable {

    @ApiModelProperty("工单id")
    private Long id;

    @ApiModelProperty("工单标题")
    private String title;

    @ApiModelProperty("工单业务类型：1-私聊工单；2-建档工单；3-随访确认工单；4-疗效追踪工单")
    private Integer businessType;

    @ApiModelProperty("工单类型：1001-销售；1002-健管")
    private Integer type;

    @ApiModelProperty("工单等级：10-低；20-中；30-高")
    private Integer priority;

    @ApiModelProperty("工单来源：1-系统；2-个人")
    private Integer source;

    @ApiModelProperty("工单状态：1-待分配；100-待处理；101-处理中；200-已完成；400-已失效")
    private Integer state;

    @ApiModelProperty("子状态：1-已解决；2-未解决；3-无需解决；4-条件失效；5-超时失效；6-过期")
    private Integer subStateSecondState;

    @ApiModelProperty("关联的工单id,例如：如果工单类型为跟进工单或抄送工单，则关联的工单id为BD工单id")
    private Long parentId;

    @ApiModelProperty("工单备注")
    private String remark;

    @ApiModelProperty("工单所属用户id")
    private Long belongUserId;

    @ApiModelProperty("工单开始时间(分配时间)")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("工单超时时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    @ApiModelProperty("工单完成时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completeTime;

    @ApiModelProperty("处理时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTime;

    @ApiModelProperty("工单完成耗时")
    private Long duration;

    @ApiModelProperty("扩展信息,json格式")
    private String extraInfo;

    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime modifiedOn;

    @ApiModelProperty("修改人")
    private Long modifiedBy;

    @ApiModelProperty("已分配次数")
    private Integer allocatedNum;

    @ApiModelProperty("工单状态标签：1-自动完成；2-健管完成")
    private Integer stateTag;

    @ApiModelProperty("工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起")
    private Integer suspendTag;

    @ApiModelProperty("关联工单标识")
    private Long relationSign;
}
