package com.drstrong.health.cure.service.eventTrace.factory;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ConsultEventContent;
import com.drstrong.health.eventtrace.model.event.content.CureReserveEventContent;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AbstractConsultEventRecordFactory {

    protected ConsultEventContent buildConsultContent(CureConsult cureConsult,String eventDetail,Integer coreUserType) {
        ConsultEventContent consultEventContent = new ConsultEventContent();
        ConsultEventContent.CureConsult cureConsultNow = BeanMapper.map(cureConsult, ConsultEventContent.CureConsult.class); //进行类型转换
        consultEventContent.setCureConsult(cureConsultNow);
        consultEventContent.setEventDetail(eventDetail);
        consultEventContent.setCoreUserType(coreUserType);
        return consultEventContent;

    }

    protected BusinessEventRecordAddRequest buildBaseEventRequest(ConsultEventContent eventContent) {
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.CONSULT.getCategory()) // 事件分类
                .setBusinessType(EventTraceConstant.BUSINESS_TYPE_CONSULT) //业务类型
                .setBusinessId(eventContent.getCureConsult().getId().toString())  //业务ID
                .setEventContent(JSON.toJSONString(eventContent))  //事件内容
                .setEventTime(LocalDateTimeUtil.now()); //事件发生时间
        return request;
    }


}
