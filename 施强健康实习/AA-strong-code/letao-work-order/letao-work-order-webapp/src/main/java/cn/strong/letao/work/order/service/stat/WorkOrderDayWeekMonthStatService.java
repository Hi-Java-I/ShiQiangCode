package cn.strong.letao.work.order.service.stat;

import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.vo.statistics.WorkOrderDayWeekMonthStatGroupVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 乐桃工单统计日周月表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
public interface WorkOrderDayWeekMonthStatService extends IService<WorkOrderDayWeekMonthStat> {

    List<WorkOrderDayWeekMonthStat> getWorkOrderDayWeekMonthStatList(WorkOrderDayWeekMonthStatQueryRequest req);

    List<WorkOrderDayWeekMonthStatGroupVO> getWorkOrderDayWeekMonthStatGroup(WorkOrderDayWeekMonthStatQueryRequest req);

}
