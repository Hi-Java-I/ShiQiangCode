package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("工单数量结果")
public class QueryWorkOrderCountDto implements Serializable {
    @ApiModelProperty("状态")
    private Integer state;
    @ApiModelProperty("数量")
    private Integer countNum;
}
