package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.AdSubTaskRecordLog;

/**
 * <p>
 * 日程信息表 服务类
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2022-11-22
 */
public interface IAdSubTaskRecordLogService extends IService<AdSubTaskRecordLog> {

    AdSubTaskRecordLog insertOperateLog(Long taskId, String beforeConditionStatus, String afterConditionStatus, String operatorContent, Long ucUserId, Integer role);

}
