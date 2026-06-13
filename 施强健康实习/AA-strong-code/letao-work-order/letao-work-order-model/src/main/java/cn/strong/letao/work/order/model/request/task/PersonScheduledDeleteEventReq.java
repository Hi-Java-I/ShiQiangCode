package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author szz
 * @date 2023/5/31 17:40
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel("个人日程删除事件请求")
@Data
public class PersonScheduledDeleteEventReq extends TaskDeleteEventReq {

    @ApiModelProperty("操作模式（是重复日程时有效）：0-仅删除当前日程；1-删除自己及后续日程；2-删除所有日程")
    private Integer opMode;

}
