package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.drstrong.health.common.vo.recom.PrescriptionEffectivenessSimpleVO;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectiveness;
import com.naiterui.ehp.bs.recommend.controller.response.DeterminingSerialNumberResponse;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.FollowupDetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.InitDetermineEffectivenessDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 处方有效性统计表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-05
 */
public interface IPrescriptionEffectivenessService extends IService<PrescriptionEffectiveness> {

    /**
     * 根据处方笺编号查询需要同时一起判定的所有处方
     *
     * @param serialNumber
     * @return
     */
    List<String> checkAndGetDetermineSerialNumbers(String serialNumber);

    /**
     * 公共判定处方的方法
     *
     * @param serialNumber
     * @param originalSource
     * @param userId
     * @param role
     * @param determineResult
     * @param determineBySerialNumber
     */
    void commonDetermineEffectiveness(String serialNumber, Integer originalSource, Long userId, Integer role,
                                      Integer determineResult, String determineBySerialNumber);

    /**
     * 公共修改判定处方的方法
     *
     * @param originalEffectiveness
     * @param determineResult
     * @param userId
     * @param role
     * @param determineBySerialNumber
     */
    void commonUpdateEffectiveness(PrescriptionEffectiveness originalEffectiveness, Integer determineResult, Long userId,
                                   Integer role, String determineBySerialNumber);

    PrescriptionEffectiveness getBySerialNumber(String serialNumber);


    List<PrescriptionEffectiveness> getBySerialNumbers(Set<String> serialNumbers);

    /**
     * 判定处方
     *
     * @param determineEffectivenessDTO
     * @return
     */
    CommonResponse<Void> determineOrUpdateEffectiveness(DetermineEffectivenessDTO determineEffectivenessDTO);

    /**
     * 判定处方
     *
     * @param determineEffectivenessReq
     * @return
     */
    CommonResponse<Void> determineEffectiveness(DetermineEffectivenessReq determineEffectivenessReq);

    /**
     * 批量保存
     * @param originalSource
     * @param userId
     * @param role
     * @param determineResult
     * @param recoms
     * @param schedules
     * @param determineBySerialNumber
     */
//    void batchSavePrescriptionEffectiveness(Integer originalSource, Long userId, Integer role, Integer determineResult,
//                                            List<MedicationRecom> recoms, List<PatientMedicationSchedule> schedules, String determineBySerialNumber);


    /**
     * 通过用followId 查询判定结果
     *
     * @param followUpPlanIdList
     * @return
     */
    List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(List<Long> followUpPlanIdList);

    Map<String, PrescriptionEffectivenessSimpleVO> batchGetEffectivenessResult(Set<String> serialNumbers);


    /**
     * 通过处方笺编号List查询
     *
     * @param request
     * @return
     */
    List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(PrescriptionEffectivenessRequest request);


    /**
     * 系统判定购买完成处方
     *
     * @param recomId
     * @return
     */
    boolean systemDetermining(Long recomId);

    DeterminingSerialNumberResponse getDetermineSerialNumbersByFollowupId(Long followupPlanId);

    void determineEffectivenessByFollowupId(FollowupDetermineEffectivenessDTO followupDetermineEffectivenessDTO);

    /**
     * 删除有效率判定结果
     *
     * @param serialNumber
     */
    boolean removePrescriptionEffectiveness(String serialNumber);

    /**
     * 初始化系统判定数据 续方数据
     *
     * @param dto
     * @return
     */
    int initSystemPrescriptionEffectiveness(InitDetermineEffectivenessDTO dto);

    /**
     * 根据随访ID判定其关联的所有处方是否存在
     *
     * @param followupPlanId
     * @return
     */
    boolean checkDetermineEffectiveness(Long followupPlanId);

    Boolean checkPrescriptionEffectiveness(Long recomId);
}
