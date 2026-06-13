package com.drstrong.health.message.tccc.service;

import com.drstrong.health.message.tccc.entity.CallDetailRecordAudio;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 通话记录录音 服务类
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
public interface ICallDetailRecordAudioService extends IService<CallDetailRecordAudio> {

    CallDetailRecordAudio getBySessionIdAndRecordId(String tcccSessionId, String recordId);
}
