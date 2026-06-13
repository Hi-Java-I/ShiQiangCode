package com.drstrong.health.message.service.weChat.Impl;

import com.drstrong.health.message.config.TemplateConfig;
import com.drstrong.health.message.model.response.notice.TemplateProperties;
import com.drstrong.health.message.model.response.notice.BaseNotice;
import com.drstrong.health.message.service.weChat.ISubscribeNoticeService;
import com.drstrong.health.message.service.weChat.IWeChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Slf4j
@Service
public class SubscribeNoticeServiceImpl implements ISubscribeNoticeService {

    @Autowired
    TemplateConfig templateConfig;

    @Autowired
    IWeChatService weChatService;

    @Override
    public void subscribeNotice(BaseNotice param) {
        if (null == param || !param.validate()) {
            log.error("模板消息发送失败，参数错误，模板信息{}", param);
            return;
        }
        TemplateProperties templateProperties;
        templateProperties = Optional.ofNullable(param.getTemplateLabel())
                .map(label -> templateConfig.templateMap().get(label)).orElse(null);

        if (null == templateProperties) {
            log.info("模板配置信息不全，请添加配置到template.yml，配置{}", param.getTemplateLabel());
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

        weChatService.sendSubscribeMessage(param.getOpenId(), templateProperties.getTemplateId(), param.getTargetPage(), dataMap, colorMap);
    }
}
