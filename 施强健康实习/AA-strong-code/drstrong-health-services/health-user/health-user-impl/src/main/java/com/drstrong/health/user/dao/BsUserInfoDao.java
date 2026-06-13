package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 医药代表-基础信息 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-17
 */
public interface BsUserInfoDao extends BaseMapper<BsUserInfoEntity> {

    Long getUcUserIdByBusinessId(Long businessId);

    void resetUcUserData();

    List<String> getPhoneList();

    Long getInitUcUserIdPendingCount();

    Integer getAccountNum(Long postId,Integer companyId);

    BsUserInfoEntity selectByErpId(String erpId);

    BsUserInfoEntity selectByUcUserId(Long ucUserId);

    List<BsUserInfoEntity> selectByUcUserIds(@Param("ucUserIdList") List<Long> ucUserIdList);

    BsUserInfoEntity selectByPhone(@Param("phone") String phone);

    BsUserInfoEntity selectBDByUcDoctorId(@Param("ucDoctorId") Long ucDoctorId);

    BsUserInfoEntity selectBDByOldDoctorId(@Param("doctorId") Long doctorId);

    List<Integer> selectDoctorIdByBD(@Param("erpIdList") List<String> erpIdList);

    List<DoctotIdInfoVO> selectDoctorUcIdByBD(@Param("erpIdList") List<String> erpIdList);

    List<BsUserInfoEntity> selectByIds(@Param("businessIdList") List<Long> businessIdList);

    List<String> selectAllEffectiveBdErpId();

    List<Long> selectAllEffectiveBdUcId();

    List<BsUserInfoVO> selectBDByUcDoctorIds(@Param("ucDoctorIds") List<Long> ucDoctorIds);

    List<BsUserInfoVO> selectBDByBdName(@Param("bdName") String bdName);

    List<DoctotIdInfoVO> selectDoctorByUcBdId(@Param("ucBdId") List<Long> ucBdId);

    BsUserInfoEntity getBdByUcUserId(@Param("userId") Long userId);
}
