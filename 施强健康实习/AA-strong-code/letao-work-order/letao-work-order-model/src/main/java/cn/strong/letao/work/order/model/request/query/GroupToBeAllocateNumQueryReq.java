package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@ApiModel("分组查询工单业务类型对应的待分配工单数量 查询请求")
@Data
public class GroupToBeAllocateNumQueryReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "机构id不能为空")
    @ApiModelProperty(value = "机构id：1-施强健康")
    private Integer tenantId;

    @ApiModelProperty(value = "工单业务类型列表")
    private List<Integer> businessTypes;

    @ApiModelProperty(value = "工单类型：1001-BD销售；1002-健管")
    private Integer type;

}
