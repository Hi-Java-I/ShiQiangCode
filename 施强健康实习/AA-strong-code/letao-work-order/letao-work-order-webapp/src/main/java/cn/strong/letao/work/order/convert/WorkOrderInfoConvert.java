package cn.strong.letao.work.order.convert;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * WorkorderInfo与WorkOrderInfoResp 转换类
 * 
 * @author Mars
 * @date 2023/4/23 12:05
 */
@Mapper
public interface WorkOrderInfoConvert {
    WorkOrderInfoConvert INSTANCE = Mappers.getMapper(WorkOrderInfoConvert.class);

    WorkOrderInfoResp toDTO(WorkorderInfo entity);

    WorkOrderInfoRespDto toRespDto(WorkorderInfo entity);

    WorkorderInfo fromDTO(WorkOrderInfoResp dto);

    List<WorkOrderInfoResp> toDTOs(List<WorkorderInfo> entities);
    Page<WorkOrderInfoResp> toDTOPage(Page<WorkorderInfo> entityPage);

    Page<WorkOrderInfoRespDto> toRespDtoPage(Page<WorkorderInfo> entityPage);

}
