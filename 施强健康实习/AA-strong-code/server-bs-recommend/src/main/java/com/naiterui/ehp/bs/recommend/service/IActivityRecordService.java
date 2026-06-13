package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.ActivityRecordBO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.followup.remote.domain.vo.ActivityTemplateInfoVO;
import com.drstrong.health.followupengine.remote.domain.dto.ActivityTemplateListDTO;
import com.drstrong.health.followupengine.remote.domain.vo.ActivityTemplateListVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityInfoBO;
import com.naiterui.ehp.bp.bo.recommend.activity.PresActivityRelationBO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.dto.ActivityDTO;
import com.naiterui.ehp.bs.recommend.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.RecomAndActivityDTO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityDetailVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityGroupDetailVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 活动记录 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2022-03-22
 */
public interface IActivityRecordService extends IService<ActivityRecord> {

    /**
     * 获取线上处方的活动信息【批量】
     *
     * @param presIds
     * @return
     */
    List<PresActivityRelationBO> batchGetOnLinePresActivityStatus(List<Long> presIds);

    PageVO<ActivityVO> getActivityListPage(ActivityDTO activityDTO);

    /**
     * 根据处方id和类型查询活动记录信息
     *
     * @param presOfflineId
     * @param presType      0: 线上  1：线下
     * @return
     */
    ActivityRecord getActivityByPresIdAndType(Long presOfflineId, int presType);

    List<ActivityRecord> listByPresIdsAndType(List<Long> presIds, int presType);

    ActivityDetailVO getActivityDetailById(Long activityId) throws BusinessException;

    /**
     * cms/医助活动列表分页
     *
     * @param activityDTO
     * @return
     */
    PageResult<ActivityInfoBO> getActivityInfoPage(ActivityInfoDTO activityDTO);

    /**
     * 根据处方笺获取活动信息
     *
     * @param serialNumber
     * @return
     */
    ActivityRecord getPresActivityRelation(String serialNumber);

    /**
     * 判定治疗状态
     *
     * @param activityId
     * @param recommendId
     * @param prescriptionType
     * @param cureStatus
     * @return
     */
    boolean updateCureStatus(Long activityId, Long recommendId, Integer prescriptionType, Integer cureStatus) throws BusinessException;

    /**
     * 判定结算状态
     *
     * @param activityId
     * @param accountStatus
     * @return
     */
    boolean updateAccountStatus(Long activityId, Integer accountStatus) throws BusinessException;


    /**
     * 医助-获取临观处方列表
     * @param activityDTO
     * @return
     */
    PageResult<ActivityInfoBO> getActivityPage(ActivityInfoDTO activityDTO);

    /**
     * 根据处方笺编号查询处方活动相关信息
     *
     * @param serialNumber
     * @return
     */
    PresActivityInfoBO getPresActivityInfoBySerialNumber(String serialNumber);

    /**
     * 根据处方笺编号查询
     *
     * @param serialNumber
     * @return
     */
    ActivityRecord getActivityBySerialNumber(String serialNumber);

    /**
     * 医助-获取活动详情
     * @param id
     * @return
     */
    ActivityVO getActivityById(Long id);

    /**
     * 更新随访计划id
     *
     * @param serialNumber
     * @param daPlanId
     * @return
     */
    boolean updateActivityDaPlanId(String serialNumber, Long daPlanId);

    /**
     * 根据处方笺获取活动信息  package包
     *
     * @param serialNumber
     * @return
     */
    ActivityRecordBO getActivityRecordInfo(String serialNumber);

    /**
     * 根据处方笺获取活动信息  可能不是不是临观活动
     */
    ActivityRecord getActivityRecordFromAll(String serialNumber);

    /**
     * 获取1小时内线下处方是否开具
     * @param doctorId
     * @return
     */
    boolean getRecomOfflineFlag(Long doctorId,Long patientId, String times);

    /**
     * 获取有效组的临观活动记录
     */
    ActivityRecord getActivityRecordWithValidGroup(Long recommendId);

    /**
     * 获取有效组的临观活动记录
     */
    ActivityRecord getActivityRecordWithValidGroupBySerialNum(String serialNumber);

    /**
     * 根据备案机构id获取临观活动列表
     * @return
     */
    List<ActivityRecordBaseInfoVO> getActivityRecordList(Integer agencyId, String activityDiagnosisIds);

    /**
     * 获取临观历史活动信息
     * @return
     */
    ActivityRecordBaseInfoVO getActivityHistoryRecordById(Long activityTemplateId);

    /**
     * 根据医生id获取临观活动列表
     * @return
     */
    List<ActivityRecordBaseInfoVO> getActivityRecordListByDoctorId(Long doctorId, Boolean historyFlag, String activityDiagnosisIds);

    /**
     * 根据处方id集合获取临观活动信息
     * @param recomIdSet
     * @return
     */
    Map<Long, ActivityRecordBaseInfoVO> getActivityRecordMapByRecomIdSet(Set<Long> recomIdSet);

    /**
     * @title 复诊预约优化二期
     * @description 根据处方id获取临观活动信息
     * @author liping
     * @create 2023/9/10
     * @version 1.0
     * @param[1] recomId
     * @return ActivityRecordBaseInfoVO
     */
    RecomAndActivityDTO getActivityRecordByRecomId(Long recomId);

    /**
     * 临观活动组详情
     * @param activityId
     * @param doctorId
     * @return
     */
    ActivityGroupDetailVO getActivityGroupDetail(Long activityId, Long doctorId);

    /**
     * 筛选出有正在进行中随访计划的患者
     * @param activityId
     * @param ucDoctorId
     * @param ucPatientIdList
     * @return
     */
    List<Long> getPatientsActivityFollowUp(Long activityId, Long ucDoctorId, List<Long> ucPatientIdList);

    /**
     * 根据临观活动id查询组名称
     * @param activityId
     * @return
     */
    String getActivityGroupNameById(Long activityId);

    /**
     * 根据临观活动id集合批量查询组名称
     * @param activityIdList
     * @return
     */
    List<ActivityRecordBaseInfoVO> getActivityGroupNameListByIdList(List<Long> activityIdList);

    /**
     * 查询患者临观组关联处方
     * @param activityId
     * @param patientId
     * @param doctorId
     * @return
     */
    String getPatientJoinActGroupRelavantRecom(Long activityId, Long patientId, Long doctorId);

    /**
     * 查询患者临观组关联处方集合
     * @param activityId
     * @param patientIdList
     * @param doctorId
     * @return
     */
    List<PatientActGroupRelavantRecomInfoVO> getPatientActGroupRelavantRecomList(Long activityId, List<Long> patientIdList, Long doctorId);

    /**
     * 医生端临观随访一级菜单
     * @param dto
     * @return
     */
    PageResult<ActivityTemplateListVO> activityTemplateList(ActivityTemplateListDTO dto);

    /**
     * 根据处方笺编号批量获取参与的活动信息
     *
     * @param serialNumbers
     * @return
     */
    List<ActivityTemplateInfoVO> getActivityTemplateInfo(List<String> serialNumbers);

    /**
     * @title 复诊预约优化二期
     * @description 临观活动详情（不包含患者列表）
     * @author liping
     * @create 2023/9/10
     * @version 1.0
     * @param[1] activityId
     * @return ActivityRecordBaseInfoVO
     */
    ActivityRecordBaseInfoVO getActivityGroupDetailById(Long activityId);

}