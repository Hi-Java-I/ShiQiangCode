package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.UcPatientAccountTypeInfoEntity;

import java.util.List;

/**
 * <p>
 * 患者账号类型
 * </p>
 *
 * @author xushaohua
 * @since 2023-1-9
 */
public interface IUcPatientAccountTypeInfoService extends IService<UcPatientAccountTypeInfoEntity> {

    /**
     * 根据aliPayId查询患者账号信息
     *
     * @param aliPayId
     * @return
     */
    UcPatientAccountTypeInfoEntity getOneByAliPayId(String aliPayId);

    /**
     * 根据unionId查询患者账号信息
     *
     * @param unionId
     * @return
     */
    UcPatientAccountTypeInfoEntity getOneByUnionId(String unionId);

    /**
     * 根据aliPayId和ucUserId查询数据总数
     *
     * @param aliPayId
     * @param ucUserId
     * @return
     */
    Integer countByAliPayIdAndUcUserId(String aliPayId, Long ucUserId);

    /**
     * 根据ucUserId查询数据
     *
     * @param ucUserId
     * @return
     */
    List<UcPatientAccountTypeInfoEntity> listByUcUserId(Long ucUserId);

    /**
     * 幂等性保存表数据
     *
     * @param platformId
     * @param ucUserId
     * @param patientAccountType
     * @return
     */
    boolean saveUcPatientAccountTypeInfo(String platformId, Long ucUserId, Integer patientAccountType);

    String getPlatformId(Long ucUserId, Integer accountType);
}
