package cn.strong.letao.work.order.model.request.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author wangjie
 * 2023/1/31 20:13
 */
@ApiModel("工单日志查询")
@Data
public class QueryProcessReq implements Serializable {

    @ApiModelProperty("开始时间")
    private Date startTime;

    @ApiModelProperty("结束时间")
    private Date endTime;
}
