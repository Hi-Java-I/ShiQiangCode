package com.drstrong.health.cure.service;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.cure.dto.DoctorChargeDTO;
import com.drstrong.health.cure.entity.DrMessageConsultCharge;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.cure.vo.consult.SimpleConsultChargeVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 医生图文咨询收费设置表 服务类
 * </p>
 *
 * @author lixing
 * @since 2021-09-08
 */
public interface IDrMessageConsultChargeService extends IService<DrMessageConsultCharge> {

    /**
     * 设置医生全局诊费
     *
     * @param doctorId 医生id
     * @param price 价格，单位分
     * @return
     */
    CommonResponse setDoctorGlobalCharge(Long doctorId, Integer price);

    /**
     * 设置医生的患者的诊费
     *
     * @param doctorChargeDTO
     * @return
     */
    CommonResponse setDoctorPatientCharge(DoctorChargeDTO doctorChargeDTO);

    /**
     * 根据旧id获取医生的诊费
     * 如果patientId为0，表示医生的全局诊费
     * 如果patientId非0，表示这个患者在当前医生的诊费
     *
     * @param doctorId
     * @param patientId
     * @return
     */
    SimpleConsultChargeVO getDoctorFee(Long doctorId, Long patientId);


    /**
     * 根据用户中心id获取医生的诊费
     * 如果ucPatientId为0，表示医生的全局诊费
     * 如果ucPatientId非0，表示这个患者在当前医生的诊费
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    SimpleConsultChargeVO getDoctorFeeByUcId(Long ucDoctorId, Long ucPatientId);

    /**
     * 根据医生和患者id批量获诊费取
     *
     * @param list
     * @return {@link List< SimpleConsultChargeVO>}
     * @author lx
     * @date 2022/1/4 16:35
     */
    List<SimpleConsultChargeVO> batchGetConsultChargeByDoctorIdsAndPatientIds(List<SimpleConsultChargeVO> list);

    Integer getDoctorFeeOrDefaultByUcId(Long ucDoctorId, Long ucPatientId);

    /**
     * 批量获取医生跟患者的诊费
     */
    Map<Long, Integer> getDoctorFeeOrDefaultListByUcId(Long ucDoctorId, Set<Long> ucPatientIds);

    /**
     * 批量获取医生跟患者的诊费
     */
    Map<Long, List<CureConsultFeeResponse>> getDoctorFeeOrDefaultListByUcIdNew(Long ucDoctorId, Set<Long> ucPatientIds);

    /**
     * 批量获取医生跟患者的诊费
     */
    Map<Long, List<CureConsultFeeResponse>> getDoctorFeeListByUcIdNew(Long ucDoctorId, Set<Long> ucPatientIds);

    /**
     * 批量获取诊费的来源
     * @param ucDoctorId
     * @param ucPatientIds
     * @return
     */
    Map<Long, Integer> getChargeSetDefaultOrDoctor(Long ucDoctorId, Set<Long> ucPatientIds);
}
