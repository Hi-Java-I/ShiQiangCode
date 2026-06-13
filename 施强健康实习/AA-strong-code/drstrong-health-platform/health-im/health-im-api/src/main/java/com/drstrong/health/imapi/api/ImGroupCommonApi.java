package com.drstrong.health.imapi.api;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@FeignClient(name = ServiceNameConstants.HEALTH_IM, path = "/im/inner")
public interface ImGroupCommonApi {

    /**
     * 根据群id获取群基本信息
     *
     * @param groupId
     * @return {@link GroupBaseInfoVO}
     */
    @GetMapping("/group/common/get-base-info-by-id")
    GroupBaseInfoVO getGroupBaseInfoByGroupId(@RequestParam("groupId") String groupId);


    /**
     * 根据群主、群类型、groupBusinessId获取群信息
     *
     * @param owner           群主id
     * @param groupBusinessId 群业务id
     * @param groupType       群类型
     * @return {@link GroupBaseInfoVO}
     */
    @GetMapping("/group/common/get-base-info-by-business-info")
    GroupBaseInfoVO getGroupBaseInfoByBusinessInfo(@RequestParam("owner") Long owner,
                                                   @RequestParam("groupBusinessId") String groupBusinessId,
                                                   @RequestParam("groupType") Integer groupType);


    /**
     * 创建群
     *
     * @param commonCreateGroupDTO
     * @return {@link GroupBaseInfoVO}
     */
    @PostMapping("/group/common/create")
    GroupVO commonCreateGroup(@RequestBody @Valid CommonCreateGroupDTO commonCreateGroupDTO);


    /**
     * 查询成员是否在群中
     *
     * @param ucUserId 用户id
     * @param userType 用户类型
     * @param groupId  群id
     * @return {@link CommonResponse}<{@link Void}>
     */
    @GetMapping("/group/common/is-in-group")
    CommonResponse<Void> isInGroup(@RequestParam("ucUserId") Long ucUserId,
                                   @RequestParam("userType") Integer userType,
                                   @RequestParam("groupId") String groupId);


    /**
     * 获取患者所有类型群聊id
     * @param ucPatientIds
     * @return
     */
    @PostMapping("/group/getPatientGroupByUcPatientIds")
    CommonResponse<List<GroupBaseInfoVO>> getPatientGroupByUcPatientIds(@RequestBody Set<Long> ucPatientIds);


    /**
     * 更新群成员姓名
     *
     * @param groupMemberDTOList
     * @return
     */
    @PostMapping(value = "/group/common/updateUserName")
    CommonResponse<Void> updateGroupMemberUserName(@RequestBody List<GroupMemberDTO> groupMemberDTOList);


    /**
     * 创建或加入医生私聊群
     * @param groupDTO
     * @return
     */
    @PostMapping("/group/joinAndGetDoctorDaGroup")
    @ApiOperation(value = "创建或加入医生私聊群，并返回群组信息", httpMethod = "POST")
    CommonResponse<DoctorDaGroupVO> joinAndGetDoctorDaGroup(@RequestBody @Valid DoctorDaGroupDTO groupDTO);


    /**
     * 根据医生用户中心id获取私聊群id
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/group/getDoctorDaGroupId")
    @ApiOperation(value = "获取医生私聊群ID", httpMethod = "GET")
    CommonResponse<String> getDoctorDaGroupId(@RequestParam("ucDoctorId") Long ucDoctorId);


    /**
     * 根据医生用户中心id获取私聊群信息
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/group/getDoctorDaGroupInfo")
    @ApiOperation(value = "获取医生私聊群信息", httpMethod = "GET")
    CommonResponse<DoctorDaGroupVO> getDoctorDaGroupInfo(@RequestParam("ucDoctorId") Long ucDoctorId);

    /**
     * 根据医生用户中心id批量获取私聊群id
     * @param ucDoctorIds
     * @return Map<医生UcID, 私聊群ID>
     */
    @PostMapping("/group/getDoctorDaGroupIdMap")
    @ApiOperation(value = "获取医生私聊群ID", httpMethod = "GET")
    CommonResponse<Map<Long, String>> getBatchDoctorDaGroupId(@RequestBody List<Long> ucDoctorIds);

    /**
     * 批量获取、加入医生私聊群，返回私聊群id
     * @param dto
     * @return
     */
    @PostMapping("/group/batchGetDoctorDaGroupId")
    @ApiOperation(value = "批量获取、加入医生私聊群，返回私聊群id", httpMethod = "POST")
    CommonResponse<Map<Long, String>> batchGetDoctorDaGroupId(@RequestBody @Valid BatchDoctorDaGroupDTO dto);


    @PostMapping("/group/batchGetPatientDaGroup")
    @ApiOperation(value = "批量获取、加入患者私聊群，返回私聊群id", httpMethod = "POST")
    CommonResponse<List<SimpleGroupVO>> batchGetPatientDaGroup(@RequestBody @Valid List<PatientDaGroupDTO> dto);

    @PostMapping("/group/customizeGroupWithdrawal")
    @ApiOperation(value = "自定义退出群聊", httpMethod = "POST")
    CommonResponse<Void> customizeGroupWithdrawal(@RequestBody CustomizeGroupWithdrawalDTO customizeGroupWithdrawalDTO);


    @GetMapping("/group/getGroupMembers")
    @ApiOperation(value = "获取群成员信息", httpMethod = "GET")
    CommonResponse<GroupMemberVO> getGroupMembers(@RequestParam("groupId") String groupId);

    @GetMapping("/group/getLatestGuideGroupList")
    CommonResponse<Map<Long, String>> getLatestGuideGroupList();

}
