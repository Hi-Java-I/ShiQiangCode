package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("查询任务参与者请求")
public class SelectTaskParticipantReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "任务ID不能为空")
    @ApiModelProperty(value = "任务ID", required = true)
    private Long taskId;

    @ApiModelProperty("参与者类型：1-负责人；2-抄送人")
    private Integer participantType;

}