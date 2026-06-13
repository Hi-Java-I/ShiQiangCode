package com.naiterui.ehp.bs.patient.service.message.wechat.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.wechat.CustomMessageDTO;
import com.drstrong.health.common.mq.wechat.MiniProgramCustomMessageDTO;
import com.drstrong.health.common.mq.wechat.TextDetailMessageDTO;
import com.drstrong.health.common.mq.wechat.TextMessageDTO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.patient.bo.notice.BaseNotice;
import com.naiterui.ehp.bs.patient.config.TemplateConfig;
import com.naiterui.ehp.bs.patient.config.TemplateProperties;
import com.naiterui.ehp.bs.patient.config.TemplateTongluConfig;
import com.naiterui.ehp.bs.patient.service.message.wechat.IWeChatSendMessageService;
import com.naiterui.ehp.bs.patient.service.message.wechat.properties.WeChatMessageProperties;
import com.naiterui.ehp.bs.wechat.service.IAccessTokenService;
import com.naiterui.ehp.bs.wechat.service.ITemplateMsgApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/21 17:20
 */
@Service
@Slf4j
public class WeChatSendMessageServiceImpl implements IWeChatSendMessageService {
    @Autowired
    IAccessTokenService accessTokenService;

    @Resource
    private WeChatMessageProperties weChatMessageProperties;

    @Autowired
    ITemplateMsgApiService templateMsgApiService;
    @Autowired
    TemplateConfig templateConfig;
    @Autowired
    TemplateTongluConfig templateTongluConfig;

    @Override
    public String sendMiniPageCustomMessage(CustomMessageDTO customMessageDTO, Integer agencyId) {
        if (null == customMessageDTO || null == agencyId || null == customMessageDTO.getMiniprogrampage()) {
            log.error("发送小程序卡片客服消息参数错误，customMessageDTO：{}， agencyId：{}", customMessageDTO, agencyId);
            return null;
        }
        customMessageDTO.setMsgtype("miniprogrampage");

        MiniProgramCustomMessageDTO miniprogrampage = customMessageDTO.getMiniprogrampage();
        miniprogrampage.setAppid(weChatMessageProperties.getMiniProgramAppId());
//        miniprogrampage.setThumb_media_id(weChatMessageProperties.getThumbMediaId());

        HttpRequest post = HttpUtil.createPost(weChatMessageProperties.getCustomMessageUrl() + accessTokenService.accessTokenSaaS(agencyId));
        post.contentType(ContentType.JSON.getValue());
        post.body(JSON.toJSONString(customMessageDTO));
        log.info("发起微信小程序客服消息，请求参数：{}", post);
        HttpResponse execute = post.execute();
        log.info("发起微信小程序客服消息，返回结果：{}", execute.body());
        return execute.body();
    }

    @Override
    public String sendTextCustomMessage(TextMessageDTO textMessageDTO, Integer agencyId) {
        if (null == textMessageDTO || null == agencyId || null == textMessageDTO.getText()) {
            log.error("发送文本客服消息参数错误，customMessageDTO：{}， agencyId：{}", textMessageDTO, agencyId);
            return null;
        }

        textMessageDTO.setMsgtype("text");
        TextDetailMessageDTO text = textMessageDTO.getText();
        if (CharSequenceUtil.isNotEmpty(textMessageDTO.getLinkMsg())) {
            String linkMsg = textMessageDTO.getLinkMsg();
            text.setContent(text.getContent() + String.format(weChatMessageProperties.getLinkMsg(), weChatMessageProperties.getMiniProgramAppId(), textMessageDTO.getPagePath(),linkMsg));
        }

        HttpRequest post = HttpUtil.createPost(weChatMessageProperties.getCustomMessageUrl() + accessTokenService.accessTokenSaaS(agencyId));
        post.contentType(ContentType.JSON.getValue());
        textMessageDTO.setPagePath(null);
        textMessageDTO.setLinkMsg(null);
        post.body(JSON.toJSONString(textMessageDTO));
        log.info("发起微信文本客服消息，请求参数：{}", post);
        HttpResponse execute = post.execute();
        log.info("发起微信文本客服消息，返回结果：{}", execute.body());
        return execute.body();
    }

    @Override
    public void miniTemplate(BaseNotice param, Integer agencyId) {
        if (null == param || !param.validate()) {
            log.error("模板消息发送失败，参数错误，模板信息{}", param);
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
            log.info("模板配置信息不全，请添加配置到template.yml，配置{}", templateProperties);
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

        templateMsgApiService.sendTemplateToMiniProgram(agencyId, param.getOpenId(), templateProperties.getTemplateId(), param.getTargetPage(), dataMap, colorMap, weChatMessageProperties.getMiniProgramAppId(), param.getTargetPage(), param.getTemplateLabel());
    }
}
