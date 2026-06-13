package cn.strong.letao.work.order.convert;

import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/8/23 9:57
 */
@Mapper
public interface BusinessEventRecordConvert {

    BusinessEventRecordConvert INSTANCE = Mappers.getMapper(BusinessEventRecordConvert.class);

    BusinessEventRecordAddRequest toHealthRequest(BusinessEventRecordReq req);

    List<BusinessEventRecordAddRequest> toHealthRequest(List<BusinessEventRecordReq> reqs);

}
