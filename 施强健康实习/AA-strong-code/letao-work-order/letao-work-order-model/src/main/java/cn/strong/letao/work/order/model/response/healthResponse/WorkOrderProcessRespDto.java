package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("工单处理过程")
public class WorkOrderProcessRespDto implements Serializable {

    @ApiModelProperty("工单流程id")
    private Long id;

    @ApiModelProperty("工单id")
    private Long workorderId;

    @ApiModelProperty("工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单")
    private Integer workorderType;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("流程事件类型")
    private Integer processEventType;

    @ApiModelProperty("流程状态，同工单状态")
    private Integer processState;

    @ApiModelProperty("流程处理人信息,json格式")
    private String userInfo;

    @ApiModelProperty("内容,json格式")
    private String content;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdOn;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    private LocalDateTime modifiedOn;

    @ApiModelProperty("修改人")
    private Long modifiedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Boolean isDeleted;

    @ApiModelProperty("租户id")
    private Integer tenantId;

    /**
     *  '子状态 secondState:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期 '
     */
    @ApiModelProperty("子状态 secondState:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期 ")
    private String subState;

    @ApiModelProperty("任务子状态中的二级状态：6-过期")
    private Integer subStateSecondState;
}
