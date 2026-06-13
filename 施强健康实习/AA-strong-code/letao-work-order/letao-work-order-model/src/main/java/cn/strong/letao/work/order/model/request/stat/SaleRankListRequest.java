package cn.strong.letao.work.order.model.request.stat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/12/5 15:12
 */
@Data
@ApiModel("销售排名列表 请求")
public class SaleRankListRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("erp编号")
    private String erpId;

    @ApiModelProperty("时间类型 3-本周，5-本月，6-上月")
    private Integer dateType;

    @ApiModelProperty("排序类型 0-无，1-销售额升序，2-销售额降序，3-服务数升序，4-服务数降序")
    private Integer sortType;

}
