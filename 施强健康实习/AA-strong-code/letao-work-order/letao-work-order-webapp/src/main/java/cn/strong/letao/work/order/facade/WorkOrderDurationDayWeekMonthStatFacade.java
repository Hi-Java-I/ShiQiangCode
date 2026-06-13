package cn.strong.letao.work.order.facade;

import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDurationDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDurationDayWeekMonthStat;
import cn.strong.letao.work.order.service.stat.WorkOrderDurationDayWeekMonthStatService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author: dongzhengbei
 * @since: 2022.07.22 14:53
 */
@Component
public class WorkOrderDurationDayWeekMonthStatFacade {

    @Resource
    private WorkOrderDurationDayWeekMonthStatService durationDayWeekMonthStatService;

    public List<WorkOrderDurationDayWeekMonthStat> findSectionTimeList(WorkOrderDurationDayWeekMonthStatQueryRequest query) {
        LambdaQueryWrapper<WorkOrderDurationDayWeekMonthStat> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WorkOrderDurationDayWeekMonthStat::getSectionId, query.getSectionIds());
        queryWrapper.eq(WorkOrderDurationDayWeekMonthStat::getStatDate, query.getStatDate());
        queryWrapper.eq(WorkOrderDurationDayWeekMonthStat::getStatType, query.getStatType());
        queryWrapper.eq(WorkOrderDurationDayWeekMonthStat::getUserType, query.getUserType());
        queryWrapper.in(CollectionUtils.isNotEmpty(query.getUserIds()), WorkOrderDurationDayWeekMonthStat::getUserId, query.getUserIds());
        return durationDayWeekMonthStatService.list(queryWrapper);
    }
}
