package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.entity.ImMsgTemplate;
import com.drstrong.health.im.domain.vo.MsgTemplateVO;

import java.util.List;

/**
 * <p>
 * 快速回复设置 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2021-08-30
 */
public interface ImMsgTemplateService extends IService<ImMsgTemplate> {

    /**
     * 获取消息模板
     * @return
     * @param userId
     * @param userType
     */
    CommonResponse<List<MsgTemplateVO>> getMsgTemplateList(Long userId, Integer userType);

    /**
     * 添加自定义模板
     *
     * @param userId
     * @param content
     * @return
     */
    CommonResponse<MsgTemplateVO> addMsgTemplate(Long userId, String content);

    /**
     * 删除自定义模板
     *
     * @param userId
     * @param templateId
     * @return
     */
    CommonResponse<Void> removeMsgTemplate(Long userId, List<Long> templateId);

    /**
     * 修改自定义快速回复模板
     *
     * @param userId
     * @param templateId
     * @param content
     * @return
     */
    CommonResponse<MsgTemplateVO> updateMsgTemplate(Long userId, Long templateId, String content);
}
