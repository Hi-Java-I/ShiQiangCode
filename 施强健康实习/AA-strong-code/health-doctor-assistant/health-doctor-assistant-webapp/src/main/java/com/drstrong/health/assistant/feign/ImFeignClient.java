package com.drstrong.health.assistant.feign;

import com.drstrong.health.assistant.model.dto.GroupReadStatusDTO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.domain.dto.CheckMultiGroupReadDTO;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupAndChatVo;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author liping
 * @since 2022/4/7
 */
@FeignClient(name = ServiceNameConstants.HEALTH_IM)
public interface ImFeignClient {

    @GetMapping("/im/group/getGroupMembers")
    CommonResponse<GroupMemberVO> getGroupMembers(@RequestParam("groupId") String groupId);

    @GetMapping(value = "/im/inner/checkMsgRead")
    CommonResponse<Boolean> checkMsgRead(@RequestParam("msgId") Long msgId, @RequestParam("ucUserId") Long ucUserId, @RequestParam("identityType") Integer identityType);

    @GetMapping("/im/inner/messages/checkMsgReadByGroupId")
    CommonResponse<Boolean> checkMsgReadByGroupId(@RequestParam("groupId") Long groupId);

    @GetMapping(value = "/im/messages/getGroupAndChat")
    CommonResponse<List<GroupAndChatVo>> getGroupAndChatByCondition(@RequestParam("doctorId") Long doctorId,
                                                                    @RequestParam("patientId") Long patientId,
                                                                    @RequestParam("beginDate") Long beginDate,
                                                                    @RequestParam("endDate") Long endDate);
    @GetMapping(value="/im/inner/group/getPatientGroupChatIdByUcIdAndGroupType")
    CommonResponse<PatientGroupChatIdDTO> getPatientGroupChatIdByUcIdAndGroupType(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId,@RequestParam("groupType") Integer groupType);

    @GetMapping(value = "/im/inner/messages/getLastMsgRecordUcUser")
    Boolean checkMsgReadByGroupIdUcUser(@RequestParam("groupId") Long groupId);
    @PostMapping("/batchGetGroupReadStatus")
    CommonResponse<List<GroupReadStatusDTO>> getBatchGroupReadStatus(
            @RequestParam("ucPatientId") Long ucPatientId,
            @RequestParam("ucDoctorId") Long ucDoctorId,
            @RequestBody List<Integer> groupTypes);
    @PostMapping("/im/inner/messages/checkMultiGroupReadStatus")
    CommonResponse<List<GroupBaseInfoVO>> checkMultiGroupReadStatus(@RequestBody CheckMultiGroupReadDTO request);

    @GetMapping("/im/setting/group/no-disturbing/list")
    @ApiOperation(value = "查询免打扰列表", httpMethod = "GET")
    CommonResponse<List<String>> getUserNoDisturbGroupList();

    @GetMapping(value = "/im/pushConfig/getPushSwitch")
    @ApiOperation(value = "获取接收新消息通知")
    CommonResponse<Boolean> getPushSwitch(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam("role") Integer role);
}
