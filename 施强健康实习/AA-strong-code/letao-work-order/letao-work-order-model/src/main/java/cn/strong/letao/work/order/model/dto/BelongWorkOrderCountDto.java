package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("处理人工单数量")
public class BelongWorkOrderCountDto {

    @ApiModelProperty("工单属于人id")
    private Long belongUserId;
    @ApiModelProperty("数量")
    private Integer countNum;
}
