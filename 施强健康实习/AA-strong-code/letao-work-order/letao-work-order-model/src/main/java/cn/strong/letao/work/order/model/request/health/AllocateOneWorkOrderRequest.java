package cn.strong.letao.work.order.model.request.health;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("系统重新分配一条工单")
public class AllocateOneWorkOrderRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "医助的erpId", required = true)
    private String erpId;

    @ApiModelProperty(value = "医助的userName", required = true)
    private String userName;

}
