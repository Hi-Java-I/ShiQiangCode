package com.drstrong.health.im.controller;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.domain.vo.GroupInfoVO;
import com.drstrong.health.im.domain.vo.WaitForReplyInfoVO;
import com.drstrong.health.im.service.IGroupService;
import com.drstrong.health.im.util.EmUtils;
import com.drstrong.health.imapi.domain.dto.GroupInfoDTO;
import com.drstrong.health.imapi.domain.dto.SessionSnapshotsDTO;
import com.drstrong.health.imapi.domain.vo.AllGroupMemberVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.drstrong.health.imapi.domain.vo.GroupVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @description: 对客户端和前端提供服务
 * @author: xushaohua
 * @date: 2021-8-10
 */
@Api(tags = "群组设置")
@RequestMapping("/im/group")
@RestController
public class ImGroupController {

    @Autowired
    private IGroupService groupService;

    /**
     * 上传会话快照记录
     *
     * @param groupInfoDTO
     * @return
     */
    @PostMapping("/uploadSessionSnapshot")
    @ApiOperation(value = "上传会话快照记录", httpMethod = "GET")
    public CommonResponse<String> uploadSessionSnapshot(@RequestBody @Valid SessionSnapshotsDTO groupInfoDTO) {

        return groupService.uploadSessionSnapshot(groupInfoDTO, UserUtil.getUserId());
    }

    /**
     * 获取群组基本信息  医生和销售专用  已废弃
     *
     * @param groupInfoDTO
     * @return
     */
    @PostMapping("/infosNew")
    @ApiOperation(value = "新首页会话列表", httpMethod = "POST")
    public CommonResponse<List<GroupInfoVO>> getGroupInfosNew(@RequestBody GroupInfoDTO groupInfoDTO) {

        return groupService.getGroupInfosNew(groupInfoDTO, UserUtil.getUserId());
    }

    /**
     * 【新版本医生端】获取群组基本信息
     *  放开医生团队类型后，解决客户端版本不兼容问题，使用新接口
     *  目前是医生端和销售端用
     *
     * @param groupInfoDTO
     * @return
     */
    @PostMapping("/infosNewForDoctor")
    @ApiOperation(value = "医生端新首页会话列表", httpMethod = "POST")
    public CommonResponse<List<GroupInfoVO>> getGroupInfosNewForDoctor(@RequestBody GroupInfoDTO groupInfoDTO) {
        return groupService.getGroupInfosNewForDoctor(groupInfoDTO, UserUtil.getUserId(), UserUtil.getIdentityType());
    }

    @PostMapping("/waitForReplyList")
    @ApiOperation(value = "医生工作台待回复列表", httpMethod = "POST")
    public CommonResponse<List<WaitForReplyInfoVO>> getWaitForReplyList(@RequestBody GroupInfoDTO groupInfoDTO) {
        return groupService.getWaitForReplyList(groupInfoDTO, UserUtil.getUserId());
    }

    /**
     * 获取群组基本信息
     * 目前是患者端专用
     *
     * @param groupIds
     * @return
     */
    @RequestMapping("/infos")
    @ApiOperation(value = "首页会话列表", httpMethod = "POST")
    @ApiImplicitParam(name = "groupIds", value = "群聊ids", required = true, dataType = "list<string>", paramType =
            "query")
    public CommonResponse<List<GroupInfoVO>> getGroupInfos(@RequestParam(value = "groupIds", required = false) List<String> groupIds,
                                                           @RequestBody(required = false) GroupInfoDTO dto) {

        return groupService.getGroupInfos(groupIds, dto, UserUtil.getUserId());
    }

    /**
     * 获取参与的所有群组
     *
     * @return
     */
    @GetMapping("/list")
    @ApiOperation(value = "用户加入的群列表", httpMethod = "GET")
    public CommonResponse<List<String>> getGroupList() {
        UserTypeEnum type = EmUtils.getUserTypeByRoleType(UserUtil.getRole());
        return groupService.getGroupList(UserUtil.getUserId(), type);
    }

    /**
     * 获取医患群聊id
     *
     * @param doctorId
     * @param patientId
     * @return
     */
    @GetMapping("/get-group-id")
    @ApiOperation(value = "根据群主和患者id查询群聊id", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "群主id,即医生用户中心id", required = true, dataType = "long", paramType = "body"),
            @ApiImplicitParam(name = "patientId", value = "患者用户中心id", required = true, dataType = "long", paramType = "body")})
    public CommonResponse<String> getGroupIdByOwnerAndPatientId(@RequestParam("doctorId") Long doctorId,
                                                                @RequestParam("patientId") Long patientId) {
        return groupService.getGroupIdByOwnerAndPatientId(doctorId, patientId);
    }

    /**
     * 获取群成员信息
     * @param groupId
     * @return
     */
    @GetMapping("/getGroupMembers")
    @ApiOperation(value = "获取群成员信息", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "query")})
    public CommonResponse<GroupMemberVO> getGroupMembers(@RequestParam("groupId") String groupId) {
        return groupService.getGroupMembers(groupId);
    }

    /**
     * 获取所有群成员信息list
     * @param groupId
     * @return
     */
    @GetMapping("/getAllGroupMembers")
    @ApiOperation(value = "获取所有群成员信息list", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "query")})
    public CommonResponse<AllGroupMemberVO> getAllGroupMembers(@RequestParam("groupId") String groupId) {
        return groupService.getAllGroupMembers(groupId);
    }


    @GetMapping("/getGroupIdsByDoctorAndPatientIds")
    @ApiOperation(value = "根据患者id和医生id查询三方，患者私聊，导诊群", httpMethod = "GET")
    public CommonResponse<List<GroupVO>> getGroupIdsByDoctorAndPatientIds(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        return groupService.getGroupIdsByDoctorAndPatientIds(ucDoctorId, ucPatientId);
    }
}
