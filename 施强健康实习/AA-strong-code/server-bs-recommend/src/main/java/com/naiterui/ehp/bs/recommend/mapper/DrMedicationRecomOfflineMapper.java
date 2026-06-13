package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.common.dto.prescription.OfflinePrescriptionTimeDTO;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.recom.OfflinePrescriptionVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 线下处方表 Mapper 接口
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
public interface DrMedicationRecomOfflineMapper extends BaseMapper<DrMedicationRecomOffline> {

    IPage<OfflinePrescriptionVO> getOfflinePrescriptionList(Page<OfflinePrescriptionVO> page,
                                                            @Param("prescriptionDTO") PrescriptionDTO prescriptionDTO,
                                                            @Param("role")Integer role);


    List<String> getSnByTime(@Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo, @Param("ucPatientId") Long ucPatientId, @Param("businessId") Long businessId , @Param("uploadType") Integer uploadType);

    List<OfflinePrescriptionTimeDTO> getOfflinePrescriptionTimeDTOBySn(@Param("snList") Collection<String> snList);

    /**
     * 根据医生id获取建档的线下患者id
     *
     * @param doctorId 医生老id
     * @return
     */
    List<Long> getOfflinePatientIdArchiveListByDoctorId(@Param("doctorId") Long doctorId);

    List<RecomMaxEndTimeVO> getOfflineDrugByDoctorIdAndDate(@Param("doctorId") Long doctorId);

    List<MedicationDealDTO> getInitMedicationOffRecomListByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
