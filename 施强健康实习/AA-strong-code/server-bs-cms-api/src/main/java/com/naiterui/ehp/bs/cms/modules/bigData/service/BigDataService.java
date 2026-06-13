package com.naiterui.ehp.bs.cms.modules.bigData.service;


import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStat;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStatExtra;
import com.naiterui.ehp.bs.cms.modules.bigData.request.DataAnalyseEffectivenessRequest;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomDiagEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomSkuEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.recommend.request.UpdateEffectiveRateRequest;
import com.naiterui.ehp.bs.cms.modules.wms.vo.DoctorAssistantServiceStatisticsVO;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Set;

/**
 * @author liping
 * @since 2022/7/4
 */
public interface BigDataService {

    /**
     * 获取医助服务人次
     *
     * @param ucDoctorId
     * @param dateStr
     * @return
     */
    Integer getDoctorAssistantServiceCnt(Long ucDoctorId, String dateStr);

    /**
     * 获取医生年度医助服务人次
     *
     * @param ucDoctorId 医生用户中心id
     * @param year       年
     * @return {@link Integer}
     */
    Integer getDoctorYearDoctorAssistantServiceCnt(Long ucDoctorId, String year);

    /**
     * 获取医生月销售积分
     *
     * @param doctorId 医生非用户中心id
     * @param dateStr  月份字符串
     * @return {@link Long}
     */
    Long getDoctorMonthSaleScore(Long doctorId, String dateStr);

    /**
     * 获取医生的医助服务统计信息
     *
     * @param ucDoctorId 医生用户中心id
     * @param yearMonth  年月字符串，yyyy-MM
     * @return
     */
    DoctorAssistantServiceStatisticsVO getDoctorAssistantServiceStatistics(Long ucDoctorId, String yearMonth);

    /**
     * 获取该医生患者的服务次数
     */
    Integer getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId);


    PageResult<RecomDiagEffectDayStatResponse> recomDiagEffectDayStatPage(DataAnalyseEffectivenessRequest request);


    void recomDiagEffectDayStatExport(DataAnalyseEffectivenessRequest request
            , HttpServletRequest httpServletRequest, HttpServletResponse response);

    PageResult<RecomSkuEffectDayStatResponse>    RecomSkuEffectDayStatPage(DataAnalyseEffectivenessRequest request);


    void RecomSkuEffectDayStatExport(DataAnalyseEffectivenessRequest request
            , HttpServletRequest httpServletRequest, HttpServletResponse response);

    /**
     * 根据推荐处方ID查询有效率
     * @param presRecomIds
     * @return
     */
    List<AdsHuihuiRecomEffectDayStat> getRecomEffectDayStatByPresRecomIds(Set<Long> presRecomIds);

    /**
     * 根据推荐处方ID查询有效率
     * @param presRecomId
     * @return
     */
    AdsHuihuiRecomEffectDayStat getRecomEffectDayStatByPresRecomId(Long presRecomId);

    AdsHuihuiRecomEffectDayStatExtra getRecomEffectDayStatExtraByPresRecomId(Long presRecomId);

    AdsHuihuiRecomEffectDayStatExtra getRecomEffectDayStatExtraByPrescriptionSnAndType(String prescriptionSn, Integer prescriptionBusinessType);

    void updateEffectiveRate(UpdateEffectiveRateRequest updateEffectiveRateRequest);

    List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(Set<Long> prescriptionRecomId);


    /**
     * 根据处方编号查询有效率
     *
     * @param prescriptionSnList
     * @return
     */
    List<PrescriptionEffectivenessDTO> getPrescriptionEffectivenessRateByPrescriptionSn(Set<String> prescriptionSnList);
}
