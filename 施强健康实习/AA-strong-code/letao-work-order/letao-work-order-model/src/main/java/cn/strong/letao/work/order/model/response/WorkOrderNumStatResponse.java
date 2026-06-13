package cn.strong.letao.work.order.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/26 14:35.
 */
@Data
@ApiModel("工单数量统计")
public class WorkOrderNumStatResponse implements Serializable {
    @ApiModelProperty("待办工单数量")
    private int stateOfPending;
    @ApiModelProperty("创建工单数量")
    private int stateOfCreate;
    @ApiModelProperty("完成工单数量")
    private int stateOfFinish;
    @ApiModelProperty("抄送工单数量")
    private int typeOfCc;

    public WorkOrderNumStatResponse() {
        this.stateOfPending = 0;
        this.stateOfCreate = 0;
        this.stateOfFinish = 0;
        this.typeOfCc = 0;
    }
}
