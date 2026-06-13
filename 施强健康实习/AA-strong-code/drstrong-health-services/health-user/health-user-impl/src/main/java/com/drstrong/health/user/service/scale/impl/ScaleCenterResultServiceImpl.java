package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterResultMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterResultEntity;
import com.drstrong.health.user.enums.ScaleStatusEnum;
import com.drstrong.health.user.service.scale.IScaleCenterResultService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:34
 * @ClassName: ScaleCenterResultServiceImpl
 * @Description : 量表中心结果记录ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterResultServiceImpl extends ServiceImpl<ScaleCenterResultMapper, ScaleCenterResultEntity> implements IScaleCenterResultService {

    @Override
    public List<ScaleCenterResultEntity> queryScaleResultByScaleCenterIdAndWritingUserTypeAndUserId(Long scaleCenterId, Integer writingUserType, Long writingUserId) {
        if (ObjectUtil.isNull(scaleCenterId) || ObjectUtil.isNull(writingUserType) || ObjectUtil.isNull(writingUserId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> wrapper = Wrappers.<ScaleCenterResultEntity>lambdaQuery()
                .eq(ScaleCenterResultEntity::getScaleCenterId, scaleCenterId)
                .eq(ScaleCenterResultEntity::getWritingUserType, writingUserType)
                .eq(ScaleCenterResultEntity::getWritingUserId, writingUserId)
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public ScaleCenterResultEntity queryScaleResultByScaleResultIdAndStatus(Long scaleResultId, Integer scaleResultStatus) {
        if (ObjectUtil.isNull(scaleResultId) || ObjectUtil.isNull(scaleResultStatus)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> wrapper = Wrappers.<ScaleCenterResultEntity>lambdaQuery()
                .eq(ScaleCenterResultEntity::getScaleResultId, scaleResultId)
                .eq(ScaleCenterResultEntity::getScaleStatus, scaleResultStatus)
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    @Override
    public List<ScaleCenterResultEntity> queryScaleResultByWritingProfileIdListAndScaleStatus(List<Long> patientProfileIdList, Integer scaleStatus) {
        if (CollectionUtil.isEmpty(patientProfileIdList) || ObjectUtil.isNull(scaleStatus)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> wrapper = Wrappers.<ScaleCenterResultEntity>lambdaQuery()
                .in(ScaleCenterResultEntity::getWritingProfileId, patientProfileIdList)
                .eq(ScaleCenterResultEntity::getScaleStatus, scaleStatus)
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ScaleCenterResultEntity::getCreatedAt);
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterResultEntity> queryScaleResultByWritingNameAndFirstPinyin(String keyStr) {
        if (StrUtil.isEmpty(keyStr)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> wrapper = Wrappers.<ScaleCenterResultEntity>lambdaQuery()
                .eq(ScaleCenterResultEntity::getScaleStatus, ScaleStatusEnum.WRITE.getValue())
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .and(qw -> {
                    qw.like(ScaleCenterResultEntity::getWritingName, keyStr)
                            .or().like(ScaleCenterResultEntity::getWritingFirstNamePinyin, keyStr);
                });
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterResultEntity> queryScaleResultByScaleResultIdList(List<Long> resultIdList) {
        if (CollectionUtil.isEmpty(resultIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> wrapper = Wrappers.<ScaleCenterResultEntity>lambdaQuery()
                .in(ScaleCenterResultEntity::getScaleResultId, resultIdList)
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public ScaleCenterResultEntity queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(Long ucDoctorId, Long ucPatientId) {
        if (ObjectUtil.isNull(ucDoctorId) || ObjectUtil.isNull(ucPatientId)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterResultEntity> wrapper = Wrappers.<ScaleCenterResultEntity>lambdaQuery()
                .eq(ScaleCenterResultEntity::getUcDoctorId, ucDoctorId)
                .eq(ScaleCenterResultEntity::getUcPatientId, ucPatientId)
                .eq(ScaleCenterResultEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ScaleCenterResultEntity::getCreatedAt)
                .last("limit 1");
        return this.getOne(wrapper);
    }
}
