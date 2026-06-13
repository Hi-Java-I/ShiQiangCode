package com.drstrong.health.cure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.cure.DoctorCureRecordReq;
import com.drstrong.health.common.request.cure.NoFollowUpReconsultCntRequest;
import com.drstrong.health.common.response.cure.NoFollowUpReconsultCntResponse;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultRecentlyVO;
import com.drstrong.health.common.vo.cure.DoctorCureRecordInfoVO;
import com.drstrong.health.common.vo.workBench.ReconsultPatientInfoVO;
import com.drstrong.health.cure.dto.request.ConsultDoctorStatisticsRequest;
import com.drstrong.health.cure.dto.request.DoctorCureRecordQueryReq;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.vo.consult.ConsultDoctorStatisticsDetailVO;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.cure.vo.consult.PatientCureInfoVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 问诊 Mapper 接口
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */
@Repository
public interface CureConsultMapper extends BaseMapper<CureConsult> {

    /**
     * 根据医生用户中心id获取患者问诊信息
     *
     * @param ucDoctorId 医生用户中心id
     * @return {@link List< PatientCureInfoVO>}
     * @author lx
     * @date 2021/11/29 19:58
     */
    List<PatientCureInfoVO> getPatientCureInfoByDoctorId(Long ucDoctorId);

    /**
     * 根据医生用户中心id获取患者问诊信息【多个医生】
     *
     * @param ucDoctorIds
     * @return {@link List< PatientCureInfoVO>}
     * @author lx
     * @date 2022/1/17 16:35
     */
    List<PatientCureInfoVO> batchGetPatientCureInfoByDoctorIds(List<Long> ucDoctorIds);


    List<CureConsultPatientDateVO> getYesterdayCureConsults(@Param("ucPatientIds") Set<Long> ucPatientIds);


    IPage<ConsultDoctorStatisticsDetailVO> pageDoctorConsult(Page<?> page, @Param("queryDTO") ConsultDoctorStatisticsRequest queryDTO);

    List<CureConsultPatientDateVO> selectCureTimeByDateAndId(@Param("ucPatientIdList")List<Long> ucPatientIdList,
                                                             @Param("consultStatusList")List<Integer> consultStatusList,
                                                             @Param("startDate")Date startDate,
                                                             @Param("endDate")Date endDate);


    Integer  selectCountByDateAndIdAndCreatTime(@Param("ucPatientId") Long ucPatientId, @Param("timeFrom") LocalDateTime timeFrom, @Param("timeTo") LocalDateTime timeTo);

    CureConsultRecentlyVO getConsultRecently(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId);

    CureConsultRecentlyVO getConsultRecentlyAndType(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("type")Integer  consultType);

    Integer getNoFollowUpReconsultCnt(@Param("request") NoFollowUpReconsultCntRequest request);

    List<NoFollowUpReconsultCntResponse> getNoFollowUpReconsultCntGroupByDoctor(@Param("request") NoFollowUpReconsultCntRequest request);

    IPage<ReconsultPatientInfoVO> getNoFollowUpReconsultPatients(Page<ReconsultPatientInfoVO> page, @Param("request")NoFollowUpReconsultCntRequest request);

    CureConsultPatientDateVO getOnlyConsultRecently(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId);

    CureConsultPatientDateVO getLastInfo(@Param("ucPatientId") Long ucPatientId);

    Integer getDoctorCureRecordQuantity(@Param("req") DoctorCureRecordQueryReq req);

    IPage<DoctorCureRecordInfoVO> pageDoctorCureRecord(Page<?> page, @Param("req") DoctorCureRecordQueryReq req);

    IPage<DoctorCureRecordInfoVO> pageDoctorCureRecordPatientProfile(Page<?> page, @Param("req") DoctorCureRecordQueryReq req);

}
