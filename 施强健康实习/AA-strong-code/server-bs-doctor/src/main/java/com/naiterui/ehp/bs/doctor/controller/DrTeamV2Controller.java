package com.naiterui.ehp.bs.doctor.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.AssistantDrTeamDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDrTeamService;
import com.naiterui.ehp.bs.doctor.vo.AssistantDrTeamVO;
import com.naiterui.ehp.bs.doctor.vo.DrTeamDataVO;
import com.naiterui.ehp.bs.doctor.vo.DrTeamNoReadCountVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医生团队
 *
 * @author cf
 * @date 2021-08-23 14:35:48
 */
@Api(value = "医生团队二期", tags = {"医生团队操作二期接口"})
@RestController
@RequestMapping(value = "/drTeam")
public class DrTeamV2Controller {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrTeamV2Controller.class);

    @Autowired
    private IDrTeamService drTeamService;


    /**
     * 成员被移除团队
     *
     * @return
     */
    @ApiOperation(value = "被移除团队", notes = "被移除团队")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "操作人用户id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "userType", value = "操作人用户类型: 1医生 6医助", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "memberId", value = "被移除成员用户id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "memberType", value = "被移除人用户类型: 1医生 6医助", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/removedMember")
    public ResponseVO<Void> removedMember(@RequestParam("memberId") Long memberId,
                                          @RequestParam("userId") Long userId,
                                          @RequestParam("userType") Integer userType,
                                          @RequestParam("memberType") Integer memberType,
                                          @RequestParam("teamId") Long teamId
    ) throws BusinessException {
        LOGGER.info("被移除团队,doctorId:{},teamId:{}", memberId, teamId);
        //1 被移除团队
        drTeamService.removeMember(userId, userType, memberId, memberType, teamId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 主动退群
     *
     * @return
     */
    @ApiOperation(value = "主动退群", notes = "主动退群")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "teamId", value = "团队id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "userId", value = "成员用户id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "userType", value = "成员用户类型 ：1医生 6医助", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/exitGroup")
    public ResponseVO<Void> exitGroup(@RequestParam("userId") Long memberId,
                                      @RequestParam("teamId") Long teamId,
                                      @RequestParam("userType") Integer memberType) throws BusinessException {
        LOGGER.info("主动退群,doctorId:{},teamId:{}", memberId);
        //1 被移除团队
        drTeamService.exitGroup(memberId, teamId, memberType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 处理入群申请
     *
     * @return
     */
    @ApiOperation(value = "处理入群申请", notes = "处理入群申请")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "noticeId", value = "通知表id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "result", value = "处理结果 2 同意 3 拒绝", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "申请人类型 1 医生 6 医助", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "fromUcId", value = "通知申请者用户中id】", dataType = "long", paramType = "query")
    })
    @PostMapping("/handleApply")
    public ResponseVO<Void> handleApply(@RequestParam("noticeId") Integer noticeId,
                                        @RequestParam("result") Integer result,
                                        @RequestParam("groupId") String groupId,
                                        @RequestParam("type") Integer type,
                                        @RequestParam(value = "fromUcId",required = false) Long userId) throws BusinessException {
        LOGGER.info("处理入群申请,noticeId:{},groupId:{}", noticeId, groupId,userId);
        drTeamService.handleApply(noticeId, result, groupId, type,userId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 解散团队
     *
     * @return
     */
    @ApiOperation(value = "解散团队", notes = "解散团队")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "doctorId", value = "医生id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "群Id", dataType = "long", paramType = "query")
    })
    @PostMapping("/dismissTeam")
    public ResponseVO<Void> dismissTeam(@RequestParam("doctorId") Long doctorId,
                                        @RequestParam("teamId") Long teamId) throws BusinessException {
        LOGGER.info("解散团队,doctorId:{},teamId:{}", doctorId, teamId);
        drTeamService.dismissTeam(doctorId, teamId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 团队通知列表
     *
     * @return
     */
    @ApiOperation(value = "团队通知", notes = "团队通知")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userType", value = "用户类型：0患者，1医生，6医助", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "userUcId", value = "用户中心id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "current", value = "页数", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "size", value = "条数", dataType = "long", paramType = "query")
    })
    @GetMapping("/teamNotice/list")
    public ResponseVO<PageResult<GroupNoticeVO>> teamNoticeList(@RequestParam("userUcId") Long userUcId,
                                                                @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                                @RequestParam("userType") Integer userType) {
        PageResult<GroupNoticeVO> list = drTeamService.pageMyNotice(userUcId, userType, current, size);
        return PublicService.returnResponseVO(list);
    }


    /**
     * 未读消息数量
     *
     * @return
     */
    @ApiOperation(value = "未读消息数量", notes = "未读消息数量")
    @GetMapping("/unReadMessageCount")
    public ResponseVO<DrTeamNoReadCountVO> unReadMessageCount(@RequestParam("doctorId") Long doctorId) {
        LOGGER.info("未读消息数量,doctorId:{}", doctorId);
        DrTeamNoReadCountVO drTeamNoReadCountVO = drTeamService.unReadMessageCount(doctorId);
        return PublicService.returnResponseVO(drTeamNoReadCountVO);
    }

    /**
     * 医助端 团队数据对应医生列表
     *
     * @return
     */
    @ApiOperation(value = "医助端 团队数据对应医生列表", notes = "团队数据对应医生列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "teamId", value = "群Id", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "datatype", value = "数据类型 1 服务数 2 已购服务数 3 问诊数 4 推荐服务购买数 5患者数 6 销售额", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "1 本月 2 上月 不传全部", dataType = "long", paramType = "query")
    })
    @GetMapping("/teamDataDoctorList")
    public ResponseVO<List<DrTeamDataVO>> teamDataDoctorList(@RequestParam("teamId") Long teamId,
                                                             @RequestParam("datatype") Integer datatype,
                                                             @RequestParam(value = "type", required = false) Integer type) {
        LOGGER.info("团队数据对应医生列表,datatype:{},teamId:{}", datatype, teamId);
        List<DrTeamDataVO> drTeamDataVOS = drTeamService.teamDataDoctorList(teamId, datatype, type);
        return PublicService.returnResponseVO(drTeamDataVOS);
    }


    /**
     * 医助端 团队数据对应医生列表
     *
     * @return
     */
    @ApiOperation(value = "通知变更已读", notes = "通知变更已读")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "noticeIds", value = "通知id集合", dataType = "long", paramType = "body")
    })
    @PostMapping("/makeNoticeReadByIds")
    public ResponseVO<Void> makeNoticeReadByIds(@RequestBody List<Long> noticeIds
    ) {
        LOGGER.info("通知变更已读:{}", noticeIds);
        drTeamService.makeNoticeReadByIds(noticeIds);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 医助端 团队列表
     *
     * @return
     */
    @ApiOperation(value = "医助端 团队列表", notes = "医助端 团队列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "teamName", value = "团队名称 模糊匹配", dataType = "string", paramType = "query")
    })
    @PostMapping("/assistant/doctorTeamList")
    public CommonResponse<List<AssistantDrTeamVO>> myDoctorTeamList(AssistantDrTeamDTO assistantDrTeamDTO) {

        return CommonResponse.success(drTeamService.getMyDoctorTeamList(UserUtil.getUserId(), assistantDrTeamDTO));

    }
}