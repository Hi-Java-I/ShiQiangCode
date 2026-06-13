package cn.strong.letao.work.order.service.stat;

import cn.strong.letao.work.order.model.request.stat.WorkOrderDurationDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDurationDayWeekMonthStat;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 乐桃工单耗时统计日周月表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
public interface WorkOrderDurationDayWeekMonthStatService extends IService<WorkOrderDurationDayWeekMonthStat> {

    List<WorkOrderDurationDayWeekMonthStat> getWorkOrderDurationStatList(WorkOrderDurationDayWeekMonthStatQueryRequest req);

}
