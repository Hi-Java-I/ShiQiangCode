package cn.strong.letao.work.order.model.request;

import cn.strong.common.base.PageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.io.Serializable;

/**
 * 查询私聊工单列表请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:25.
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("查询私聊工单列表请求")
@Data
public class SelectWorkOrderListRequest extends PageRequest implements Serializable {


    @ApiModelProperty("工单类型")
    private Integer type;

    @ApiModelProperty("查询类型， 1:待处理, 2:已完成, 3:抄送, 4:创建")
    @Max(value = 4, message = "查询类型不合法")
    @Min(value = 1, message = "查询类型不合法")
    private Integer selectType;

    @ApiModelProperty("工单等级，10:低, 20:中, 30:高")
    private Integer priority;

    @ApiModelProperty("是否获取工单内容，true-返回工单内容（返回字段为processTitle）false-不返回工单内容")
    private Boolean isQueryProcess;


    @ApiModelProperty("工单业务类型，1:私聊工单, 2:建档工单, 5:待支付工单，20:自定义工单")
    private Integer businessType;

}
