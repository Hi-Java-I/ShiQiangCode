package cn.strong.letao.work.order.service.stat.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.dao.mybatis.stat.WorkOrderDurationDayWeekMonthStatMapper;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDurationDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDurationDayWeekMonthStat;
import cn.strong.letao.work.order.service.stat.WorkOrderDurationDayWeekMonthStatService;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 乐桃工单耗时统计日周月表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
@Service
public class WorkOrderDurationDayWeekMonthStatServiceImpl extends CustomServiceImpl<WorkOrderDurationDayWeekMonthStatMapper, WorkOrderDurationDayWeekMonthStat> implements WorkOrderDurationDayWeekMonthStatService {

    @Override
    public List<WorkOrderDurationDayWeekMonthStat> getWorkOrderDurationStatList(WorkOrderDurationDayWeekMonthStatQueryRequest req) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(req.getStatDate()), WorkOrderDurationDayWeekMonthStat::getStatDate, req.getStatDate())
                .eq(Objects.nonNull(req.getStatType()), WorkOrderDurationDayWeekMonthStat::getStatType, req.getStatType())
                .eq(Objects.nonNull(req.getUserType()), WorkOrderDurationDayWeekMonthStat::getUserType, req.getUserType())
                .in(CollectionUtils.isNotEmpty(req.getUserIds()), WorkOrderDurationDayWeekMonthStat::getUserId, req.getUserIds())
                .list();
    }
}
