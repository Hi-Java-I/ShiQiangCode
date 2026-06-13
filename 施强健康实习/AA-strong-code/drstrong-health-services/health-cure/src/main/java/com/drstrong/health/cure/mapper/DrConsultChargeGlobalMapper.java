package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.cure.entity.DrConsultChargeGlobal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 医生资费全局设置表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-07-17
 */
@Mapper
public interface DrConsultChargeGlobalMapper extends BaseMapper<DrConsultChargeGlobal> {

    /**
     * 设置诊费信息
     * @param chargeGlobalVO
     * @return
     */
    Integer setByConsultChargeGlobalVO(@Param("chargeGlobalVO") ConsultChargeGlobalVO chargeGlobalVO);

    /**
     * 通过doctor ids / doctor ids 查询
     * @param ucDoctorId
     * @param doctorId
     * @return
     */
    ConsultChargeGlobalVO selectByDoctorIdAndUcDoctorId(@Param("ucDoctorId") Long ucDoctorId, @Param("doctorId") Long doctorId);

    /**
     * 通过doctor ids / doctor ids 查询
     * @param ucDoctorIds
     * @param doctorIds
     * @return
     */
    List<ConsultChargeGlobalVO> selectByDoctorIdsAndUcDoctorIds(@Param("ucDoctorIds") List<Long> ucDoctorIds, @Param("doctorIds") List<Long> doctorIds);

}
