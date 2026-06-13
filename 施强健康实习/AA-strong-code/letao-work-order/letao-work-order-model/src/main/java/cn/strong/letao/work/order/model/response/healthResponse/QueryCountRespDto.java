package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("查询数量返回结果")
public class QueryCountRespDto implements Serializable {

    @ApiModelProperty("待处理数量")
    private Integer pendingCount=0;

    @ApiModelProperty("处理中数量")
    private Integer doingCount=0;

}
