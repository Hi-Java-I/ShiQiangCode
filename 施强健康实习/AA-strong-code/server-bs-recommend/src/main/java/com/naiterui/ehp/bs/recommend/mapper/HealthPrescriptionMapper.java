package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.health.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Auther: zkp
 * @Date: 2021/7/6
 */
@Mapper
public interface HealthPrescriptionMapper extends BaseMapper<DrHealthPrescription> {


    List<HealthPrescriptionVO> getList(@Param("ids") Set<Long> ids);

    List<HealthPrescriptionVO> getEffectiveHealthPrescriptionList(@Param("ids") Set<Long> ids);

    List<HealthRecomDetailVO> getDetails(@Param("prescriptionIds") Set<Long> prescriptionIds);

    void update(@Param("ids") Collection<Long> ids, @Param("status") Integer status);

    DrHealthPrescription findById(@Param("id") Long id);

    List<Long> selectNoPayList(@Param("skuId") Long skuId);

    void updatePrice(@Param("ids") List<Long> ids, @Param("price") Integer price);

    IPage<Long> getMyHealthPrescriptionId(Page<Long> pageParam,
                                          @Param("patientId") Long patientId,
                                          @Param("isBought") Boolean isBought);

    IPage<Long> getMyHealthPrescriptionIdByUserCenter(Page<Long> pageParam,
                                          @Param("ucPatientId") Long ucPatientId,
                                          @Param("isBought") Integer isBought);

    List<Long> getMyHealthPrescriptionIdByUserCenterList(@Param("ucPatientId") Long ucPatientId,
                                                         @Param("isBought") Integer isBought,
                                                         @Param("ucDoctorId") Long ucDoctorId);

    IPage<Long> getHealthPrescriptionId(Page<Long> pageParam,
                                                      @Param("ucPatientId") Long ucPatientId,
                                                      @Param("isBought") Integer isBought);

    IPage<HealthPrescriptionProductVO> getMyHealthPrescriptionByPage(Page<Long> pageParam,
                                                               @Param("ucPatientId") Long ucPatientId,
                                                               @Param("isBought") Boolean isBought);

    List<HealthPrescriptionProductVO> getMyHealthPrescription(@Param("idList") List<Long> idList);


    DrHealthPrescription getByPrescriptionNote(@Param("serialNumber") String serialNumber);

    List<DrHealthPrescription> listBySerialNumber(@Param("serialNumberList") Set<String> serialNumberList);

    List<DrHealthPrescription> listByIds(@Param("ids") Set<Long> ids);

    IPage<HealthPrescriptionProductVO> getListByPatientAndDoctorAndRecommendStatus(Page<Long> pageParam,
                                                                                   @Param("prescriptionDTO") PrescriptionDTO prescriptionDTO,
                                                                                   @Param("recommendStatusList") List<Integer> recommendStatusList);

    /**
     * 健康辅助方列表
     */
    List<HealthPrescriptionProductVO> getListByIdList(@Param("idList") List<Long> idList);

    /**
     * 根据医患用户中心id，获最近的一次健康辅助方
     *
     * @param doctorId
     * @param patientId
     * @return {@link DrHealthPrescription}
     */
    List<DrHealthPrescription> getLastHealthPrescriptionByDoctorPatientIdAndNum(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId, @Param("num") Integer num);


    /**
     * 根据医患用户中心id，获最近的一次健康辅助方
     *
     * @param doctorId
     * @param patientId
     * @return {@link DrHealthPrescription}
     */
    List<DrHealthPrescription> getLastHealthPrescriptionByDoctorPatientIdAndNumAndPatientProfileId(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId, @Param("num") Integer num, @Param("patientProfileId") Long patientProfileId);



    /**
     * 根据医患id，获取最近的一次健康辅助方
     *
     * @param doctorId
     * @param patientId
     * @return {@link DrHealthPrescription}
     */
    DrHealthPrescription getLastHealthPrescriptionByDoctorPatientId(@Param("doctorId") Long doctorId, @Param("patientId") Long patientId);

    List<DrHealthPrescription> getByDateListAndUcPatientId(@Param("ucPatientId") Long ucPatientId, @Param("dateList") List<String> dateList);

    /**
     * 根据 医患 + 时间 获取健康辅助方信息
     * @param ucPatientId  患者ucUserId
     * @param ucDoctorId   医生ucUserId
     * @param dateList     时间集合
     * @return 健康辅助方集合
     */
    List<HealthPrescriptionDetailVO> getByDateListUcDoctorIdAndUcPatientId(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("dateList") List<String> dateList);

    List<HealthPrescriptMaxInfoVO> selectOnlyHealthSetCancelCure(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    void updatePatientIdBySerialNumber(@Param("serialNumber") String serialNumber, @Param("patientId") Long patientId,
                                       @Param("ucPatientId") Long ucPatientId, @Param("consultId") Long consultId,
                                       @Param("patientName") String patientName, @Param("patientAge") Integer patientAge,
                                       @Param("patientGender") Integer patientGender, @Param("patientProfileId") Long patientProfileId);

    /**
     * 根据 医患 + 问诊id 获取健康辅助方信息
     * @param ucPatientId  患者ucUserId
     * @param ucDoctorId   医生ucUserId
     * @param cureConsultId     时间集合
     * @return 健康辅助方集合
     */
    List<HealthPrescriptionDetailVO> getByCureConsult(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("cureConsultId") Long cureConsultId);

    /**
     * 根据医生和患者ID查询最新健康辅助方记录
     *
     * @param ucDoctorId  医生ID
     * @param ucPatientId 患者ID
     * @return 患者处方信息
     */
    LastPatientInfoVo selectLatestPrescription(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);
    /**
     * 查询未购买未过期未作废的健康辅助方
     *
     * @param healthProductsSns
     * @return
     */
    List<DrHealthPrescription> listBySerialNumberNotBuyNotExpiredAndNotInvalid(@Param("healthProductsSns") List<String> healthProductsSns);

    List<DrHealthPrescription> queryDoctorPrescriptionRecord(@Param("ucDoctorId") Long ucDoctorId, @Param("searchKey") String searchKey,
                                                             @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime,
                                                             @Param("patientProfileIds") List<Long> patientProfileIds);

}
