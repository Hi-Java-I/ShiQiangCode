package com.drstrong.health.imapi.api;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * @author lx
 * @date 2021/11/2 15:31
 */
@FeignClient(name = ServiceNameConstants.HEALTH_IM, path = "/im/inner")
public interface ImDoctorGroupApi {

    /**
     * 创建医生团队群组
     *
     * @param groupOwnerDTO
     * @return {@link CommonResponse< GroupVO>}
     * @author lx
     * @date 2021/11/2 17:04
     */
    @PostMapping(value = "/group/create-group")
    CommonResponse<GroupVO> createGroup(@RequestBody @Valid GroupOwnerDTO groupOwnerDTO);


    /**
     * 更新团队名称
     * @param teamName
     * @param groupId
     * @return
     */
    @PostMapping(value = "/group/update-group-name")
    CommonResponse<Void> updateGroupName(@RequestParam("teamName") String teamName, @RequestParam("groupId") String groupId);

    /**
     * 直接进群，不需要审批，兼容老版本客户端
     *
     * @param groupMemberDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/12 16:07
     */
    @PostMapping(value = "/group/join-group-without-agree")
    CommonResponse<Void> joinGroupWithoutAgree(@RequestBody @Valid GroupMemberDTO groupMemberDTO);

    /**
     * 申请加入群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< JoinGroupApplyRecordVO>}
     * @author lx
     * @date 2021/11/2 17:00
     */
    @PostMapping(value = "/group/apply-join-group")
    CommonResponse<JoinGroupApplyRecordVO> applyJoinGroup(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO);

    /**
     * 批量处理医生加入医生团队群操作
     *
     * @param request
     * @return
     */
    @PostMapping(value = "/group/simpleJoinDoctorTeam")
    CommonResponse<String> simpleJoinDoctorTeam(@RequestBody @Valid SimpleJoinDoctorTeamDTO request);

    /**
     * 处理入群申请
     *
     * @param noticeId      通知id
     * @param result        处理结果
     * @param noticeHeadUrl
     * @return {@link CommonResponse< AgreeGroupMemberJoinVO>}
     * @author lx
     * @date 2021/11/2 16:54
     */
    @PostMapping(value = "/group/handle-apply-join-group")
    CommonResponse<AgreeGroupMemberJoinVO> handleApply(@RequestParam("noticeId") Integer noticeId,
                                                       @RequestParam("result") Integer result,
                                                       @RequestParam("noticeHeadUrl") String noticeHeadUrl);

    /**
     * 设置管理员
     * @param groupAdminSetDTO
     * @return
     */
    @PostMapping(value = "/group/set-admin")
    CommonResponse setAdmin(@RequestBody GroupAdminSetDTO groupAdminSetDTO);


    /**
     * 群成员主动退群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:00
     */
    @PostMapping(value = "/group/exit-group")
    CommonResponse<Void> exitGroup(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO);

    /**
     * 群主主动解散群
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:01
     */
    @PostMapping(value = "/group/dismiss-group")
    CommonResponse<Void> dismissGroup(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO);

    /**
     * 移除群成员
     *
     * @param groupOperateRecordDTO
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/2 17:05
     */
    @PostMapping(value = "/group/remove-group-member")
    CommonResponse<Void> removeGroupMember(@RequestBody @Valid GroupOperateRecordDTO groupOperateRecordDTO);


    /**
     * 我的通知列表（分页）
     *
     * @param current
     * @param size
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< PageResult< GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 16:59
     */
    @GetMapping(value = "/group-notice/my-page")
    CommonResponse<PageResult<GroupNoticeVO>> pageMyNotice(@RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                           @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                           @RequestParam("userType") Integer userType,
                                                           @RequestParam("userUcId") Long userUcId);


    /**
     * 我的通知列表（不分页）
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< List< GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 16:59
     */
    @GetMapping(value = "/group-notice/my-list")
    CommonResponse<List<GroupNoticeVO>> listMyNotice(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId);


    /**
     * 通知详情
     * @param noticeId
     * @return
     */
    @GetMapping(value = "/group-notice/detail")
    CommonResponse<GroupNoticeVO> noticeDetail(@RequestParam("noticeId") Long noticeId);



    /**
     * 通知详情
     * @param noticeIds
     * @return
     */
    @GetMapping(value = "/group-notice/detailByIds")
    CommonResponse<List<GroupNoticeVO>> noticeDetailByIds(@RequestBody List<Long> noticeIds);

    /**
     * 获取我的未读通知个数
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< Integer>}
     * @author lx
     * @date 2021/11/2 16:58
     */
    @GetMapping(value = "/group-notice/count-my-unread")
    CommonResponse<Integer> countMyUnreadNotice(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId);



    /**
     * 根据通知id批量更新通知状态为已读
     *
     * @param noticeIds
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/6 17:10
     */
    @PostMapping("/group-notice/read-by-ids")
    CommonResponse<Void> makeNoticeReadByIds(@RequestBody List<Long> noticeIds);


    /**
     * 根据用户中心id批量更新通知状态为已读
     *
     * @param userType
     * @param userUcId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/6 17:12
     */
    @PostMapping("/group-notice/read-by-user-id")
    CommonResponse<Void> makeNoticeReadByUcUserId(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId);

    /**
     * 查询在申请中的groupIds
     *
     * @param userId
     * @param identityType
     * @return
     */
    @GetMapping(value = "/group-notice/get-applied-groupIds")
    CommonResponse<List<String>> getAppliedGroupIds(@RequestParam("userId") Long userId,
                                                    @RequestParam("identityType") Integer identityType);


    /**
     * 使通知失效
     *
     * @param noticeId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/25 15:46
     */
    @PostMapping("/group-notice/invalid")
    CommonResponse<Void> makeNoticeInvalid(@RequestParam("noticeId") Long noticeId);

    /**
     * 更新通知状态
     * @param noticeId
     * @param status  通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消
     * @return
     */
    @GetMapping(value = "/group-notice/updateNoticeStatus")
    CommonResponse<Void> updateNoticeStatus(@RequestParam("noticeId") Long noticeId, @RequestParam("status") Integer status);

    /**
     * 过滤出用户是否在群聊内
     * @return
     */
    @PostMapping(value = "/group/filterMemberInGroups")
    CommonResponse<FilterMemberInGroupsVO> filterMemberInGroups(@RequestBody @Valid FilterGroupMembersDTO filterGroupMembersDTO);

}
