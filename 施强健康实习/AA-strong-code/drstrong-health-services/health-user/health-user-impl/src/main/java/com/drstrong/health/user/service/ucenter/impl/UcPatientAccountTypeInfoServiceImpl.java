package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.constants.PatientConstant;
import com.drstrong.health.user.dao.UcPatientAccountTypeInfoDao;
import com.drstrong.health.user.entity.UcPatientAccountTypeInfoEntity;
import com.drstrong.health.user.service.ucenter.IUcPatientAccountTypeInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 患者账号类型
 * </p>
 *
 * @author xushaohua
 * @since 2023-1-9
 */
@Service
@Slf4j
public class UcPatientAccountTypeInfoServiceImpl extends ServiceImpl<UcPatientAccountTypeInfoDao, UcPatientAccountTypeInfoEntity>
        implements IUcPatientAccountTypeInfoService {

    @Override
    public UcPatientAccountTypeInfoEntity getOneByAliPayId(String aliPayId) {
        if (StringUtils.isEmpty(aliPayId)) {
            return null;
        }
        return this.baseMapper.selectOne(Wrappers.<UcPatientAccountTypeInfoEntity>lambdaQuery()
                .eq(UcPatientAccountTypeInfoEntity::getAccountType, PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY)
                .eq(UcPatientAccountTypeInfoEntity::getPlatformId, aliPayId)
        );
    }

    @Override
    public UcPatientAccountTypeInfoEntity getOneByUnionId(String unionId) {
        if (StringUtils.isEmpty(unionId)) {
            return null;
        }
        return this.baseMapper.selectOne(Wrappers.<UcPatientAccountTypeInfoEntity>lambdaQuery()
                .eq(UcPatientAccountTypeInfoEntity::getAccountType, PatientConstant.PATIENT_ACCOUNT_TYPE_WECHAT)
                .eq(UcPatientAccountTypeInfoEntity::getPlatformId, unionId)
        );
    }

    @Override
    public Integer countByAliPayIdAndUcUserId(String aliPayId, Long ucUserId) {
        if (ObjectUtil.isNull(ucUserId)) {
            return 0;
        }
        return this.baseMapper.selectCount(Wrappers.<UcPatientAccountTypeInfoEntity>lambdaQuery()
                .eq(UcPatientAccountTypeInfoEntity::getPlatformId, aliPayId)
                .eq(UcPatientAccountTypeInfoEntity::getUcUserId, ucUserId)
                .eq(UcPatientAccountTypeInfoEntity::getAccountType, PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY)
        );
    }

    @Override
    public List<UcPatientAccountTypeInfoEntity> listByUcUserId(Long ucUserId) {
        if (ucUserId == null) {
            return new ArrayList<>();
        }
        return this.baseMapper.selectList(Wrappers.<UcPatientAccountTypeInfoEntity>lambdaQuery()
                .eq(UcPatientAccountTypeInfoEntity::getUcUserId, ucUserId)
                .last("limit 20")
        );
    }

    @Override
    public boolean saveUcPatientAccountTypeInfo(String platformId, Long ucUserId, Integer patientAccountType) {
        if (StringUtils.isEmpty(platformId) || ucUserId == null || patientAccountType == null) {
            log.error("保存uc_patient_account_type_info表参数异常, platformId={}, ucUserId={}, patientAccountType={}", platformId, ucUserId, patientAccountType);
            return false;
        }
        UcPatientAccountTypeInfoEntity entity = new UcPatientAccountTypeInfoEntity()
                .setPlatformId(platformId)
                .setUcUserId(ucUserId)
                .setAccountType(patientAccountType);
        return this.saveOrUpdate(entity, Wrappers.<UcPatientAccountTypeInfoEntity>lambdaUpdate()
                .eq(UcPatientAccountTypeInfoEntity::getUcUserId, entity.getUcUserId())
                .eq(UcPatientAccountTypeInfoEntity::getPlatformId, entity.getPlatformId())
                .eq(UcPatientAccountTypeInfoEntity::getAccountType, entity.getAccountType())
        );
    }

    @Override
    public String getPlatformId(Long ucUserId, Integer accountType) {
        UcPatientAccountTypeInfoEntity ucPatientAccountTypeInfoEntity = this.baseMapper.selectOne(Wrappers.<UcPatientAccountTypeInfoEntity>lambdaQuery()
                .eq(UcPatientAccountTypeInfoEntity::getAccountType, accountType)
                .eq(UcPatientAccountTypeInfoEntity::getUcUserId, ucUserId)
        );
        return Objects.isNull(ucPatientAccountTypeInfoEntity) ? null : ucPatientAccountTypeInfoEntity.getPlatformId();
    }
}
