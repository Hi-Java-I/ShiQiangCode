package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.activityGroup.ActivityGroupPatientDetailVO;
import com.naiterui.ehp.bp.domain.activity.GroupPatientVO;
import com.naiterui.ehp.bp.domain.group.DoctorListVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.IAssistantOperateGroupService;
import com.naiterui.ehp.bs.doctor.service.IPatientGroupV2Service;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.service.group.GroupFactory;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import com.naiterui.ehp.bs.doctor.vo.usercenter.PatientGroupUserDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.naiterui.ehp.bp.domain.activity.request.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liping
 * @since 2023/3/28
 */
@Slf4j
@RestController
@RequestMapping("/inner/activity/group")
@Validated
public class InnerActivityGroupController {

    @Resource
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    @Autowired
    private IPatientGroupV2Service patientGroupV2Service;

    @Autowired
    private IAssistantOperateGroupService assistantOperateGroupService;

    @Autowired
    private GroupFactory groupFactory;

    @PostMapping(value = "/singleInvalidGroup")
    public ResponseVO<Void> singleInvalidGroup(@RequestBody SingleInvalidGroupRequest request) {
        activityGroupPatientDetailService.singleInvalidGroup(request);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    /**
     * 4.1 入组逻辑，4.2上线后可删除
     *
     * @param request
     */
    @PostMapping(value = "/singleJoinGroup")
    public ResponseVO<Void> singleJoinGroup(@RequestBody SingleJoinGroupRequest request) {
        activityGroupPatientDetailService.singleJoinGroup(request);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @PostMapping(value = "/maintainGroupSerialNumber")
    public ResponseVO<Void> maintainGroupSerialNumber(@RequestBody SingleJoinGroupRequest request) {
        activityGroupPatientDetailService.maintainGroupSerialNumber(request);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @PostMapping(value = "/uploadMedicalRecordMaintainGroupSerialNumber")
    public ResponseVO<Void> uploadMedicalRecordMaintainGroupSerialNumber(@RequestParam("serialNumber") String serialNumber, @RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) {
        activityGroupPatientDetailService.uploadMedicalRecordMaintainGroupSerialNumber(serialNumber, doctorId, patientId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @PostMapping(value = "/singleExitGroup")
    public ResponseVO<Void> singleExitGroup(@RequestBody SingleExitGroupRequest request) {
        activityGroupPatientDetailService.singleExitGroup(request);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @PostMapping(value = "/batchExitGroupByGroupId")
    public ResponseVO<Void> batchExitGroupByGroupId(@RequestBody BatchExitGroupRequest request) {
        activityGroupPatientDetailService.batchExitGroupAndGenerateRemindByGroupId(request);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    @PostMapping(value = "/queryBySerialNumber")
    public ResponseVO<ActivityGroupPatientDetailVO> queryBySerialNumber(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, activityGroupPatientDetailService.queryBySerialNumber(serialNumber));
    }

    @PostMapping(value = "/queryAllBySerialNumber")
    public ResponseVO<List<ActivityGroupPatientDetailVO>> queryAllBySerialNumber(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, activityGroupPatientDetailService.queryAllBySerialNumber(serialNumber));
    }

    @PostMapping(value = "/handleExpiredExitGroup")
    public ResponseVO<Void> handleExpiredExitGroup(@RequestBody HandleExpiredExitGroupRequest handleExpiredExitGroupRequest) {
        activityGroupPatientDetailService.handleExpiredExitGroup(handleExpiredExitGroupRequest);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

//    @PostMapping(value = "/batchExitGroupByPatientIds")
//    public ResponseVO<Void> batchExitGroupByPatientIds(@RequestBody BatchExitGroupRequest request) {
//        return activityGroupPatientDetailService.batchExitGroupByPatientIds(request);
//    }
//
//    @PostMapping(value = "/batchJoinGroupByPatientIds")
//    public ResponseVO<Void> batchJoinGroupByPatientIds(@RequestBody BatchJoinGroupRequest request) {
//        return activityGroupPatientDetailService.batchJoinGroupByPatientIds(request);
//    }

    @PostMapping(value = "/queryGroupListByActivityIdAndDoctorId")
    public ResponseVO<List<GroupPatientVO>> queryGroupListByActivityIdAndDoctorId(@RequestParam("activityId") Long activityId, @RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, activityGroupPatientDetailService.queryGroupListByActivityIdAndDoctorId(activityId, doctorId));
    }

//    @PostMapping(value = "/operateSinglePatientJoinGroup")
//    public ResponseVO<Void> operateSinglePatientJoinGroup(@RequestBody SinglePatientJoinGroupRequest request) {
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityGroupPatientDetailService.operateSinglePatientJoinGroup(request), null);
//    }

//    @PostMapping(value = "/operateSinglePatientExitGroup")
//    public ResponseVO<Void> operateSinglePatientExitGroup(@RequestBody SinglePatientExitGroupRequest request) {
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, activityGroupPatientDetailService.operateSinglePatientExitGroup(request), null);
//    }

    @PostMapping(value = "/checkCanInGroupByPatientId")
    public ResponseVO<Boolean> checkCanInGroupByPatientId(@RequestParam("patientId") Long patientId) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, activityGroupPatientDetailService.checkCanInGroupByPatientId(patientId));
    }

    @PostMapping(value = "/queryGroupIdListByDoctorId")
    public ResponseVO<List<Long>> queryGroupIdListByDoctorId(@RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, activityGroupPatientDetailService.queryGroupIdListByDoctorId(doctorId));
    }

    //-------------------------------------全病程4.2，以下接口给销售端调用-------------------------------------
    @PostMapping(value = "/getAllGroupListByPatient")
    public List<PatientGroupVo> getAllGroupListByPatient(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) {
        return patientGroupV2Service.getAllGroupListByPatient(doctorId, patientId);
    }

    @PostMapping(value = "/getAllDoctorAndGroup")
    public List<DoctorListVO> getAllDoctorAndGroup(@RequestParam("doctorIdList") List<Long> doctorIdList) {
        return assistantOperateGroupService.getAllDoctorAndGroup(doctorIdList);
    }

    @PostMapping(value = "/getAllGroupByDoctorId")
    public DoctorListVO getAllGroupByDoctorId(@RequestParam("doctorId") Long doctorId) {
        return assistantOperateGroupService.getAllGroupByDoctorId(doctorId);
    }

    @PostMapping(value = "/getDoctorAllGroup")
    public List<PatientGroupVo> getDoctorAllGroup(@RequestParam("doctorId") Long doctorId, @RequestParam("patientId") Long patientId) {
        return assistantOperateGroupService.getDoctorAllGroup(doctorId, patientId);
    }

    @PostMapping(value = "/getGroupPatientList")
    public PatientGroupUserDetailVO getGroupPatientList(@RequestParam("doctorId") Long doctorId, @RequestParam("groupId") Long groupId, @RequestParam("systemGroupFlag") Boolean systemGroupFlag) {
        return assistantOperateGroupService.getGroupPatientList(doctorId, groupId, systemGroupFlag);
    }

    @PostMapping("/listAllGroup")
    public List<PatientGroupVo> listAllGroup(@RequestParam("doctorId") Long doctorId) {
        return assistantOperateGroupService.listAllGroup(doctorId);
    }

    //todo 4.3 重构
    @PostMapping("/addGroup")
    public void addGroup(@RequestParam("operType") Integer operType, @RequestParam("doctorId") Long doctorId, @RequestParam("groupName") String groupName) {
        assistantOperateGroupService.addGroup(operType, doctorId, groupName);
        log.info("{}操作医生id为：{}，新增常规分组：{}", OperateTypeEnum.getValueByCode(operType), doctorId, groupName);
//        groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).addCommonGroup(doctorId, groupName);
    }

    //todo 4.3 重构
    @PostMapping("/updateGroup")
    public void updateGroup(@RequestParam("operType") Integer operType, @RequestParam("doctorId") Long doctorId, @RequestParam("groupId") Long groupId, @RequestParam("groupName") String groupName) {
        assistantOperateGroupService.updateGroup(operType, doctorId, groupId, groupName);
        log.info("{}操作医生id为：{}，修改id为：{}的常规分组，命名为：{}", OperateTypeEnum.getValueByCode(operType), doctorId, groupId, groupName);
//        groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).modifyCommonGroup(doctorId, groupId, groupName);
    }

    //todo 4.3 重构
    @PostMapping("/removeGroup")
    public void removeGroup(@RequestParam("operType") Integer operType, @RequestParam("doctorId") Long doctorId, @RequestParam("ids") String ids) {
        assistantOperateGroupService.removeGroup(operType, doctorId, ids);
        log.info("{}操作医生id为：{}，移除id为{}的常规分组", OperateTypeEnum.getValueByCode(operType), doctorId, ids);
//        if (ids != null) {
//            String[] idArr = ids.split(",");
//            for (String id : idArr) {
//                groupFactory.getGroupServiceByAccountType(GroupUtil.getAccountTypeByOperateType(operType)).removeCommonGroup(Long.valueOf(id));
//            }
//        }
    }

    @PostMapping("/inGroup")
    public List<PatientVo> inGroup(@RequestParam("doctorId") Long doctorId, @RequestParam("groupId") Long groupId) {
        return assistantOperateGroupService.inGroup(doctorId, groupId);
    }

    @PostMapping("/inSelectGroupUcPatientIdList")
    public List<Long> inSelectGroupUcPatientIdList(@RequestBody QueryGroupPatientListRequest request) {
        return assistantOperateGroupService.inSelectGroupUcPatientIdList(request);
    }

    @PostMapping("/addUser")
    public ResponseVO<Void> addUser(@RequestParam("doctorId") Long doctorId,
                                    @RequestParam("groupId") Long groupId,
                                    @RequestParam("ucUserId") Long ucUserId,
                                    @RequestParam("operType") Integer operType,
                                    @RequestParam("patientIds") String patientIds,
                                    @RequestParam("systemGroupFlag") Boolean systemGroupFlag) {
        return assistantOperateGroupService.addUser(doctorId, groupId, ucUserId, operType, patientIds, systemGroupFlag);
    }

    @PostMapping("/removeUser")
    public ResponseVO<Void> removeUser(@RequestParam("doctorId") Long doctorId,
                                       @RequestParam("groupId") Long groupId,
                                       @RequestParam("ucUserId") Long ucUserId,
                                       @RequestParam("operType") Integer operType,
                                       @RequestParam("patientIds") String patientIds,
                                       @RequestParam("systemGroupFlag") Boolean systemGroupFlag) {
        return assistantOperateGroupService.removeUser(doctorId, groupId, ucUserId, operType, patientIds, systemGroupFlag);
    }

    @PostMapping("/inGroupPatientIdList")
    public List<Long> inGroupPatientIdList(@RequestParam("doctorId") Long doctorId,
                                           @RequestParam("groupId") Long groupId,
                                           @RequestParam("systemGroupFlag") Boolean systemGroupFlag) {
        return assistantOperateGroupService.inGroupPatientIdList(doctorId, groupId, systemGroupFlag);
    }

    //todo 4.3 重构
    @PostMapping("/doctorModifyPatientGroup")
    public ResponseVO<Void> doctorModifyPatientGroup(@RequestParam("doctorId") Long doctorId,
                                                     @RequestParam("patientId") Long patientId,
                                                     @RequestParam("ucUserId") Long ucUserId,
                                                     @RequestParam("operType") Integer operType,
                                                     @RequestParam("groupIds") String groupIds,
                                                     @RequestParam("activityGroupId") Long activityGroupId) {
        return assistantOperateGroupService.doctorModifyPatientGroup(doctorId, patientId, ucUserId, operType, groupIds, activityGroupId);
//        return groupFactory.getGroupServiceByAccountType(AccountTypeEnum.DOCTOR.getValue()).singlePatientModifyGroup(operType, ucUserId, doctorId, patientId, groupIds, activityGroupId);
    }


    @PostMapping(value = "/operateSinglePatientChangeGroup")
    public ResponseVO<Void> operateSinglePatientChangeGroup(@RequestBody SinglePatientChangeGroupRequest request) {
        return activityGroupPatientDetailService.operateSinglePatientChangeGroup(request);
    }

    //-------------------------------------全病程4.2，以上接口给销售端调用-------------------------------------

    @PostMapping(value = "/checkPatientRepeatJoinActivityGroup")
    public ResponseVO<Boolean> checkPatientRepeatJoinActivityGroup(@RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(activityGroupPatientDetailService.checkPatientRepeatJoinActivityGroup(ucPatientId));
    }

    /**
     * 根据医生 id 和用户 id,获取所属的临观组名称
     * <p/> 提供给医院线调用,返回值如果为空,说明没有临观组
     *
     * @author liuqiuyi
     * @date 2024/6/18 10:47
     */
    @GetMapping(value = "/by-doctorId-patientId")
    public Result<String> queryActivityGroupById(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        String activityGroupName = activityGroupPatientDetailService.getGroupNameByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        return Result.success(activityGroupName, "");
    }
}
