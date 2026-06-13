package cn.strong.letao.work.order.model.response.healthResponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("查询数量返回结果")
public class TransferEventRespDto implements Serializable {

    @ApiModelProperty("转交状态 0:成功 1:存在处理中工单失效")
    private Integer transferStatus=0;

    @ApiModelProperty("处理中失效列表")
    private List<DoingInvalidWorkOrderInfo> doingInvalidIdList;
    @ApiModelProperty("失败列表")
    private List<Long> failIdList;
    @ApiModelProperty("成功列表")
    private List<Long> successIdList;
}
