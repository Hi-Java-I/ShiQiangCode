package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.SmsTemplateContentEntity;
import com.drstrong.health.assistant.model.request.SmsTemplateContentRequest;
import com.drstrong.health.assistant.model.response.SmsTemplateContentVo;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/10/9 11:02
 */
public interface SmsTemplateContentService extends IService<SmsTemplateContentEntity> {

    List<SmsTemplateContentVo> list(SmsTemplateContentRequest request);

    String getSmsTemplateByReserveId(Long reserveId);
}
