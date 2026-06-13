package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wangjie
 * 2022/12/28 15:39
 */
@Data
@ApiModel("处理中失效工单列表")
public class DoingInvalidWorkOrderInfo implements Serializable {

    @ApiModelProperty("工单id")
    private Long id;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;
}
