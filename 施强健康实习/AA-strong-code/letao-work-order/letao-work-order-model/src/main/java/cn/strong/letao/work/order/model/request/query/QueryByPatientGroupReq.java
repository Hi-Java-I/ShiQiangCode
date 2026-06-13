package cn.strong.letao.work.order.model.request.query;

import cn.strong.common.base.SortedPageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/11/2 11:55
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("根据工单群组查询工单请求")
public class QueryByPatientGroupReq extends SortedPageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "机构id不能为空")
    @ApiModelProperty(value = "机构id：1-施强健康")
    private Integer tenantId;

    @ApiModelProperty(value = "医患群id")
    private String doctorPatientGroupId;

    @ApiModelProperty(value = "私聊群id")
    private String assistantPatientGroupId;

    @ApiModelProperty(value = "工单状态")
    private List<Integer> state;

    @ApiModelProperty(value = "工单状态列表")
    private List<Integer> states;

    @ApiModelProperty("工单类型：1001-销售；1002-健管")
    private Integer type;

}
