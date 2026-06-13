package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.RequireMedicationCycleDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleQueryDTO;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOfflineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOnlineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.bean.MedicationCyclePlan;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dto.InitValidCaseRecordDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicationCyclePlanDTO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;

import java.util.Date;
import java.util.List;

/**
 * 药品用药周期计划 Service 接口
 */
public interface IMedicationCyclePlanService extends IService<MedicationCyclePlan> {

    /**
     * 开方 + 签收 阶段
     *
     * @param offline
     * @param presOfflineSubmitDTO
     */
    void handleOfflineMedicationCyclePlanPrescriptionAndSign(DrMedicationRecomOffline offline, PresOfflineSubmitDTO presOfflineSubmitDTO);

    /**
     * 线上用药周期计划 - 开具有处方阶段 save原始数据
     * 保存用药周期计划表
     *
     * @param recom
     */
    void handleOnlineMedicationCyclePlanPrescription(MedicationRecom recom);

    /**
     * 线下用药周期计划 - 开具有处方阶段 save原始数据
     * 保存用药周期计划表
     *
     * @param offline
     * @param presOfflineSubmitDTO
     */
    List<MedicationCyclePlan> handleOfflineMedicationCyclePlanPrescription(DrMedicationRecomOffline offline, PresOfflineSubmitDTO presOfflineSubmitDTO);

    /**
     * 根据条件查询用药周期计划
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @param skuCodes       商品skuCode
     * @param skuNames       商品skuName
     * @param medicationCycleStatus 签收状态 是否生效：0-未生效 1-生效（签收）
     * @param prescriptionOnline    处方类型 1-线上处方 2-线下处方
     * @return
     */
    List<MedicationCyclePlan> getMedicationCycleByConditon(List<Long> ucPatientId, List<Long> ucDoctorId, List<String> skuCodes, List<String> skuNames, Integer medicationCycleStatus, Integer prescriptionOnline, Date startDate, Date endDate);

    /**
     * 线上用药周期计划 - 签收阶段
     * 更新签收时间、用药开始/结束/最终时间、是否生效状态字段
     *
     * @param medicationCyclePlanReqs
     */
    void handleOnlineMedicationCyclePlanSign(List<MedicationCyclePlanReq> medicationCyclePlanReqs);

    /**
     * 线下用药周期计划 - 签收阶段
     * 更新签收时间、用药开始/结束/最终时间、是否生效状态字段
     *
     * @param medicationCyclePlans
     */
    void handleOfflineMedicationCyclePlanSign(List<MedicationCyclePlan> medicationCyclePlans);

    /**
     * 线上用药周期计划 - 售后阶段
     * 发起售后更新最终用药结束时间、售后单号、售后用药天数 （取消售后暂时不处理）
     *
     * @param reqs
     */
    void handleOnlineMedicationCyclePlanPostSale(List<MedicationCyclePlanReq> reqs);

    /**
     * 线下触发预生成推送量表
     * @param req
     */
    void handlePreSendAfterInGroupOffline(MedicationCyclePlanOfflineReq req);

    /**
     * 线下用药周期计划 - 售后阶段
     * 发起售后更新最终用药结束时间、售后单号、售后用药天数 （取消售后暂时不处理）
     * 暂无线下药品售后业务
     *
     * @param offline
     */
    void handleOfflineMedicationCyclePlanPostSale(DrMedicationRecomOffline offline);

    /**
     * 线上用药周期计划 - 处方购买阶段
     * 新关联的临观活动组ID及药品是否入组
     */
    MedicationCyclePlanDTO handleOnlineMedicationCyclePlanPurchase(List<MedicationCyclePlanOnlineReq> reqs);


    /**
     * 线下用药周期计划 - 处方购买阶段
     * 新关联的临观活动组ID及药品是否入组
     *
     * @param medicationCyclePlans
     */
//    void handleOfflineMedicationCyclePlanPurchase(List<MedicationCyclePlan> medicationCyclePlans, MedicationCyclePlanOfflineReq req);

    /**
     * 购买+签收 阶段
     * 废弃
     *
     * @param req
     */
//    @Deprecated
//    void handleOfflineMedicationCyclePlanPurchaseAndSign(MedicationCyclePlanOfflineReq req);

    /**
     * 获取用药周期
     * @param medicationCycleQueryDTO
     * @return
     */
    List<MedicationCycleInfoDTO> queryMedicationCycleByConditonList(MedicationCycleQueryDTO medicationCycleQueryDTO);

    /**
     *  查询数量
     * @param serialNumbers
     * @return
     */
    int countMedicationCyclePlanBySerialNumber(List<String> serialNumbers);

    /**
     * 历史数据处理
     */
    String initMedicationCycleDataAndValidCaseRecord(InitValidCaseRecordDTO dto);

    /**
     * 生成【续方提醒】患者待办
     */
    void createXuFangRemindPatientBacklog(String param);

    /**
     * 失效【续方提醒】患者待办
     */
    void invalidXuFangRemindPatientBacklog(String param);

    /**
     * 续方列表获取用药周期小于等于3天和结束后七天内的数据
     *
     * @param ucPatientId
     * @return
     */
    List<RequireMedicationCycleDTO> getRequireMedicationCyclePlan(Long ucPatientId, Long ucDoctorId);
    /**
     * 延迟处理 发mq
     * @param response
     */
    void delayHandleValidCaseRecord(MedicationCyclePlanDTO response);
}