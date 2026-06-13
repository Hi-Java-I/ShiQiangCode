package cn.strong.letao.work.order.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderProcessResp;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderProcess与WorkOrderProcessResp 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper
public interface WorkOrderProcessConvert {
    WorkOrderProcessConvert INSTANCE = Mappers.getMapper(WorkOrderProcessConvert.class);

    WorkOrderProcessResp toDTO(WorkorderProcess entity);

    WorkorderProcess fromDTO(WorkOrderProcessResp dto);

    List<WorkOrderProcessResp> toDTOs(List<WorkorderProcess> entities);
    Page<WorkOrderProcessResp> toDTOPage(Page<WorkorderProcess> entityPage);

}
