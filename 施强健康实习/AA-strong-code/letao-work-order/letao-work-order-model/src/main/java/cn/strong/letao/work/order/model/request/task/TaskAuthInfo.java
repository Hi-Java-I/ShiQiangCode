package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/3/31 10:13
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel("任务认证信息")
public class TaskAuthInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("操作人ID")
    private Long operatorId;

    @ApiModelProperty("机构ID")
    private Long orgRootId;

    @ApiModelProperty("系统ID：3-值日值周")
    private Long systemId;

}
