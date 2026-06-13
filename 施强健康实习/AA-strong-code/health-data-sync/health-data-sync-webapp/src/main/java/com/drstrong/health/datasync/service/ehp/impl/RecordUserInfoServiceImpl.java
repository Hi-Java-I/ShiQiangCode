package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.RecordUserInfoMapper;
import com.drstrong.health.datasync.model.ehp.entity.RecordUserInfo;
import com.drstrong.health.datasync.service.ehp.RecordUserInfoService;
import org.springframework.stereotype.Service;

@Service
public class RecordUserInfoServiceImpl extends ServiceImpl<RecordUserInfoMapper, RecordUserInfo> implements RecordUserInfoService {

}
