package cn.strong.letao.work.task.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 任务实体与SelectTaskListResp 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper
public interface SelectTaskConvert {
    SelectTaskConvert INSTANCE = Mappers.getMapper(SelectTaskConvert.class);

    @Mapping(source = "id", target = "taskId")
    SelectTaskResp toDTO(TaskInfo entity);

    TaskInfo fromDTO(SelectTaskResp dto);

    List<SelectTaskResp> toDTOs(List<TaskInfo> entities);
    Page<SelectTaskResp> toDTOPage(Page<TaskInfo> entityPage);

}
