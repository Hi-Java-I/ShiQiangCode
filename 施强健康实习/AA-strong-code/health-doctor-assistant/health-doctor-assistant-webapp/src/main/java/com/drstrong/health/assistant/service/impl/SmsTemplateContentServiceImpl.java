package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.SmsTemplateContentMapper;
import com.drstrong.health.assistant.entity.SmsTemplateContentEntity;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.model.request.SmsTemplateContentRequest;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientTwoTemplateReq;
import com.drstrong.health.assistant.model.response.SmsTemplateContentVo;
import com.drstrong.health.assistant.service.SmsTemplateContentService;
import com.drstrong.health.assistant.strategy.smsTemplate.SmsTemplateContext;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2024/10/9 11:03
 */
@Service
@Slf4j
public class SmsTemplateContentServiceImpl extends ServiceImpl<SmsTemplateContentMapper, SmsTemplateContentEntity> implements SmsTemplateContentService {

    @Resource
    private SmsTemplateContext smsTemplateContext;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public List<SmsTemplateContentVo> list(SmsTemplateContentRequest request) {
        List<SmsTemplateContentEntity> smsTemplateContentEntities = baseMapper.selectList(Wrappers.lambdaQuery(SmsTemplateContentEntity.class)
                .eq(Objects.nonNull(request.getParentId()), SmsTemplateContentEntity::getParentId, request.getParentId())
                .eq(Objects.nonNull(request.getType()), SmsTemplateContentEntity::getType, request.getType())
                .eq(Objects.nonNull(request.getLevel()), SmsTemplateContentEntity::getLevel, request.getLevel())
                .eq(StrUtil.isNotEmpty(request.getTemplateId()), SmsTemplateContentEntity::getTemplateId, request.getTemplateId())
                .eq(SmsTemplateContentEntity::getDelFlag, YesNoEnum.NO.getValue()));

        return smsTemplateContentEntities.stream().map(i -> {
            SmsTemplateContentVo vo = new SmsTemplateContentVo();
            BeanUtils.copyProperties(i, vo);
            List<Long> longs = JSONArray.parseArray(i.getValue(), Long.class);
            if (CollectionUtils.isNotEmpty(longs)){
                vo.setValue(entityListToJsonArray(this.listByIds(longs)));
            }
            Optional.ofNullable(i.getTemplateId())
                    .map(SmsTemplateEnum::getSmsTemplateByTemplateId)
                    .map(smsTemplateEnum -> smsTemplateContext.getStrategy(smsTemplateEnum.getEventId()))
                    .map(strategy -> strategy.getTemplateContent(request.getTemplateParas()))
                    .ifPresent(vo::setName);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public String getSmsTemplateByReserveId(Long reserveId) {
        CureReserveInfoResponse response = cureFeignPlus.baseDetail(reserveId);
        PatientTwoTemplateReq templateReq = new PatientTwoTemplateReq();
        templateReq.setHospitalId(response.getHospitalId());
        templateReq.setDoctorUcId(response.getUcDoctorId());
        JSONObject jsonObject = (JSONObject) JSON.toJSON(templateReq);
        return smsTemplateContext.getStrategy(SmsTemplateEnum.PATIENT_THREE.getEventId()).getTemplateContent(jsonObject);
    }

    private List<JSONObject> entityListToJsonArray(List<SmsTemplateContentEntity> entityList) {
        List<JSONObject> jsonObjects = new ArrayList<>();
        for (SmsTemplateContentEntity entity : entityList) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("label", entity.getName());
            jsonObject.put("value", entity.getId());
            jsonObjects.add(jsonObject);
        }
        return jsonObjects;
    }
}
