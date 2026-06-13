package cn.strong.letao.work.order.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderInfoPostGre与WorkOrderInfoResp 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper()
public interface WorkOrderInfoRespPgConvert {
    WorkOrderInfoRespPgConvert INSTANCE = Mappers.getMapper(WorkOrderInfoRespPgConvert.class);

    WorkOrderInfoResp toDTO(WorkorderInfoPostGre entity);

    WorkorderInfoPostGre fromDTO(WorkOrderInfoResp dto);

    List<WorkOrderInfoResp> toDTOs(List<WorkorderInfoPostGre> entities);
    Page<WorkOrderInfoResp> toDTOPage(Page<WorkorderInfoPostGre> entityPage);

}
