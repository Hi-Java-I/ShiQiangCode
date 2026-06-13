package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.model.dto.MessageInfoDTO;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * 任务事件请求基类
 * 
 * @author Mars
 * @date 2023/4/6 16:33
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskBaseEventReq extends TaskBaseStateReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("是否使用默认的用户流程标题")
    private Boolean hasDefaultUserProcessTitle;

    @ApiModelProperty("临时-消息体")
    private MessageInfoDTO messageInfoDTO;

    @ApiModelProperty("向上级联更新编码")
    private String upCascadeUpdateStrategy;

    @ApiModelProperty("向上级联更新状态")
    private Integer upCascadeUpdateState;

    @ApiModelProperty("向下级联更新编码")
    private String downCascadeUpdateStrategy;

    @ApiModelProperty("向下级联更新状态")
    private Integer downCascadeUpdateState;

    @ApiModelProperty("向下级联更新忽略状态列表")
    private List<Integer> downIgnoreUpdateStates;

    @ApiModelProperty("兄弟节点级联更新编码")
    private String brotherCascadeUpdateStrategy;

    @ApiModelProperty("兄弟节点级联更新状态")
    private Integer brotherCascadeUpdateState;

    @ApiModelProperty("是否删除关联关系")
    private Boolean hasDeleteRelation;

    @ApiModelProperty("是否删除关联任务")
    private Boolean hasDeleteRelationTask;

    @ApiModelProperty("是否不记录处理过程")
    private Boolean hasNoProcess;

    @ApiModelProperty("自定义待办/日程的跳转路径")
    private String targetUrl;

    @ApiModelProperty("自定义多段待办/日程的跳转路径")
    private List<UrlDTO> targetUrls;

    @Length(max = 300, message = "信息文案不能超过300个字")
    @ApiModelProperty("自定义待办/日程的信息文案")
    private String msgText;

    @Length(max = 50, message = "信息标题不能超过50个字")
    @ApiModelProperty("自定义待办/日程的信息标题")
    private String msgTitle;

}
