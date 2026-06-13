package com.drstrong.health.im.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.im.domain.entity.ImMsgTemplate;
import com.drstrong.health.im.domain.vo.MsgTemplateVO;
import com.drstrong.health.im.mapper.ImMsgTemplateMapper;
import com.drstrong.health.im.service.ImMsgTemplateService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 快速回复设置 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2021-08-30
 */
@Service
@PropertySource(value = "classpath:config/${spring.profiles.active}/config.properties", encoding = "UTF-8")
public class ImMsgTemplateServiceImpl extends ServiceImpl<ImMsgTemplateMapper, ImMsgTemplate> implements ImMsgTemplateService {

    /**
     * 每个用户自定义模板数量限制
     */
    @Value("${im.msg.template.limit}")
    private String templateLimit;

    @Override
    public CommonResponse<List<MsgTemplateVO>> getMsgTemplateList(Long userId, Integer userType) {
        // 获取自定义模板列表
        List<ImMsgTemplate> list = this.list(Wrappers.<ImMsgTemplate>lambdaQuery()
                .eq(ImMsgTemplate::getUserId, userId).eq(ImMsgTemplate::getDeleteFlag, false)
                // 同时查询系统内置模板
                .or().eq(ImMsgTemplate::getTemplateType, userType)
                .select(ImMsgTemplate::getContent, ImMsgTemplate::getId).orderByAsc(ImMsgTemplate::getId));
        if (CollectionUtils.isEmpty(list)) {
            return CommonResponse.success(new ArrayList<>());
        }
        List<MsgTemplateVO> vos = BeanMapper.mapList(list, ImMsgTemplate.class, MsgTemplateVO.class);
        return CommonResponse.success(vos);
    }

    @Override
    public CommonResponse<MsgTemplateVO> addMsgTemplate(Long userId, String content) {
        // 添加自定义模板  模板数量限制
        int count = this.count(Wrappers.<ImMsgTemplate>lambdaQuery().eq(ImMsgTemplate::getUserId, userId)
                        .eq(ImMsgTemplate::getDeleteFlag, false));

        if (count >= Integer.parseInt(templateLimit)) {
            return CommonResponse.fail("最多添加" + templateLimit + "条自定义模板");
        }
        // 添加一条记录
        ImMsgTemplate reply = new ImMsgTemplate().setUserId(userId).setTemplateType(2).setContent(content);
        this.save(reply);
        return CommonResponse.success(new MsgTemplateVO(reply.getId(), reply.getContent()));
    }

    @Override
    public CommonResponse<Void> removeMsgTemplate(Long userId, List<Long> templateId) {
        boolean result = this.update(Wrappers.<ImMsgTemplate>lambdaUpdate().eq(ImMsgTemplate::getUserId, userId)
                .in(ImMsgTemplate::getId, templateId).set(ImMsgTemplate::getDeleteFlag, true));
        return result ? CommonResponse.success(): CommonResponse.fail();
    }

    @Override
    public CommonResponse<MsgTemplateVO> updateMsgTemplate(Long userId, Long templateId, String content) {
        boolean result = this.update(Wrappers.<ImMsgTemplate>lambdaUpdate().eq(ImMsgTemplate::getUserId, userId)
                .eq(ImMsgTemplate::getId, templateId).set(ImMsgTemplate::getContent, content));
        return result ? CommonResponse.success(new MsgTemplateVO(templateId, content)) : CommonResponse.fail();
    }
}
