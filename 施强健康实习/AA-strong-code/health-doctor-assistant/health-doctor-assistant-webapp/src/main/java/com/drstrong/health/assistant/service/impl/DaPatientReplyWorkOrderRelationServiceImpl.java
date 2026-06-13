package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.entity.DaPatientReplyWorkOrderRelationEntity;
import com.drstrong.health.assistant.dao.DaPatientReplyWorkOrderRelationDao;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.service.IDaPatientReplyWorkOrderRelationService;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 患者回复工单关联表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2023-11-30
 */
@Service
@Slf4j
public class DaPatientReplyWorkOrderRelationServiceImpl extends ServiceImpl<DaPatientReplyWorkOrderRelationDao, DaPatientReplyWorkOrderRelationEntity> implements IDaPatientReplyWorkOrderRelationService {

    @Resource
    private DaPatientReplyWorkOrderRelationDao daPatientReplyWorkOrderRelationDao;

    @Override
    public Set<Long> queryNotDelReplySet() {
        LambdaQueryWrapper<DaPatientReplyWorkOrderRelationEntity> queryWrapper = Wrappers.<DaPatientReplyWorkOrderRelationEntity>lambdaQuery()
                .eq(DaPatientReplyWorkOrderRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<DaPatientReplyWorkOrderRelationEntity> entityList = daPatientReplyWorkOrderRelationDao.selectList(queryWrapper);
        if (CollUtil.isEmpty(entityList)) {
            return new HashSet<>();
        }
        return entityList.stream().map(DaPatientReplyWorkOrderRelationEntity::getWorkOrderId).collect(Collectors.toSet());
    }

    @Override
    public List<Long> queryPatientReplyByWorkOrderIdList(List<Long> workOrderIdList) {
        LambdaQueryWrapper<DaPatientReplyWorkOrderRelationEntity> queryWrapper = Wrappers.<DaPatientReplyWorkOrderRelationEntity>lambdaQuery()
                .in(DaPatientReplyWorkOrderRelationEntity::getWorkOrderId, workOrderIdList)
                .eq(DaPatientReplyWorkOrderRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<DaPatientReplyWorkOrderRelationEntity> entityList = daPatientReplyWorkOrderRelationDao.selectList(queryWrapper);
        if (CollUtil.isEmpty(entityList)) {
            return new ArrayList<>();
        }
        return entityList.stream().map(DaPatientReplyWorkOrderRelationEntity::getWorkOrderId).collect(Collectors.toList());
    }

    @Override
    public void checkAndDealPatientReplyRelation(String groupId, Integer groupType, List<Long> workOrderIdList, Date replyTime) {
        LambdaQueryWrapper<DaPatientReplyWorkOrderRelationEntity> queryWrapper = Wrappers.<DaPatientReplyWorkOrderRelationEntity>lambdaQuery()
                .eq(DaPatientReplyWorkOrderRelationEntity::getGroupId, groupId)
                .eq(DaPatientReplyWorkOrderRelationEntity::getGroupType, groupType)
                .eq(DaPatientReplyWorkOrderRelationEntity::getDeleteFlag, YesNoEnum.NO.getValue());
        List<DaPatientReplyWorkOrderRelationEntity> entityList = daPatientReplyWorkOrderRelationDao.selectList(queryWrapper);
        List<Long> existWorkOrderIdList = entityList.stream().map(DaPatientReplyWorkOrderRelationEntity::getWorkOrderId).collect(Collectors.toList());
        workOrderIdList = workOrderIdList.stream().filter(needAddWorkOrderId -> !existWorkOrderIdList.contains(needAddWorkOrderId)).collect(Collectors.toList());
        if (CollUtil.isEmpty(workOrderIdList)) {
            return;
        }
        List<DaPatientReplyWorkOrderRelationEntity> needAddList = new ArrayList<>(workOrderIdList.size());
        for (Long workOrderId : workOrderIdList) {
            DaPatientReplyWorkOrderRelationEntity newEntity = new DaPatientReplyWorkOrderRelationEntity();
            newEntity.setPatientReplyAt(replyTime);
            newEntity.setGroupId(groupId);
            newEntity.setWorkOrderId(workOrderId);
            newEntity.setGroupType(groupType);
            needAddList.add(newEntity);
        }
        this.saveBatch(needAddList);
    }

    @Override
    public void delReplyByWorkOrderIdList(List<Long> workOrderIdList) {
        if (CollUtil.isNotEmpty(workOrderIdList)) {
            daPatientReplyWorkOrderRelationDao.delReplyByWorkOrderIdList(workOrderIdList);
        }
    }

}
