package com.drstrong.health.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author Zan
 * @Create 2024/12/17 11:48
 * @ClassName: WorkOrderInfoVO
 * @Description : 工单转换类（WorkOrderInfoRespDto）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    @ApiModelProperty("工单标题")
    private String title;
    @ApiModelProperty("工单业务类型 1私聊工单 2建档工单 3随访确认工单 4疗效追踪工单")
    private Integer businessType;
    @ApiModelProperty("工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单")
    private Integer type;
    @ApiModelProperty("工单等级，10:低;20:中;30:高;")
    private Integer priority;
    @ApiModelProperty("工单来源，1:系统;2:个人;")
    private Integer source;
    @ApiModelProperty("工单状态，1:待分配，100:待处理,101:处理中 200:已完成;400:已失效;")
    private Integer state;
    @ApiModelProperty("子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6过期")
    private String subState;
    @ApiModelProperty("关联的工单id,例如：如果工单类型为跟进工单或抄送工单，则关联的工单id为BD工单id")
    private Long parentId;
    @ApiModelProperty("工单备注")
    private String remark;
    @ApiModelProperty("工单所属用户id")
    private Long belongUserId;
    @ApiModelProperty("工单完成用户id")
    private Long completeUserId;
    @ApiModelProperty("工单开始时间(分配时间)")
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime startTime;
    @ApiModelProperty("工单超时时间")
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime timeoutTime;
    @ApiModelProperty("工单完成时间")
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime completeTime;
    @ApiModelProperty("处理时间")
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime dealTime;
    @ApiModelProperty("工单完成耗时")
    private Long duration;
    @ApiModelProperty("扩展信息,json格式")
    private String extraInfo;
    @ApiModelProperty("创建时间")
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime createdOn;
    @ApiModelProperty("创建人")
    private Long createdBy;
    @ApiModelProperty("修改时间")
    @JsonFormat(
            shape = JsonFormat.Shape.STRING,
            pattern = "yyyy-MM-dd HH:mm:ss"
    )
    private LocalDateTime modifiedOn;
    @ApiModelProperty("修改人")
    private Long modifiedBy;
    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Boolean isDeleted;
    @ApiModelProperty("租户id")
    private Integer tenantId;
    @ApiModelProperty("已分配次数")
    private Integer allocatedNum;
    @ApiModelProperty("工单状态标签：1-自动完成；2-健管完成")
    private Integer stateTag;
    @ApiModelProperty("工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起")
    private Integer suspendTag;
    @ApiModelProperty("关联工单标识")
    private Long relationSign;
    @ApiModelProperty("相关联健管工单id")
    private Long daWorkOrderId;
}
