package com.drstrong.health.cure.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.cure.entity.DrMessageConsultOrder;
import com.drstrong.health.cure.entity.DrRecordRelation;
import com.drstrong.health.cure.mapper.DrMessageConsultOrderMapper;
import com.drstrong.health.cure.mapper.DrRecordRelationMapper;
import com.drstrong.health.cure.service.IDrRecordRelationService;
import org.springframework.stereotype.Service;

@Service
public class IDrRecordRelationServiceImpl extends ServiceImpl<DrRecordRelationMapper, DrRecordRelation> implements IDrRecordRelationService {
}
