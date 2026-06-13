package cn.strong.letao.work.order.core.mq.dto;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Api("销售创建工单dto")
public class HealthWorkOrderCreateDto implements Serializable {

    @ApiModelProperty("erp编号列表")
    private List<String> erpSnList;
}
