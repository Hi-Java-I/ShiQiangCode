package cn.strong.letao.work.order.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderInfoPostGre与WorkorderInfo 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper()
public interface WorkOrderInfoPgConvert {
    WorkOrderInfoPgConvert INSTANCE = Mappers.getMapper(WorkOrderInfoPgConvert.class);

    WorkorderInfo toDTO(WorkorderInfoPostGre entity);

    WorkorderInfoPostGre fromDTO(WorkorderInfo dto);

    List<WorkorderInfo> toDTOs(List<WorkorderInfoPostGre> entities);
    Page<WorkorderInfo> toDTOPage(Page<WorkorderInfoPostGre> entityPage);

}
