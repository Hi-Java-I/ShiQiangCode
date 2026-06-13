package com.drstrong.health.cure.service.cure;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.vo.consult.SimpleConsultChargeVO;

import java.util.List;
import java.util.Set;

/**
 * 医患图文咨询费service
 *
 * @author liuqiuyi
 * @date 2025/10/29 14:03
 */
public interface ConsultFeeConfigService extends IService<ConsultFeeConfigEntity> {

    /**
     * 保存或者更新医患图文咨询费 - 加锁
     *
     * @author liuqiuyi
     * @date 2025/10/29 15:27
     */
    Long saveOrUpdateFeeConfigAsLock(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto);

    /**
     * 保存或者更新医患图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/10/29 15:27
     */
    Long saveOrUpdateFeeConfig(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto);

    /**
     *  保存或者更新医患 电话 和 视频 咨询费
     *
     * @param consultFeeConfigSaveDto
     * @return {@link Long }
     */
    Long saveOrUpdatePublicFeeConfig(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto);

    /**
     *  保存或者更新医患 电话 和 视频 咨询费 - 加锁
     *
     * @param consultFeeConfigSaveDto
     * @return {@link Long }
     */
    Long saveOrUpdatePublicFeeConfigAsLock(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto);

    /**
     * 根据医生ID查询咨询费用配置
     *
     * @param ucDoctorId 医生ID
     * @return 咨询费用配置
     */
    List<ConsultFeeConfigEntity> listByUcIdAndStatus(Long ucDoctorId, Long ucPatientId, Integer configStatus, Integer serviceType);

    /**
     * 根据所有的字段查询咨询费用配置
     *
     * @author liuqiuyi
     * @date 2025/11/1 14:15
     */
    ConsultFeeConfigEntity queryByAllFields(ConsultFeeConfigEntity consultFeeConfigEntity);

    /**
     * 根据医生ID和患者id集合查询咨询费用配置
     *
     * @author liuqiuyi
     * @date 2025/10/30 15:39
     */
    List<ConsultFeeConfigEntity> listByUcIdAndStatus(Long ucDoctorId, Set<Long> ucPatientIds, Integer configStatus, Integer serviceType);

    /**
     * 根据医生ID和患者id集合查询咨询费用配置
     *
     * @author liuqiuyi
     * @date 2025/10/31 10:08
     */
    List<ConsultFeeConfigEntity> listByUcIdAndStatus(Set<Long> ucDoctorIds, Long ucPatientId, Integer configStatus, Integer serviceType);

    /**
     * 获取全局默认配置
     *
     * @return 全局默认配置
     */
    ConsultFeeConfigEntity getGlobalDefault();

    /**
     * 更新医生全局图文咨询费的启用状态
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:13
     */
    void updateConfigStatus(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest);

    /**
     * 删除医生图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/10/29 21:29
     */
    void deleteConsultFeeById(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest);

    /**
     * 删除医生图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/11/1 10:32
     */
    void deleteConsultFeeByIdList(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);


    SimpleConsultChargeVO getDoctorFeeByUcId(Long ucDoctorId, Long ucPatientId);

    /**
     * 批量保存患者的图文咨询费（加锁）
     *
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    List<Long> listSavePatientConsultFeeAsLock(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);

    /**
     * 批量保存患者的图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    List<Long> listSavePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);

    /**
     * 批量保存患者的图文咨询费（加锁）
     *
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    List<Long> listUpdatePatientConsultFeeAsLock(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);

    /**
     * 批量保存患者的图文咨询费
     *
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    List<Long> listUpdatePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);
}
