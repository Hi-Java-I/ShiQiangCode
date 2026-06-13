package cn.strong.letao.work.order.model.response.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/11/2 11:00
 */
@ApiModel("分组查询待处理工单数返回结果")
@Data
public class GroupPendingNumRespDto implements Serializable {

    @ApiModelProperty("归属用户ID")
    private Long belongUserId;

    @ApiModelProperty("待处理工单数")
    private Long pendingNum;

}
