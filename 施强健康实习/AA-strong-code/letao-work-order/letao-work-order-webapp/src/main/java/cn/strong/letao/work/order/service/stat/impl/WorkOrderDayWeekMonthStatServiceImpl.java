package cn.strong.letao.work.order.service.stat.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.dao.mybatis.stat.WorkOrderDayWeekMonthStatMapper;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.service.stat.WorkOrderDayWeekMonthStatService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.vo.statistics.WorkOrderDayWeekMonthStatGroupVO;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 乐桃工单统计日周月表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-22
 */
@Service
public class WorkOrderDayWeekMonthStatServiceImpl extends CustomServiceImpl<WorkOrderDayWeekMonthStatMapper, WorkOrderDayWeekMonthStat> implements WorkOrderDayWeekMonthStatService {

    @Override
    public List<WorkOrderDayWeekMonthStat> getWorkOrderDayWeekMonthStatList(WorkOrderDayWeekMonthStatQueryRequest req) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(req.getUserId()), WorkOrderDayWeekMonthStat::getUserId, req.getUserId())
                .eq(Objects.nonNull(req.getStatDate()), WorkOrderDayWeekMonthStat::getStatDate, DateUtil.dateToStr(req.getStatDate(),null))
                .eq(Objects.nonNull(req.getStatType()), WorkOrderDayWeekMonthStat::getStatType, req.getStatType())
                .eq(Objects.nonNull(req.getUserType()), WorkOrderDayWeekMonthStat::getUserType, req.getUserType())
                .in(Objects.nonNull(req.getUserTypes()), WorkOrderDayWeekMonthStat::getUserType, req.getUserTypes())
                .in(CollectionUtils.isNotEmpty(req.getUserIds()), WorkOrderDayWeekMonthStat::getUserId, req.getUserIds())
                .ge(Objects.nonNull(req.getStatDateFrom()), WorkOrderDayWeekMonthStat::getStatDate, req.getStatDateFrom())
                .le(Objects.nonNull(req.getStatDateTo()), WorkOrderDayWeekMonthStat::getStatDate, req.getStatDateTo())
                .eq(Objects.nonNull(req.getBusinessType()),WorkOrderDayWeekMonthStat::getBusinessType,req.getBusinessType())
                .in(CollectionUtils.isNotEmpty(req.getBusinessTypes()), WorkOrderDayWeekMonthStat::getBusinessType, req.getBusinessTypes())
                .list();
    }

    @Override
    public List<WorkOrderDayWeekMonthStatGroupVO> getWorkOrderDayWeekMonthStatGroup(WorkOrderDayWeekMonthStatQueryRequest req) {
        return baseMapper.getWorkOrderDayWeekMonthStatGroup(req);
    }
}
