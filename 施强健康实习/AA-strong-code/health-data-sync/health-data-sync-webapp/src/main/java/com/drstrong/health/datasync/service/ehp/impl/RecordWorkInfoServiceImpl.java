package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.RecordWorkInfoMapper;
import com.drstrong.health.datasync.model.ehp.entity.RecordWorkInfo;
import com.drstrong.health.datasync.service.ehp.RecordWorkInfoService;
import org.springframework.stereotype.Service;

@Service
public class RecordWorkInfoServiceImpl extends ServiceImpl<RecordWorkInfoMapper, RecordWorkInfo> implements RecordWorkInfoService {

}
