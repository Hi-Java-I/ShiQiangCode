package com.drstrong.health.user.service.bs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;

import java.util.Collection;
import java.util.List;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:02:52
 */
public interface IBsUserInfoService extends IService<BsUserInfoEntity> {

    /**
     * 同步医助数据到用户表中
     */
    void syncBsUserInfoDataToUser(Integer size, boolean isBatch);

    Long getUcUserIdByBusinessId(Long businessId);

    void resetUcUserData();

    void updateAssistant(BsUserInfoEntity bsUserInfoEntity);

    BsUserInfoEntity selectByErpId(String erpId);

    BsUserInfoEntity selectById(Long businessId);

    List<BsUserInfoEntity> selectByIds(List<Long> businessIdList);

    BsUserInfoEntity selectByUcUserId(Long ucUserId);

    List<BsUserInfoEntity> selectByUcUserIds(List<Long> ucUserIdList);

    BsUserInfoEntity selectByPhone(String phone);

    BsUserInfoEntity selectBDByUcDoctorId(Long ucDoctorId);

    BsUserInfoEntity selectBDByOldDoctorId(Long doctorId);

    List<Integer> selectDoctorIdByBD(List<String> erpIdList);

    List<String> selectAllEffectiveBdErpId();

    List<Long> selectAllEffectiveBdUcId();

    List<BsUserInfoVO> selectBDByDoctorIds(List<Long> ucDoctorIds);

    List<DoctotIdInfoVO> selectDoctorUcIdByBD(List<String> erpIdList);

    List<BsUserInfoVO> selectBDByBdName(String bdName);

    Long getBdUcUserIdByDoctorId(Long ucDoctorId);

    List<DoctotIdInfoVO> selectDoctorByUcBdIdList(List<Long> ucBdId);
}
