package com.naiterui.ehp.bs.patient.service.impl;

import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;
import com.naiterui.ehp.bs.patient.config.TemplateConfig;
import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import com.naiterui.ehp.bs.patient.config.TemplateTongluConfig;
import com.naiterui.ehp.bs.patient.service.ITemplateNoticeService;
import com.naiterui.ehp.bs.wechat.service.ITemplateMsgApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zhoupeipei
 * @date 2019-06-19 15:07
 * @since 1.0.0
 */
@Service
public class TemplateNoticeServiceImpl implements ITemplateNoticeService {
    private static final Logger LOGGER = LoggerFactory.getLogger(TemplateNoticeServiceImpl.class);
    @Autowired
    ITemplateMsgApiService templateMsgApiService;
    @Autowired
    TemplateConfig templateConfig;
    @Autowired
    TemplateTongluConfig templateTongluConfig;

    @Override
    public void notice(Integer agencyId, BaseNotice param) {
        if (null == param || !param.validate()) {
            LOGGER.error("模板消息发送失败，参数错误，模板信息{}", param);
            return;
        }
        TemplateProperties templateProperties;
        //通过label查询模板配置，来获取微信的templateId以及基础文案
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            templateProperties = Optional.ofNullable(param.getTemplateLabel())
                    .map(label -> templateTongluConfig.templateMap().get(label)).get();
        } else {
            templateProperties = Optional.ofNullable(param.getTemplateLabel())
                    .map(label -> templateConfig.templateMap().get(label)).get();
        }
        if (null == templateProperties) {
            LOGGER.info("模板配置信息不全，请添加配置到template.yml，配置{}", templateProperties);
            return;
        }

        //处理模板内容
        List<TemplateProperties.Content> contentList = templateProperties.cloneContent();

        //文本色号
        Map<String, String> colorMap = contentList.stream().collect(Collectors.toMap(TemplateProperties.Content::getKey,
                TemplateProperties.Content::getColor));
        // 格式化处理文本内容
        param.handleContent(contentList);
        Map<String, Object> dataMap = contentList.stream()
                                                 .collect(Collectors.toMap(TemplateProperties.Content::getKey, TemplateProperties.Content::getValue));


        templateMsgApiService.sendTemplateToUrl(agencyId, param.getOpenId(), templateProperties.getTemplateId(), param.getTargetPage(), dataMap, colorMap, param.getTemplateLabel());
    }


    @Override
    public void miniTemplate(Integer agencyId, BaseNotice param, String appId, String page) {
        if (null == param || !param.validate()) {
            LOGGER.error("模板消息发送失败，参数错误，模板信息{}", param);
            return;
        }
        TemplateProperties templateProperties;
        //通过label查询模板配置，来获取微信的templateId以及基础文案
        if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            templateProperties = Optional.ofNullable(param.getTemplateLabel())
                    .map(label -> templateTongluConfig.templateMap().get(label)).orElse(null);
        } else {
            templateProperties = Optional.ofNullable(param.getTemplateLabel())
                    .map(label -> templateConfig.templateMap().get(label)).orElse(null);
        }
        if (null == templateProperties) {
            LOGGER.info("模板配置信息不全，请添加配置到template.yml，配置{}", templateProperties);
            return;
        }

        //处理模板内容
        List<TemplateProperties.Content> contentList = templateProperties.cloneContent();

        //文本色号
        Map<String, String> colorMap = contentList.stream().collect(Collectors.toMap(TemplateProperties.Content::getKey,
                TemplateProperties.Content::getColor));
        // 格式化处理文本内容
        param.handleContent(contentList);
        Map<String, Object> dataMap = contentList.stream()
                .collect(Collectors.toMap(TemplateProperties.Content::getKey, TemplateProperties.Content::getValue));

        templateMsgApiService.sendTemplateToMiniProgram(agencyId, param.getOpenId(), templateProperties.getTemplateId(), param.getTargetPage(), dataMap, colorMap, appId, page, param.getTemplateLabel());
    }
}
