package cn.strong.letao.work.order.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * BD工单统计
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 10:21.
 */
@Data
@ApiModel("BD工单统计")
public class BdWorkOrderStatResponse implements Serializable {

    @ApiModelProperty("待处理工单数量")
    private Integer processed;
    @ApiModelProperty("已完成工单数量")
    private Integer finished;
    @ApiModelProperty("已失效工单数量")
    private Integer invalid;

    public BdWorkOrderStatResponse() {
        this.processed = 0;
        this.finished = 0;
        this.invalid = 0;
    }
}
