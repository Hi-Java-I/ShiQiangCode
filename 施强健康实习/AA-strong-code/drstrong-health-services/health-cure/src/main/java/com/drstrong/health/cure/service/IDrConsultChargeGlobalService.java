package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.cure.entity.DrConsultChargeGlobal;
import java.util.List;


/**
 * <p>
 * 医生资费全局设置表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-07-17
 */
public interface IDrConsultChargeGlobalService extends IService<DrConsultChargeGlobal> {

    /**
     * 设置诊费信息
     * @param chargeGlobalVO
     * @return
     */
    Integer setByConsultChargeGlobalVO(ConsultChargeGlobalVO chargeGlobalVO);

    /**
     * 保存如果不存在
     * @param chargeGlobalVO
     * @return
     */
    Integer saveIfNotExist(ConsultChargeGlobalVO chargeGlobalVO);

    /**
     * 通过doctor ids / doctor ids 查询
     * @param ucDoctorId
     * @param doctorId
     * @return
     */
    ConsultChargeGlobalVO selectById(Long ucDoctorId,Long doctorId);

    /**
     * 通过doctor ids / doctor ids 查询
     * @param ucDoctorIds
     * @param doctorIds
     * @return
     */
    List<ConsultChargeGlobalVO> selectByIds(List<Long> ucDoctorIds,List<Long> doctorIds);

    /**
     * 是否为首诊免费
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     */
    Boolean checkFirstConsult(Long ucDoctorId, Long ucPatientId, Long consultId);

    /**
     * 医生发起问诊默认免费
     * @param ucDoctorId
     * @return
     */
    Boolean checkDoctorAddCureFree(Long ucDoctorId);

    /**
     * 查询是否首诊免费
     * @param ucDoctorId
     * @return
     */
    Boolean selectConsultChargeBySource(Long ucDoctorId, Long doctorId, Integer source);
}
