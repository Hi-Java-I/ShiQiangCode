package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("工单信息返回")
public class WorkOrderInfoByAssistantDto implements Serializable {

    private Long id;

    /**
     * 工单标题
     */
    private String title;

    /**
     * 业务类型 1私聊工单 2建档工单 3随访确认工单 4疗效追踪工单
     */
    private Integer businessType;

    /**
     * 工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单
     */
    private Integer type;

    /**
     * 工单等级，10:低;20:中;30:高;
     */
    private Integer priority;

    /**
     * 工单来源，1:系统;2:个人;
     */
    private Integer source;

    /**
     * 工单状态，1:待分配，100:待处理,101:处理中 200:已完成;300:已过期;400:已失效;
     */
    private Integer state;

    /**
     * 子状态  json  second_state 子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效'
     */
    private String subState;

    /**
     * 关联的工单id,例如：如果工单类型为跟进工单或抄送工单，则关联的工单id为BD工单id
     */
    private Long parentId;


    /**
     * 系统类型ID
     */
    private Integer systemId;

    /**
     * 工单备注
     */
    private String remark;

    /**
     * 工单所属用户id
     */
    private Long belongUserId;

    /**
     * 工单完成用户id
     */
    private Long completeUserId;

    /**
     * 工单开始时间
     */
    private LocalDateTime startTime;

    /**
     * 工单超时时间
     */
    private LocalDateTime timeoutTime;

    /**
     * 工单完成时间
     */
    private LocalDateTime completeTime;


    /**
     * 工单完成耗时
     */
    private Long duration;

    /**
     * 扩展信息,json格式
     */
    private String extraInfo;

    /**
     * 创建时间
     */
    private LocalDateTime createdOn;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime modifiedOn;

    /**
     * 修改人
     */
    private Long modifiedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Boolean isDeleted;
    /**
     * 租户id
     */
    private Integer tenantId;
}
