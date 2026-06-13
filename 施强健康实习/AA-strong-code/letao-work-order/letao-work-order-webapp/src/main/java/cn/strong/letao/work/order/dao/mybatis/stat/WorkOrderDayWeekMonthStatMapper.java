package cn.strong.letao.work.order.dao.mybatis.stat;

import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.vo.statistics.WorkOrderDayWeekMonthStatGroupVO;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;

import java.util.List;

/**
 * <p>
 * 乐桃工单统计日周月表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
public interface WorkOrderDayWeekMonthStatMapper extends CustomBaseMapper<WorkOrderDayWeekMonthStat> {

    List<WorkOrderDayWeekMonthStatGroupVO> getWorkOrderDayWeekMonthStatGroup(WorkOrderDayWeekMonthStatQueryRequest req);
}
