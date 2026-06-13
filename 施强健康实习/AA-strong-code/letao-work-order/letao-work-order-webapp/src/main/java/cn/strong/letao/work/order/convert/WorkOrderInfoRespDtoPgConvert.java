package cn.strong.letao.work.order.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderInfoPostGre与WorkOrderInfoRespDto 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper()
public interface WorkOrderInfoRespDtoPgConvert {
    WorkOrderInfoRespDtoPgConvert INSTANCE = Mappers.getMapper(WorkOrderInfoRespDtoPgConvert.class);

    WorkOrderInfoRespDto toDTO(WorkorderInfoPostGre entity);

    WorkorderInfoPostGre fromDTO(WorkOrderInfoRespDto dto);

    List<WorkOrderInfoRespDto> toDTOs(List<WorkorderInfoPostGre> entities);
    Page<WorkOrderInfoRespDto> toDTOPage(Page<WorkorderInfoPostGre> entityPage);

}
