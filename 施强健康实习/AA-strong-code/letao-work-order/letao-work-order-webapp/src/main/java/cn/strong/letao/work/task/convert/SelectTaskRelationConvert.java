package cn.strong.letao.work.task.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.response.task.TaskRelationResp;
import cn.strong.letao.work.task.entity.TaskRelation;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * TaskRelation与TaskRelationResp 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper
public interface SelectTaskRelationConvert {
    SelectTaskRelationConvert INSTANCE = Mappers.getMapper(SelectTaskRelationConvert.class);

    TaskRelationResp toDTO(TaskRelation entity);

    TaskRelation fromDTO(TaskRelationResp dto);

    List<TaskRelationResp> toDTOs(List<TaskRelation> entities);
    Page<TaskRelationResp> toDTOPage(Page<TaskRelation> entityPage);

}
