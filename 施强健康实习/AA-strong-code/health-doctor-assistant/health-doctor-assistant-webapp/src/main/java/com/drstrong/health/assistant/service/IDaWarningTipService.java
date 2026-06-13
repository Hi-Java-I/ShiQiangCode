package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.entity.DaWarningTipEntity;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.model.request.warningTip.WarningTipQueryPageRequest;
import com.drstrong.health.assistant.model.response.warningTip.WarningTipVO;
import com.drstrong.health.common.model.PageResult;

import java.util.List;

/**
 * <p>
 * 预警提醒信息表 服务类
 * </p>
 *
 * @author liping
 * @since 2023-11-23
 */
public interface IDaWarningTipService extends IService<DaWarningTipEntity> {

    PageResult<WarningTipVO> queryPage(WarningTipQueryPageRequest request);

    Integer getReadFlag();

    void sendWarningTipByTask();

    void sendWarningTipByPulling();

    void readWarningTipPop(String noonFlag);

    void sendWarningTipImMessageByUcUserId(Long ucUserId);

    void insertWarningTipRecord(String warningHeader, Long warningBusinessId, Integer warningType);

    List<DaWarningTipEntity> queryListByType(int warningTypeNotAllocate);
}
