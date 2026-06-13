package com.drstrong.health.message.tccc.service;

import com.drstrong.health.message.tccc.entity.CallDetailRecord;

/**
 * @author zws
 * 日志
 */
public interface ILogService {

    /**
     * 上传通讯日志
     * 操作日志
     *
     * @param callDetailRecord
     */
    void pushCallRecordLog(CallDetailRecord callDetailRecord);
}
