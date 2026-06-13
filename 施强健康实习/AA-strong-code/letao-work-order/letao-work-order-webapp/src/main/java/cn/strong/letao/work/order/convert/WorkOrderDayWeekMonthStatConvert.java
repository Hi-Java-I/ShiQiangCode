package cn.strong.letao.work.order.convert;

import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.vo.statistics.WorkOrderDayWeekMonthStatVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author Mars
 * @date 2022/5/29 22:10
 */
@Mapper
public interface WorkOrderDayWeekMonthStatConvert {
    WorkOrderDayWeekMonthStatConvert INSTANCE = Mappers.getMapper(WorkOrderDayWeekMonthStatConvert.class);

    WorkOrderDayWeekMonthStatVO toVo(WorkOrderDayWeekMonthStat entity);

    List<WorkOrderDayWeekMonthStatVO> toVos(List<WorkOrderDayWeekMonthStat> entities);

}
