package cn.strong.letao.work.order.model.request.transfer;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Api("销售换绑参数")
public class SaleChangeEventReq extends WorkOrderEventReq {

    @ApiModelProperty("销售id")
    private Long belongUserId;
    @ApiModelProperty("销售erp号")
    private String belongUserErpSn;
    @ApiModelProperty("医生id")
    private List<Long> doctorIdList;


    @ApiModelProperty("新销售姓名")
    private String newBelongUserName;
    @ApiModelProperty("新销售id")
    private Long newBelongUserId;
    @ApiModelProperty("新销售erp号")
    private String newBelongUserErpSn;

}
