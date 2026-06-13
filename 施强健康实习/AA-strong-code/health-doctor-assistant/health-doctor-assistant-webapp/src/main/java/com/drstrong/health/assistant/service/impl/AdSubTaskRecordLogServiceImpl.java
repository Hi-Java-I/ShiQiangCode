package com.drstrong.health.assistant.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.AdSubTaskRecordLogDao;
import com.drstrong.health.assistant.entity.AdSubTaskRecordLog;
import com.drstrong.health.assistant.service.IAdSubTaskRecordLogService;
import com.drstrong.health.common.utils.UserUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 日程信息表 服务实现类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
@Service
@Slf4j
public class AdSubTaskRecordLogServiceImpl extends ServiceImpl<AdSubTaskRecordLogDao, AdSubTaskRecordLog> implements IAdSubTaskRecordLogService {

    @Override
    public AdSubTaskRecordLog insertOperateLog(Long taskId, String beforeConditionStatus, String afterConditionStatus, String operatorContent, Long ucUserId, Integer role) {
        AdSubTaskRecordLog adSubTaskRecordLog = new AdSubTaskRecordLog();
        adSubTaskRecordLog.setTaskRecordId(taskId);
        adSubTaskRecordLog.setBeforeConditionStatus(beforeConditionStatus);
        adSubTaskRecordLog.setAfterConditionStatus(afterConditionStatus);
        adSubTaskRecordLog.setOperatorContent(operatorContent);
        adSubTaskRecordLog.setOperatorId(ucUserId);
        adSubTaskRecordLog.setOperatorRole(role);
        adSubTaskRecordLog.setCreatedBy(ucUserId);
        baseMapper.insert(adSubTaskRecordLog);
        // 会自动填充ID（由于自增ID）
        return adSubTaskRecordLog;
    }
}
