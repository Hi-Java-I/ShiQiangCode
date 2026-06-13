package cn.strong.letao.work.order.model.response.statistics;

import cn.strong.letao.work.order.vo.statistics.DailyWorkOrderVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2022/9/23 0:20
 */
@ApiModel("每日工单处理 响应")
@Data
public class DailyWorkOrderResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("不同业务类型的工单统计列表")
    private List<DailyWorkOrderVO> dailyWorkOrderList;

}
