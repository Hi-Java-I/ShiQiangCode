/**
 *
 */
package com.naiterui.ehp.bs.doctor.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.DoctorTeamMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.DoctorTeamMemberVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IBsUserInfoDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientRemarkVo;
import com.naiterui.ehp.bs.doctor.vo.PatientUserGroupVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Description 医生分组控制层
 */
@Api(tags = "patientGroup")
@RequestMapping("patientGroup")
@Controller
@Slf4j
public class PatientGroupController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientGroupController.class);

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IDoctorService doctorService;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private IPatientGroupV2Service patientGroupV2Service;

    @Autowired
    private IBsUserInfoDao bsUserInfoDao;

    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;

    @Autowired
    private IDrTeamService drTeamService;

    @Autowired
    private IPatientGroupService patientGroupService;

    /**
     * 获取群成员信息
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/patient-remarks")
    @ResponseBody
    @ApiOperation(value = "获取医生的所有患者备注", httpMethod = "GET")
    @ApiImplicitParam(name = "ucDoctorId", value = "医生新id", required = true, dataType = "long", paramType = "query")
    public CommonResponse<List<PatientRemarkVo>> getDoctorPatientRemarks(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId) {
        if (ucDoctorId == null) {
            LOGGER.error("ucDoctorId 不能为空");
            CommonResponse response = new CommonResponse();
            response.setCode(Integer.valueOf(ResultStatus.SESSION_INVALID.getCode()));
            response.setMsg("账号失效，请重新登录");
            return response;
        }
        // 获取到医生的老id
        Doctor doctor = doctorService.getDoctorByUcId(ucDoctorId);
        // 根据老id查询备注列表
        Map<Long, DrPatientRemarkname> remarkInfoMap = drPatientRemarkNameService.getRemarkInfo2Map(doctor.getId());
        List<Patient> patients = patientService.getPatientByIds(remarkInfoMap.keySet());
        Map<Long, Long> map = patients.stream().collect(Collectors.toMap(Patient::getId, x -> Optional.of(x).map(Patient::getUcUserId).orElse(0L)));
        log.info(String.format("医生的老id:%s, 患者备注map:%s", doctor.getId(), remarkInfoMap));
        log.info(String.format("备注患者信息:%s", patients));
        log.info(String.format("备注患者信息map:%s", map));
        List<PatientRemarkVo> vos = new ArrayList<>();
        for (DrPatientRemarkname remarkname : remarkInfoMap.values()) {
            if (!StringUtils.isEmpty(remarkname.getRemarkName())) {
                PatientRemarkVo vo = new PatientRemarkVo();
                vo.setId(remarkname.getPatientId());
                if (map.get(remarkname.getPatientId()) != null) {
                    vo.setUcId("p" + map.get(remarkname.getPatientId()));
                }
                // 替换新id
                vo.setRemarkName(remarkname.getRemarkName());
                vos.add(vo);
            }
        }
        log.info(String.format("处理结果患者信息:%s", vos));
        return CommonResponse.success(vos);
    }

    /**
     * 获取群成员信息  医患群
     *
     * @param groupId
     * @return
     */
    @GetMapping("/members/info")
    @ResponseBody
    @ApiOperation(value = "获取群成员包括群主的基本信息", httpMethod = "GET")
    @ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "query")
    public CommonResponse<GroupMemberVO> getGroupMembersInfo(@RequestParam("groupId") String groupId) {
        return patientGroupService.getGroupMembersInfo(groupId);
    }

    /**
     * 获取群成员信息  医生团队
     *
     * @param groupId
     * @return
     */
    @GetMapping("/members/doctorTeamInfo")
    @ResponseBody
    @ApiOperation(value = "获取群成员包括群主的基本信息： 医生团队", httpMethod = "GET")
    @ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "query")
    public CommonResponse<DoctorTeamMemberVO> getDoctorTeamGroupMembersInfo(@RequestParam("groupId") String groupId
            , @RequestParam("ucUserId") Long ucUserId, @RequestParam("identityType") Integer identityType) {
        ucUserId = UserUtil.getUserId();
        identityType = UserUtil.getIdentityType();
        LOGGER.info("获取医生团队群成员基本信息：groupId={}, ucUserId={}, identityType={}", groupId, ucUserId, identityType);
        CommonResponse<DoctorTeamMemberVO> response = imServiceApi.getDoctorTeamGroupMembersInfo(groupId, ucUserId, identityType);
        DoctorTeamMemberVO vo = response.getData();
        if (response.isSuccess()) {
            // 补充团队消息
            DrTeam team = drTeamService.getOne(Wrappers.<DrTeam>lambdaQuery()
                    .eq(DrTeam::getGroupId, vo.getGroupId()).select(DrTeam::getId, DrTeam::getTeamLeaderId));
            if (team != null) {
                vo.setTeamId(team.getId());
                vo.setTeamLeaderId(team.getTeamLeaderId());
                vo.setHeadImage(team.getHeadImage());
            }
            // 补充医生助理信息
            List<DoctorTeamMemberInfoVO> memberInfos = vo.getMemberInfos();
            List<DoctorTeamMemberInfoVO> assistant = memberInfos.stream()
                    .filter(i -> i.getIdentityType() == GroupMemberContant.ASSISTANT).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(assistant)) {
                DoctorTeamMemberInfoVO assistantInfo = assistant.get(0);
                if (assistantInfo != null && assistantInfo.getUserId() != null) {
                    BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(Long.valueOf(assistantInfo.getUserId().substring(1)));
                    assistantInfo.setBusinessId(bsUserInfo.getId());
                }
            }
            // 查询老id
            List<DoctorTeamMemberInfoVO> members = memberInfos.stream()
                    .filter(i -> i.getIdentityType() == GroupMemberContant.DOCTOR).collect(Collectors.toList());
            List<Long> ucDoctorIds = members.stream().map(i-> Long.parseLong(i.getUserId())).collect(Collectors.toList());
            List<Doctor> doctors = doctorService.getDoctorByUcIds(ucDoctorIds);
            Map<String, Long> ucUserIdToIdMap = doctors.stream().collect(Collectors.toMap(i->i.getUcUserId().toString(), Doctor::getId));
            if (!CollectionUtils.isEmpty(ucUserIdToIdMap)) {
                // 补充群主老id
                DoctorTeamMemberInfoVO ownerInfo = vo.getOwnerInfo();
                ownerInfo.setBusinessId(ucUserIdToIdMap.get(ownerInfo.getUserId()));
                // 补充群成员老id
                for (DoctorTeamMemberInfoVO member : members) {
                    member.setBusinessId(ucUserIdToIdMap.get(member.getUserId()));
                }
            }
        }
        return CommonResponse.success(vo);
    }

    /**
     * <获取分组列表>
     * @param doctorId
     * @return String <分组列表>
     * @Throws 异常信息
     * @History 2015-6-20 上午11:59:15 by guoyongxiang
     */
    @RequestMapping("list")
    @ResponseBody
    public ResponseVO<List<PatientGroupVo>> list(Long doctorId) {
        List<PatientGroupVo> vo = this.patientGroupV2Service.findPatientGroupByDoctorId(doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    /**
     * <患者分组新增>
     * <详细描述>
     * @param doctorId
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午4:55:57 by chenlin change by linhf 2016-07-01 V2.5.0 添加校验参数长度
     */
//    @RequestMapping("add")
//    @ResponseBody
//    public ResponseVO<Void> addGroup(Long doctorId, String name) throws BusinessException {
//
//        LOGGER.info(" patientGroup add INFO : doctorId={}, name={}", doctorId, StringUtil.encodeUnicode(name));
//        // 2.2.0 分组名称逻辑变更：不能为空
//        name = GroupUtil.handleName(name);
//        if (StringUtils.isBlank(name)) {
//            LOGGER.info(" patientGroup add ERROR ; illegal name : doctorId {}, name {}", doctorId, name);
//            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
//        }
//
//        // V2.5.0 统一校验长度
//        GroupUtil.checkGroupNameLength(name);
//
//        // 2.3 分组名称判断输入格式
//        GroupUtil.checkGroupNameFormat(name);
//
//        if (this.patientGroupV2Service.findExsitGroupName(doctorId, name, null)) {
//            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_EXSIT);
//        }
//
//        this.patientGroupV2Service.saveGroup(doctorId, name);
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
//    }

    /**
     * <患者分组修改>
     * <详细描述>
     * @param id
     * @param name
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     */
//    @RequestMapping("modify")
//    @ResponseBody
//    public ResponseVO<Void> modifyGroup(Long doctorId, Long id, String name) throws BusinessException {
//        LOGGER.info("修改分组名：doctorId={}, id={}, name={}", doctorId, id, name);
//        // 2.2.0 分组名称逻辑变更：不能为空
//        name = GroupUtil.handleName(name);
//        if (StringUtils.isBlank(name)) {
//            LOGGER.info(" patientGroup modify ERROR ; illegal name : doctorId {},name {}", doctorId, name);
//            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
//        }
//
//        // V2.5.0 统一校验长度
//        GroupUtil.checkGroupNameLength(name);
//
//        // 2.3 分组名称判断输入格式
//        GroupUtil.checkGroupNameFormat(name);
//
//        this.patientGroupV2Service.updateGroup(doctorId, id, name);
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
//    }

    /**
     * <患者分组删除>
     * <详细描述>
     * @return String <返回值描述>
     * @throws
     *         @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     */
//    @RequestMapping("remove")
//    @ResponseBody
//    public ResponseVO<Void> removeGroup(Long doctorId, String ids) {
//        if (ids != null) {
//            String[] idArr = ids.split(",");
//            for (String id : idArr) {
//                this.patientGroupV2Service.deleteGroup(Long.valueOf(id));
//            }
//        }
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
//    }

    /**
     * 获取分组中的患者信息
     * <详细描述>
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     */
    @RequestMapping("listUser")
    @ResponseBody
    public ResponseVO<List<PatientUserGroupVo>> listUserGroup(Long doctorId, Long groupId) throws Exception {
        List<PatientUserGroupVo> vo = this.patientGroupV2Service.findListUserGroup(groupId, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    /**
     * <向分组中添加患者>
     * <详细描述>
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     */
//    @RequestMapping("addUser")
//    @ResponseBody
//    public ResponseVO<Void> addUser2Group(Long doctorId, Long groupId, String patientIds) throws BusinessException {
//        this.patientGroupV2Service.saveUser2Group(groupId, patientIds);
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
//    }

    /**
     * <从分组中删除患者>
     * <详细描述>
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     */
//    @RequestMapping("removeUser")
//    @ResponseBody
//    public ResponseVO<Void> removeUser2Group(Long doctorId, Long groupId, String patientIds) throws BusinessException {
//        this.patientGroupV2Service.deleteUser2Group(groupId, patientIds);
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
//    }

    /**
     * 获取医生所有分组
     * @Description 获取医生所有分组，勾选出患者所在分组
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     * @History 2017年6月9日 by wangchuan
     */
    @ApiOperation(value = "获取医生所有分组", notes = "获取医生所有分组。注意：groupCount字段在本接口中忽略！", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/list/all")
    @ResponseBody
    public ResponseVO<List<PatientGroupVo>> getGroupList(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("获取医生所有分组，doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null) {
            LOGGER.info("获取医生所有分组，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 医生所有的分组，标记出患者所在的分组
        List<PatientGroupVo> groupList = this.patientGroupV2Service.getGroupListByDoctor(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, groupList);
    }

    /**
     * 添加或者移除患者
     * @Description
     * @param doctorId 医生ID
     * @param patientId 患者ID
     * @param groupIds 分组id字符串，逗号分隔
     * @return
     * @throws BusinessException
     * @History 2017年6月9日 by wangchuan
     */
//    @ApiOperation(value = "从分组中添加或者移除患者", notes = "从分组中添加或者移除患者", httpMethod = "POST")
//    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
//            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"), @ApiImplicitParam(
//            name = "groupIds", value = "患者所在分组ID串，逗号分隔。需要从全部分组中移除时，传空串''", required = true, dataType = "String", paramType = "query")
//    })
//    @RequestMapping("/modify/patient")
//    @ResponseBody
//    public ResponseVO<Void> modifyFromGroup(Long doctorId, Long patientId, String groupIds) throws BusinessException {
//        LOGGER.info("从分组中添加或者移除患者，doctorId={}, patientId={}, groupIds={}", doctorId, patientId, groupIds);
//        if (doctorId == null || patientId == null || groupIds == null) {
//            LOGGER.info("从分组中添加或者移除患者，医生id、患者id或组id串为空");
//            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
//        }
//
//        // 添加或移除操作
//        this.patientGroupV2Service.updatePatientIncluded(doctorId, patientId, groupIds);
//
//        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
//    }
}