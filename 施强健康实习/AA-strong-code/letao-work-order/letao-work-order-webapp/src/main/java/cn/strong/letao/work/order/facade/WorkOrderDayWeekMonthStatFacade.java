package cn.strong.letao.work.order.facade;

import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.service.stat.WorkOrderDayWeekMonthStatService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author: dongzhengbei
 * @since: 2022.07.22 14:53
 */
@Component
public class WorkOrderDayWeekMonthStatFacade {

    @Resource
    private WorkOrderDayWeekMonthStatService dayWeekMonthStatService;

    public List<WorkOrderDayWeekMonthStat> findDateStatList(WorkOrderDayWeekMonthStatQueryRequest query) {
        LambdaQueryWrapper<WorkOrderDayWeekMonthStat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkOrderDayWeekMonthStat::getStatDate, query.getStatDate());
        queryWrapper.eq(WorkOrderDayWeekMonthStat::getStatType, query.getStatType());
        queryWrapper.eq(WorkOrderDayWeekMonthStat::getUserType, query.getUserType());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getUserIds()), WorkOrderDayWeekMonthStat::getUserId, query.getUserIds());
        return dayWeekMonthStatService.list(queryWrapper);
    }
}
