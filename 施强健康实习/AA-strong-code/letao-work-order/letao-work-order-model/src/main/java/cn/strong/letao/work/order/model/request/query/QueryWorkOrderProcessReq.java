package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("查询工单处理过程请求")
public class QueryWorkOrderProcessReq implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 注：工单id、工单id列表至少有一个必填
     */
    @ApiModelProperty("工单ID")
    private Long workorderId;

    @ApiModelProperty("工单ID列表")
    private Set<Long> workorderIds;

    @ApiModelProperty("工单类型：1001-BD；1002-医助")
    private Integer workorderType;

    @ApiModelProperty("流程事件类型")
    private Integer processEventType;

    @ApiModelProperty("流程事件类型列表")
    private Set<Integer> processEventTypes;

}