package cn.strong.letao.work.order.model.response.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "工单响应对象")
public class WorkOrderResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单ID列表")
    private Set<Long> workOrderIds;

    @ApiModelProperty("工单是否已经存在")
    private Boolean hasExist;


    @ApiModelProperty("工单业务类型列表")
    private Set<Integer> workOrderBusinessTypes;

}
