package com.drstrong.health.message.tccc.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.message.tccc.entity.CallDetailRecordAudio;
import com.drstrong.health.message.tccc.mapper.CallDetailRecordAudioMapper;
import com.drstrong.health.message.tccc.service.ICallDetailRecordAudioService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 通话记录录音 服务实现类
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
@Service
public class CallDetailRecordAudioServiceImpl extends ServiceImpl<CallDetailRecordAudioMapper, CallDetailRecordAudio> implements ICallDetailRecordAudioService {

    @Override
    public CallDetailRecordAudio getBySessionIdAndRecordId(String tcccSessionId, String tcccRecordId) {
        return this.baseMapper.selectOne(Wrappers.lambdaQuery(CallDetailRecordAudio.class)
                .eq(StrUtil.isNotEmpty(tcccSessionId), CallDetailRecordAudio::getTcccSessionId, tcccSessionId)
                .eq(StrUtil.isNotEmpty(tcccRecordId), CallDetailRecordAudio::getTcccRecordId, tcccRecordId)
                .last(" limit 1"));
    }
}
