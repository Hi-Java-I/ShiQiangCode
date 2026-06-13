package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.cure.entity.BsUserInfoEntity;
import com.drstrong.health.cure.entity.Doctor;
import com.drstrong.health.cure.vo.doctor.DoctorVO;
import com.drstrong.health.cure.vo.reserve.ReserveBaseInfoVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 医生基础信息- Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2021-09-11
 */
public interface DoctorMapper extends BaseMapper<Doctor> {

    ReserveBaseInfoVO getDoctorInfo(@Param("ucDoctorId") Long ucDoctorId);

    /**
     * 可预约列表
     * @param ucPatientId
     * @return
     */
    List<DoctorVO> validDoctorList(Long ucPatientId);

    /**
     * 获取绑定bd数目
     * @param id
     * @return
     */
    BsUserInfoEntity  getCountBd(Long id);
}
