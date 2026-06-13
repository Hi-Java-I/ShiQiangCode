package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wangjie
 * 2022/12/28 14:57
 */
@Data
@ApiModel("关联工单信息")
public class RelationWorkOrderInfo implements Serializable {

    @ApiModelProperty("工单id")
    private Long id;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;
}
