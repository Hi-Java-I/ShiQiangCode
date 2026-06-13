package cn.strong.letao.work.order.model.response.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "工单挂起响应对象")
public class BizSuspendResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "工单类型")
    private Integer type;

}
