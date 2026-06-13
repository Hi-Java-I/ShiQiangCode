package com.drstrong.health.cure.service.eventTrace.factory;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ClimactericEventTypeEnum;
import com.drstrong.health.common.enums.MindBodyEventTypeEnum;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.plus.DoctorAssistantFeignPlus;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.content.ConsultEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Configurable
public class AcceptConsultEventRecordFactory extends AbstractConsultEventRecordFactory implements BusinessEventRecordFactory {
    private CureConsult cureConsult ;  //一整个问诊表
    private String eventDetail;        //事件详细描述
    private Integer coreUserType;      //核心用户类型
    private DoctorFeignPlus doctorFeignPlus;
    private PatientFeignPlus patientFeignPlus;

    public AcceptConsultEventRecordFactory(CureConsult cureConsult,String eventDetail ,Integer coreUserType,DoctorFeignPlus doctorFeignPlus ,PatientFeignPlus patientFeignPlus) {
        this.cureConsult=cureConsult;
        this.eventDetail=eventDetail;
        this.coreUserType=coreUserType;
        this.doctorFeignPlus = doctorFeignPlus;
        this.patientFeignPlus = patientFeignPlus;
    }

    /**
     * 根据事件类型生成问诊相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            log.info("开始处理接受问诊埋点, cureConsult={}", cureConsult);
            ConsultEventContent acceptConsultContent = super.buildConsultContent(cureConsult,eventDetail,coreUserType);
            Long eventUser = acceptConsultContent.getCureConsult().getCreatorType().equals(BusinessConstant.CreatorType.DOCTOR)?
                    acceptConsultContent.getCureConsult().getPatientId():acceptConsultContent.getCureConsult().getDoctorId();
            Integer eventUserType = acceptConsultContent.getCureConsult().getCreatorType().equals(BusinessConstant.CreatorType.DOCTOR)?
                    BusinessConstant.CreatorType.PATIENT:BusinessConstant.CreatorType.DOCTOR;
            BusinessEventRecordAddRequest recordAddRequest = super.buildBaseEventRequest(acceptConsultContent);
            recordAddRequest.setEventType(EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT) //事件类型
                    .setEventReason(EventTraceConstant.CONSULT_TRACE_REASON_ACCEPT) //业务描述
                    .setEventUser(eventUser)   //事件用户
                    .setEventUserType(eventUserType);//事件用户类型


            //接受问诊，加入更年期项目埋点
            BusinessEventRecordAddRequest businessEventRecordAddRequest = buildClimactericObservationRecord(acceptConsultContent, eventUser, eventUserType);
            if (Objects.nonNull(businessEventRecordAddRequest)){
                businessEventRecordAddRequests.add(businessEventRecordAddRequest);
            }
            businessEventRecordAddRequests.add(recordAddRequest);

        } catch (Exception e) {
            log.error("处理接受问诊异常，cureConsult={}", cureConsult.getId(), e);
        }
        return businessEventRecordAddRequests;
    }


    private BusinessEventRecordAddRequest buildClimactericObservationRecord(ConsultEventContent acceptConsultContent, Long eventUser, Integer eventUserType) {
        if (Objects.isNull(acceptConsultContent) || Objects.isNull(eventUser) || Objects.isNull(eventUserType)) {
            log.info("接诊埋点数据缺失，更年期项目未埋入acceptConsultContent:{} eventUser:{} eventUserType:{}",acceptConsultContent,eventUser,eventUserType);
            return null;
        }
        ConsultEventContent.CureConsult cureConsult = acceptConsultContent.getCureConsult();
        if (Objects.isNull(cureConsult)){
            return null;
        }
        DoctorVO doctorVO = doctorFeignPlus.getDoctorInfoByUcDoctorId(cureConsult.getDoctorId());
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(cureConsult.getPatientId());
        if (Objects.isNull(doctorVO) || Objects.isNull(patientVO)) {
            log.info("接诊埋点医患数据缺失，更年期项目未埋入doctorId:{} patientId:{}",cureConsult.getDoctorId(),cureConsult.getPatientId());
            return null;
        }

        ActionProcessEventContent eventContent = new ActionProcessEventContent();
        eventContent.setBusinessId(cureConsult.getId().toString());
        eventContent.setBusinessType(ActivityUserBindSourceEnum.ACCEPT_CONSULT_TYPE.getCode().toString());
        eventContent.setDoctorId(doctorVO.getId());
        eventContent.setUcDoctorId(doctorVO.getUcUserId());
        eventContent.setPatientId(patientVO.getId());
        eventContent.setUcPatientId(patientVO.getUcUserId());
        eventContent.setBusinessDetail(JSON.toJSONString(acceptConsultContent));

        BusinessEventRecordAddRequest recordAddRequest = new BusinessEventRecordAddRequest();
        recordAddRequest.setEventCategory(EventCategoryEnum.MIND_BODY_OBSERVATION.getCategory())
                .setBusinessType(EventTraceConstant.CLIMACTERIC_ACCEPT_CONSULT)
                .setBusinessId(cureConsult.getId().toString())
                .setEventContent(JSON.toJSONString(eventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUserType(eventUserType)
                .setEventUser(eventUser)
                .setEventType(ClimactericEventTypeEnum.CLIMACTERIC_ACCEPT_CONSULT_START.getEventType())
                .setEventReason(ClimactericEventTypeEnum.CLIMACTERIC_ACCEPT_CONSULT_START.getEventDesc());

        return recordAddRequest;
    }
}
