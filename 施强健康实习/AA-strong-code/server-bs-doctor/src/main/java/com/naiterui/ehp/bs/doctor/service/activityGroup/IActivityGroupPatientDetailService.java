package com.naiterui.ehp.bs.doctor.service.activityGroup;

import com.drstrong.health.common.vo.activityGroup.ActivityGroupPatientDetailVO;
import com.naiterui.ehp.bp.domain.activity.ActivityGroupPatientDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bp.domain.activity.GroupPatientVO;
import com.naiterui.ehp.bp.domain.activity.request.*;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityGroupCountDTO;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityPatientGroupDTO;

import java.util.List;

/**
 * <p>
 * 临观分组详情表 服务类
 * </p>
 *
 * @author liping
 * @since 2023-03-28
 */
public interface IActivityGroupPatientDetailService extends IService<ActivityGroupPatientDetail> {

    /**
     * 全病程4.1组状态失效
     * @param request
     */
    void singleInvalidGroup(SingleInvalidGroupRequest request);

    /**
     * 全病程4.1单个患者购买临观处方入组
     * @param request
     */
    void singleJoinGroup(SingleJoinGroupRequest request);

    /**
     * 全病程4.1单个患者发起售后退组，4.2保留
     * @param request
     */
    void singleExitGroup(SingleExitGroupRequest request);

    /**
     * 活动到期/手动下架退出临观组，并且将提醒信息存入表中
     * @param request
     */
    void batchExitGroupAndGenerateRemindByGroupId(BatchExitGroupRequest request);

    ActivityGroupPatientDetailVO queryBySerialNumber(String serialNumber);

    List<ActivityGroupPatientDetailVO> queryAllBySerialNumber(String serialNumber);

    void handleExpiredExitGroup(HandleExpiredExitGroupRequest handleExpiredExitGroupRequest);

    /**
     * 患者批量退组
     * todo 4.3 重构，暂时放开
     * @param request
     */
    ResponseVO<Void> batchExitGroupByPatientIds(BatchExitGroupRequest request);

    /**
     * 患者批量入组
     * todo 4.3 重构，暂时放开
     * @param request
     */
    ResponseVO<Void> batchJoinGroupByPatientIds(BatchJoinGroupRequest request);

    /**
     * 根据临观活动id和患者id查询组内患者信息
     * @param activityId
     * @param doctorId
     * @return
     */
    List<GroupPatientVO> queryGroupListByActivityIdAndDoctorId(Long activityId, Long doctorId);

    /**
     * 判断患者是否在组
     * @param doctorId
     * @param patientId
     * @return
     */
    Long checkPatientGroup(Long doctorId, Long patientId);

    /**
     * 根据医生患者id查询临观组名
     * @param doctorId
     * @param patientId
     * @return
     */
    String getGroupNameByUserId(Long doctorId, Long patientId);

    /**
     * 根据 医生 id 和患者 id 查询临观组名称
     * @author liuqiuyi
     * @date 2024/6/18 10:52
     */
    String getGroupNameByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId);

    /**
     * 从临观组中添加或者移除患者
     * todo 4.3 重构，暂时放开
     * @param operType
     * @param operUcUserId 医生操作传null，不从controller层获取医生信息
     * @param doctorId
     * @param patientId
     * @param activityGroupId
     * @return
     */
    ResponseVO<Void> checkAndOperateGroup(Integer operType, Long operUcUserId, Long doctorId, Long patientId, Long activityGroupId);

    /**
     * 单个患者加入临观组
     * @param request
     * @return
     */
    ResponseVO<Void> operateSinglePatientJoinGroup(SinglePatientJoinGroupRequest request);

    /**
     * 单个患者退出临观组
     * @param request
     * @return
     */
    ResponseVO<Void> operateSinglePatientExitGroup(SinglePatientExitGroupRequest request);

    /**
     * 单个患者更换临观组
     * @param request
     * @return
     */
    ResponseVO<Void> operateSinglePatientChangeGroup(SinglePatientChangeGroupRequest request);

    /**
     * 根据医生id查询组是否解散，是否提示
     * @param doctorId
     * @return
     */
    ResponseVO<Void> checkGroupIsDisband(Long doctorId);

    /**
     * 根据医生id查询是否有患者退组需要提示
     * @param doctorId
     * @return
     */
    ResponseVO<Void> checkPatientQuitGroupTip(Long doctorId);

    /**
     * 获取医生临观分组下的患者数
     * @param doctorId
     * @param patientIdList
     * @return
     */
    List<ActivityGroupCountDTO> getPatientCountInGroupByDoctorIdAndPatientIdList(Long doctorId, List<Long> patientIdList);

    /**
     * 获取医生临观分组患者
     * @param doctorId
     * @return
     */
    List<ActivityPatientGroupDTO> getPatientDtoInGroupByDoctorId(Long doctorId);

    /**
     * 获取医生历史临观分组患者
     * @param doctorId
     * @param activityTemplateId
     * @return
     */
    List<ActivityPatientGroupDTO> getPatientDtoInHistoryGroupByDoctorIdAndActivityTemplateId(Long doctorId, Long activityTemplateId);

    /**
     * 获取临观分组内所有患者ID列表
     * @return
     */
    List<Long> getPatientIdListInGroup();

    /**
     * 校验患者是否可以入组
     * @param patientId
     * @return
     */
    Boolean checkCanInGroupByPatientId(Long patientId);

    /**
     * 根据医生id查询临观组id
     * @param doctorId
     * @return
     */
    List<Long> queryGroupIdListByDoctorId(Long doctorId);

    /**
     * 维护患者临观组的处方信息
     * @param request
     */
    void maintainGroupSerialNumber(SingleJoinGroupRequest request);

    /**
     * 上传线下病历维护组内信息处方编号
     * @param serialNumber
     * @param doctorId
     * @param patientId
     */
    void uploadMedicalRecordMaintainGroupSerialNumber(String serialNumber, Long doctorId, Long patientId);

    /**
     * @title 复诊预约优化二期
     * @description 单个患者组操作接口
     * @author liping
     * @create 2023/9/11
     * @version 1.0
     * @param[1] request
     * @return ResponseVO<Void>
     */
    ResponseVO<Void> singlePatientGroupDeal(SinglePatientGroupDealRequest request);

    Boolean checkPatientRepeatJoinActivityGroup(Long ucPatientId);

    void patientAutoEnterGroup(PatientAutoEnterGroupReq patientAutoEnterGroupReq);

}
