package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomPaBO;
import com.naiterui.ehp.bs.recommend.dto.LatestPrescriptionDoctorDTO;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 医生服务相关推荐接口(hessian接口迁移)
 *
 * @author guoyongxiang
 * @date 2019-06-28 15:00
 * @since 1.0.0
 */
public interface IDrPtRecomService {

    /**
     * 根据推荐ID获取详情列表
     *
     * @param recommendIds
     *
     * @return
     */
    List<MedicationRecomDetailBO> getRecomDetails(Set<Long> recommendIds);

    /**
     * 获取指定日期范围类的推荐
     *
     * @param recomStatus
     * @param start
     * @param end
     *
     * @return
     */
    List<MedicationRecomBO> getSpecifydayRecom(Integer recomStatus, Date start, Date end);

    /**
     * 患者APP-获取医生推荐列表
     * IRecomService.getRecomDrugList()
     *
     * @param patientId
     * @param doctorId
     * @param consultId
     * @param page
     * @param num
     *
     * @return
     *
     * @Author mudou
     * @Date 2017年8月28日
     * @since 2.9.0
     */
    PageVO<MedicationRecomPaBO> getRecomDrugList(Long patientId, Long doctorId, Long consultId, int page, int num);

    /**
     * 患者是否存在处方
     * @param patientId
     * @return
     */
    boolean getIfExistRecomByPatientId(Long patientId, Long doctorId);


    /**
     * 获取患者最近一次处方的医生信息
     * @param patientId
     * @return
     */
    LatestPrescriptionDoctorDTO getLatestPrescriptionDoctor(Long patientId);

    /**
     * 修改药师章
     */
    void modifyDrSeal(Long pharmacistId, Integer agencyId, String pharmacistName) throws IOException;
}
