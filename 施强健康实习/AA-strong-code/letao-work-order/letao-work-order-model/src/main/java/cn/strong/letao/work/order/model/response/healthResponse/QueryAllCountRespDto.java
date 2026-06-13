package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("返回结果")
public class QueryAllCountRespDto implements Serializable {

    @ApiModelProperty("状态")
    private Integer state;

    @ApiModelProperty("数量")
    private Integer countNum;
}
