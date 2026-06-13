package com.drstrong.health.user.service.eventTrace.factory;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ScaleCenterClickEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.user.dto.request.scale.ScaleCenterClickEventTraceRequest;
import com.drstrong.health.user.enums.ScaleCenterClickSceneEnum;
import com.drstrong.health.user.remote.PatientRemotePlus;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.scale.ScaleCenterVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/23 14:14
 * @ClassName: ScaleCenterClickRecordFactory
 * @Description : 量表测评模块点击埋点（点击到介绍页or详情页）
 */
@Configurable
@Slf4j
public class ScaleCenterClickRecordFactory implements BusinessEventRecordFactory {

    private ScaleCenterClickEventTraceRequest scaleCenterClickEventTraceRequest;

    private IScaleCenterBaseService scaleCenterBaseService;

    private PatientRemotePlus patientRemotePlus;

    public ScaleCenterClickRecordFactory(ScaleCenterClickEventTraceRequest scaleCenterClickEventTraceRequest, IScaleCenterBaseService scaleCenterBaseService, PatientRemotePlus patientRemotePlus) {
        this.scaleCenterClickEventTraceRequest = scaleCenterClickEventTraceRequest;
        this.scaleCenterBaseService = scaleCenterBaseService;
        this.patientRemotePlus = patientRemotePlus;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        log.info("处理量表测评模块点击埋点入参，scaleCenterClickEventTraceRequest:{}", JSONObject.toJSONString(scaleCenterClickEventTraceRequest));
        try {
            if (ObjectUtil.isNull(scaleCenterClickEventTraceRequest) || ObjectUtil.isNull(scaleCenterClickEventTraceRequest.getScaleCenterId())
                    || ObjectUtil.isNull(scaleCenterClickEventTraceRequest.getClickSceneType()) || ObjectUtil.isNull(scaleCenterClickEventTraceRequest.getPatientId())) {
                log.error("量表测评模块点击埋点失败，入参错误，scaleCenterClickEventTraceRequest:{}", JSONObject.toJSONString(scaleCenterClickEventTraceRequest));
                return Lists.newArrayList();
            }
            Long scaleCenterId = scaleCenterClickEventTraceRequest.getScaleCenterId();
            ScaleCenterVO scaleCenterVO = scaleCenterBaseService.queryScaleCenterDetailByScaleCenterId(scaleCenterId);
            if (ObjectUtil.isNull(scaleCenterVO)) {
                log.error("获取量表中心量表详情失败，scaleCenterId:{}", scaleCenterId);
                return Lists.newArrayList();
            }
            Long patientId = scaleCenterClickEventTraceRequest.getPatientId();
            PatientVO patientVO = patientRemotePlus.selectById(patientId);
            if (ObjectUtil.isNull(patientVO)) {
                log.error("获取患者信息详情失败，patientId:{}", patientId);
                return Lists.newArrayList();
            }

            List<BusinessEventRecordAddRequest> records = Lists.newArrayList();

            ScaleCenterClickEventContent eventContent = new ScaleCenterClickEventContent();
            eventContent.setScaleCenterId(scaleCenterId);
            eventContent.setPatientId(patientId);
            eventContent.setDoctorId(scaleCenterClickEventTraceRequest.getDoctorId());

            BusinessEventRecordAddRequest addRequest = new BusinessEventRecordAddRequest();
            addRequest.setEventCategory(EventCategoryEnum.SCALE_CENTER_CLICK.getCategory());
            addRequest.setBusinessId(scaleCenterId.toString());
            addRequest.setCorrelationId(patientVO.getUcUserId().toString());

            // 点击进入来源（主题、模块）
            String clickSceneSource = scaleCenterClickEventTraceRequest.getClickSceneSource();

            addRequest.setBusinessType(clickSceneSource);

            // 点击进入场景（介绍页，详情页）
            Integer clickSceneType = scaleCenterClickEventTraceRequest.getClickSceneType();
            if (ObjectUtil.equals(ScaleCenterClickSceneEnum.INTRODUCTION_PAGE.getValue(), clickSceneType)) {
                // 介绍页
                addRequest.setEventType(EventTraceConstant.SCALE_CENTER_CLICK_SCENE_INTRODUCTION);
                addRequest.setEventReason(EventTraceConstant.SCALE_CENTER_CLICK_SCENE_INTRODUCTION_REASON);
            } else if (ObjectUtil.equals(ScaleCenterClickSceneEnum.DETAIL_PAGE.getValue(), clickSceneType)) {
                // 详情页
                addRequest.setEventType(EventTraceConstant.SCALE_CENTER_CLICK_SCENE_DETAIL);
                addRequest.setEventReason(EventTraceConstant.SCALE_CENTER_CLICK_SCENE_DETAIL_REASON);
            } else {
                log.error("场景解析失败，埋点失败，scaleCenterClickEventTraceRequest:{}", JSONObject.toJSONString(scaleCenterClickEventTraceRequest));
                return Lists.newArrayList();
            }
            addRequest.setEventContent(JSON.toJSONString(eventContent));
            addRequest.setEventUser(patientVO.getUcUserId());
            addRequest.setEventUserType(AccountTypeEnum.PATIENT.getValue());
            addRequest.setEventTime(LocalDateTimeUtil.now());

            records.add(addRequest);

            return records;
        } catch (Exception e) {
            log.error("处理量表测评模块点击埋点失败 error scaleCenterClickEventTraceRequest:{}, e:", JSONObject.toJSONString(scaleCenterClickEventTraceRequest), e);
            throw new BusinessException("处理量表测评模块点击埋点失败");
        }
    }
}
