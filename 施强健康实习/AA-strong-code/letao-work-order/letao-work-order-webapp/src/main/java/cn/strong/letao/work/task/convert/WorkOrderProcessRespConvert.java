package cn.strong.letao.work.task.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessRespDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderProcess与WorkOrderProcessRespDto 转换类
 *
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper
public interface WorkOrderProcessRespConvert {
    WorkOrderProcessRespConvert INSTANCE = Mappers.getMapper(WorkOrderProcessRespConvert.class);

    TaskProcess fromDTO(WorkOrderProcessRespDto dto);

    WorkOrderProcessRespDto toDTO(TaskProcess entity);

    List<WorkOrderProcessRespDto> toDTOs(List<TaskProcess> entities);

    Page<WorkOrderProcessRespDto> toDTOPage(Page<TaskProcess> entityPage);

}
