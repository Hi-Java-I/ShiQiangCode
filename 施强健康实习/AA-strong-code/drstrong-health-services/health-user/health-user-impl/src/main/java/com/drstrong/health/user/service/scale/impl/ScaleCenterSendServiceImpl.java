package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterSendMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterSendEntity;
import com.drstrong.health.user.service.scale.IScaleCenterSendService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/30 9:39
 * @ClassName: ScaleCenterSendServiceImpl
 * @Description : 量表中心发送记录ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterSendServiceImpl extends ServiceImpl<ScaleCenterSendMapper, ScaleCenterSendEntity> implements IScaleCenterSendService {

    @Override
    public List<ScaleCenterSendEntity> queryScaleCenterBySendUserTypeAndSendUserId(Integer sendUserType, Long sendUserId) {
        if (ObjectUtil.isNull(sendUserType) || ObjectUtil.isNull(sendUserId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterSendEntity> wrapper = Wrappers.<ScaleCenterSendEntity>lambdaQuery()
                .eq(ScaleCenterSendEntity::getSendUserType, sendUserType)
                .eq(ScaleCenterSendEntity::getSendUserId, sendUserId)
                .eq(ScaleCenterSendEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterSendEntity> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(List<Long> scaleCenterIdList, Integer sendUserType, Long sendUserId, Integer receiveUserType, Long receiveUserId) {
        if (CollectionUtil.isEmpty(scaleCenterIdList) || ObjectUtil.isNull(sendUserType) || ObjectUtil.isNull(sendUserId) || ObjectUtil.isNull(receiveUserType) || ObjectUtil.isNull(receiveUserId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterSendEntity> wrapper = Wrappers.<ScaleCenterSendEntity>lambdaQuery()
                .in(ScaleCenterSendEntity::getScaleCenterId, scaleCenterIdList)
                .eq(ScaleCenterSendEntity::getSendUserType, sendUserType)
                .eq(ScaleCenterSendEntity::getSendUserId, sendUserId)
                .eq(ScaleCenterSendEntity::getReceiveUserType, receiveUserType)
                .eq(ScaleCenterSendEntity::getReceiveUserId, receiveUserId)
                .eq(ScaleCenterSendEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public ScaleCenterSendEntity queryScaleCenterSendByScaleResultId(Long scaleResultId) {
        if (ObjectUtil.isNull(scaleResultId)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterSendEntity> wrapper = Wrappers.<ScaleCenterSendEntity>lambdaQuery()
                .eq(ScaleCenterSendEntity::getScaleResultId, scaleResultId)
                .eq(ScaleCenterSendEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    @Override
    public List<ScaleCenterSendEntity> queryScaleCenterSendListByScaleResultIds(List<Long> scaleResultIdList) {
        if (CollectionUtil.isEmpty(scaleResultIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterSendEntity> wrapper = Wrappers.<ScaleCenterSendEntity>lambdaQuery()
                .in(ScaleCenterSendEntity::getScaleResultId, scaleResultIdList)
                .eq(ScaleCenterSendEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
