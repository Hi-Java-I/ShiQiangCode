package cn.strong.letao.work.order.model.response.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author Mars
 * @date 2022/12/5 15:10
 */
@ApiModel("销售排名列表 响应")
@Data
public class SaleRankListResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("员工茴茴编号")
    private Long userId;

    @ApiModelProperty("员工erp编号")
    private String erpId;

    @ApiModelProperty("员工姓名")
    private String staffName;

    @ApiModelProperty("销售额")
    private BigDecimal sales;

    @ApiModelProperty("当期服务数")
    private BigDecimal recomCnt;

}