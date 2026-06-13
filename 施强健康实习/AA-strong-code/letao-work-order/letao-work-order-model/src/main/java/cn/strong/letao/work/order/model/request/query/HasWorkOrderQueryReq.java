package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel("判断某个人是否有工单 查询请求")
@Data
public class HasWorkOrderQueryReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "机构id不能为空")
    @ApiModelProperty(value = "机构id：1-施强健康")
    private Integer tenantId;

    @NotNull(message = "所属用户id不能为空")
    @ApiModelProperty(value = "所属用户id")
    private Long belongUserId;

    @ApiModelProperty(value = "工单状态")
    private Integer state;

    @ApiModelProperty(value = "工单类型：1001-BD销售；1002-健管")
    private Integer type;

}
