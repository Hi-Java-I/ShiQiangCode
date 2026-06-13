package cn.strong.letao.work.order.model.request.stat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 工单日周月统计数据查询 请求体
 * @author: dongzhengbei
 * @since: 2022.07.22 15:12
 */
@Data
@ApiModel("工单日周月 区间统计数据查询 请求体")
public class WorkOrderDurationDayWeekMonthStatQueryRequest extends WorkOrderDayWeekMonthStatQueryRequest implements Serializable {

    @ApiModelProperty("区间id列表")
    private List<Long> sectionIds;

}
