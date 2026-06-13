package cn.strong.letao.work.order.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfoClickHouse;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderInfoClickHouse与WorkOrderInfoRespDto 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper()
public interface WorkOrderInfoClickHouseConvert {
    WorkOrderInfoClickHouseConvert INSTANCE = Mappers.getMapper(WorkOrderInfoClickHouseConvert.class);

    WorkOrderInfoRespDto toDTO(WorkorderInfoClickHouse entity);

    WorkorderInfoClickHouse fromDTO(WorkOrderInfoRespDto dto);

    List<WorkOrderInfoRespDto> toDTOs(List<WorkorderInfoClickHouse> entities);
    Page<WorkOrderInfoRespDto> toDTOPage(Page<WorkorderInfoClickHouse> entityPage);

}
