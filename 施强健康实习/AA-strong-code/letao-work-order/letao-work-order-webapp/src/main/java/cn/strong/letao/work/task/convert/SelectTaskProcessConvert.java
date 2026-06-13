package cn.strong.letao.work.task.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.order.model.response.task.SelectTaskProcessResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderProcess与SelectTaskProcessResp 转换类
 *
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper
public interface SelectTaskProcessConvert {
    SelectTaskProcessConvert INSTANCE = Mappers.getMapper(SelectTaskProcessConvert.class);

    TaskProcess fromDTO(SelectTaskProcessResp dto);

    @Mapping(source = "workorderId", target = "taskId")
    @Mapping(source = "workorderType", target = "type")
    @Mapping(source = "id", target = "processId")
    @Mapping(source = "content", target = "processContent")
    SelectTaskProcessResp toDTO(TaskProcess entity);

    List<SelectTaskProcessResp> toDTOs(List<TaskProcess> entities);

    Page<SelectTaskProcessResp> toDTOPage(Page<TaskProcess> entityPage);

}
