package com.naiterui.ehp.bs.doctor.controller;


import cn.strong.common.base.Page;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorTeamRequest;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.team.*;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.AssistantDrTeamDTO;
import com.naiterui.ehp.bs.doctor.dto.DrTeamDTO;
import com.naiterui.ehp.bs.doctor.service.IDrTeamService;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.team.DoctorTeamMemberV3VO;
import com.naiterui.ehp.bs.doctor.vo.team.MyJoinedTeamVO;
import com.naiterui.ehp.bs.doctor.vo.team.MyRelatedTeamVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @Author zkp
 * @Date 2023/3/9 16:50
 **/
@Api(value = "医生团队三期", tags = {"医生团队操作三期接口"})
@RestController
@RequestMapping(value = "/drTeam/v3")
public class DrTeamV3Controller {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrTeamV3Controller.class);

    @Autowired
    private IDrTeamService drTeamService;


    @ApiOperation(value = "设置管理员", notes = "设置管理员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "memberId", value = "被设置成员用户id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "action", value = "操作类型：1-设置管理员 2-取消管理员", required = true, dataType = "integer", paramType = "query"),
            @ApiImplicitParam(name = "override", value = "是否覆盖 1-是  不传时若存在管理员则抛异常", required = false, dataType = "integer", paramType = "query")
    })
    @PostMapping("/setManager")
    public Result<Void> setManager(@RequestParam("memberId") Long memberId,
                                       @RequestParam("teamId") Long teamId,
                                       @RequestParam("action") Integer action,
                                       @RequestParam(value = "override", required = false) Integer override
    ) throws BusinessException {
        LOGGER.info("设置管理员,doctorId:{},teamId:{}", memberId, teamId);
        return drTeamService.setManager(action, memberId, teamId, override);
    }

    @ApiOperation(value = "新增,编辑，发布公告", notes = "通用结果返回对象")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "id，新增不传，编辑及发布公告传", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "teamName", value = "团队名称", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "headImage", value = "头像", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "hospitalId", value = "医院id", required = true, dataType = "number", paramType = "add"),
            @ApiImplicitParam(name = "hospitalName", value = "医院名称", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "departmentId", value = "科室id", required = true, dataType = "number", paramType = "add"),
            @ApiImplicitParam(name = "departmentName", value = "科室名称", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "teamNotice", value = "团队公告", required = false, dataType = "String", paramType = "add")
    })
    @PostMapping("/addOrUpdate")
    public Result addOrUpdate(Long doctorId, @RequestBody DrTeamDTO drTeamDTO) throws BusinessException {
        LOGGER.info("新增或编辑医生团队:{}", JSONObject.toJSONString(drTeamDTO));
        return drTeamService.addOrUpdateV3(drTeamDTO, doctorId, DrTeam.TEAM_TYPE_NORMAL);
    }

    @ApiOperation(value = "新增,编辑，发布公告", notes = "通用结果返回对象")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "id，新增不传，编辑及发布公告传", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "teamName", value = "团队名称", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "headImage", value = "头像", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "hospitalId", value = "医院id", required = true, dataType = "number", paramType = "add"),
            @ApiImplicitParam(name = "hospitalName", value = "医院名称", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "departmentId", value = "科室id", required = true, dataType = "number", paramType = "add"),
            @ApiImplicitParam(name = "departmentName", value = "科室名称", required = true, dataType = "String", paramType = "add"),
            @ApiImplicitParam(name = "teamNotice", value = "团队公告", required = false, dataType = "String", paramType = "add")
    })
    @PostMapping("/addOrUpdateDoctorTeam")
    public Result addOrUpdateDoctorTeam(Long doctorId, @RequestBody DrTeamDTO drTeamDTO) throws BusinessException {
        LOGGER.info("新增或编辑医生团队:{}", JSONObject.toJSONString(drTeamDTO));
        return drTeamService.addOrUpdateDoctorTeam(drTeamDTO, doctorId);
    }


    /**
     * 和我相关团队：我加入的和我创建的
     * sharePermission: 是否分享权限 false：全部，true：分享权限（成员+管理员）
     *
     * @return {@link Result}<{@link List}<{@link MyRelatedTeamVO}>>
     */
    @GetMapping("/my-related-team")
    public Result<List<MyRelatedTeamVO>> myRelatedTeam(@RequestParam(value = "sharePermission", defaultValue = "false", required = false) boolean sharePermission){
        return drTeamService.myRelatedTeam(sharePermission);
    }

    /*
    * 我加入的团队
     */
    @ApiOperation(value = "我加入的团队（分页）", notes = "查询当前登录用户加入的所有团队，分页返回")
    @GetMapping("/my-joined-team")
    public Result<PageResult<MyJoinedTeamVO>> myJoinedTeam(
            @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
            @RequestParam(value = "size", defaultValue = "10", required = false) Integer size) {
        LOGGER.info("当前和大小：current={},size={}", current, size);
        PageResult<MyJoinedTeamVO> pageResult = drTeamService.myJoinedTeam(current, size);
        return Result.success(pageResult);
    }

    @ApiOperation(value = "医生团队患者管理", notes = "不同角色权限不一样")
    @PostMapping("/listDoctorTeamPatient")
    public Result<PageResult<DoctorTeamPatientResponse>> listDoctorTeamPatient(@RequestBody @Valid DoctorTeamPatientRequest request) {
        LOGGER.info("/drTeam/v3/listDoctorTeamPatient listDoctorTeamPatient：request={}", request);
        request.setUcUserId(UserUtil.getUserId());
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(UserUtil.getRole()), "暂无权限");
        PageResult<DoctorTeamPatientResponse> pageResult = drTeamService.listDoctorTeamPatient(request);
        return Result.success(pageResult);
    }

    @ApiOperation(value = "医生团队列表搜索")
    @PostMapping("/listDoctorTeam")
    public Result<PageResult<DoctorTeamDetailResponse>> listDoctorTeam(@RequestBody @Valid DoctorTeamRequest request) {
        LOGGER.info("/drTeam/v3/listDoctorTeam：request={}", request);
        PageResult<DoctorTeamDetailResponse> pageResult = drTeamService.listDoctorTeam(request);
        return Result.success(pageResult);
    }

    /**
     * 成员信息列表
     *
     * @return
     */
    @ApiOperation(value = "成员信息列表", notes = "成员信息列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "1 拼音排序 默认不传 入团时间正序  2-入团时间倒序", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/memberList")
    public Result<DoctorTeamMemberV3VO> memberList(@RequestParam("teamId") Long teamId, @RequestParam(name = "pageNo", required = false) Integer pageNo,
                                                   @RequestParam(name = "pageSize", required = false) Integer pageSize,
                                                   @RequestParam(name = "type", required = false) Integer type,
                                                   @RequestParam(name = "searchName", required = false) String searchName)  {
        LOGGER.info("成员信息列表,teamId={}, searchName={}", teamId, searchName);
        DoctorTeamMemberV3VO member =  drTeamService.memberListV3(teamId, pageNo, pageSize, type, searchName);
        return Result.success(member);
    }



    /**
     * 医助端 团队数据对应医生列表
     *
     * @return
     */
    @ApiOperation(value = "通知全部已读", notes = "通知全部已读")
    @GetMapping("/makeNoticeAllRead")
    public Result<Void> makeNoticeAllRead() {
        drTeamService.makeNoticeAllRead();
        return Result.success();
    }


    /**
     * 加入医生团队
     *
     * @return
     */
    @ApiOperation(value = "医生扫一扫", notes = "申请加入团队")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "isNeedApproval ", value = "是否需要审批1 不需要",required=false,  dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id",required=false,  dataType = "long", paramType = "query")})
    @GetMapping("/joinTeam")
    public Result<DrTeamVO> joinTeam(@RequestParam("doctorId") Long doctorId, @RequestParam(value = "teamId",required = false) String teamId
            , @RequestParam(value = "isNeedApproval",required = false)Integer isNeedApproval
    ) throws BusinessException {
        LOGGER.info("医生加入团队,doctorId:{},teamId{}", doctorId, teamId);
        //type传 1是医生加团 ，为了兼容老数据
        DrTeamVO teamVO ;
        if(isNeedApproval==null || isNeedApproval==1){
            teamVO = drTeamService.joinTeamWithoutApproval(doctorId, teamId);
        }else {
            teamVO = drTeamService.joinTeam(doctorId, teamId,UserTypeEnum.DOCTOR.getValue(),isNeedApproval);
        }
        //成功的话返回0
        if(null==teamVO.getStatus()){
            teamVO.setStatus(0);
        }
        return Result.success(teamVO);
    }


    /**
     * 医助加入医生团队
     *
     * @return
     */
    @ApiOperation(value = "医助扫一扫", notes = "申请加入团队")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),

            @ApiImplicitParam(name = "teamId", value = "团队id",required=false,  dataType = "long", paramType = "query")})
    @PostMapping("/bd/joinTeam")
    public Result<DrTeamVO> bdJoinTeam(@RequestParam("userId") Long userId
            , @RequestParam(value = "teamId",required = false) String teamId
            , @RequestParam(value = "isNeedApproval",required = false)Integer isNeedApproval
    ) throws BusinessException {
        LOGGER.info("医助加入团队,memberId:{},teamId{}", userId, teamId);
        //type传 6是医助加团 ，为了兼容老数据
        DrTeamVO joinTeam = drTeamService.joinTeam(userId, teamId,UserTypeEnum.ASSISTANT.getValue(),2);
        //成功的话返回0
        if(null==joinTeam.getStatus()){
            joinTeam.setStatus(0);
        }

        return Result.success(joinTeam);
    }




    /**
     * 成员被移除团队
     *
     * @return
     */
    @ApiOperation(value = "移除团队", notes = "移除团队")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "操作人用户id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "userType", value = "操作人用户类型: 1医生 6医助", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "memberId", value = "被移除成员用户id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "memberType", value = "被移除人用户类型: 1医生 6医助", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/removedMember")
    public Result<Void> removedMember(@RequestParam("memberId") Long memberId,
                                          @RequestParam("userId") Long userId,
                                          @RequestParam("userType") Integer userType,
                                          @RequestParam("memberType") Integer memberType,
                                          @RequestParam("teamId") Long teamId
    ) throws BusinessException {
        LOGGER.info("被移除团队,doctorId:{},teamId:{}", memberId, teamId);
        //1 被移除团队
        return drTeamService.removeMemberV3(userId, userType, memberId, memberType, teamId);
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
    public Result<Void> exitGroup(@RequestParam("userId") Long memberId,
                                      @RequestParam("teamId") Long teamId,
                                      @RequestParam("userType") Integer memberType) throws BusinessException {
        LOGGER.info("主动退群,doctorId:{},teamId:{}", memberId);
        //1 被移除团队
        return drTeamService.exitGroupV3(memberId, teamId, memberType);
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
    public Result<Void> handleApply(@RequestParam("noticeId") Long noticeId,
                                        @RequestParam("result") Integer result,
                                        @RequestParam("groupId") String groupId,
                                        @RequestParam("type") Integer type,
                                        @RequestParam(value = "fromUcId",required = false) Long userId) throws BusinessException {
        LOGGER.info("处理入群申请,noticeId:{},groupId:{}", noticeId, groupId,userId);
        return drTeamService.handleApplyV3(noticeId, result, groupId, type,userId);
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
    public Result<Void> dismissTeam(@RequestParam("doctorId") Long doctorId,
                                        @RequestParam("teamId") Long teamId) throws BusinessException {
        LOGGER.info("解散团队,doctorId:{},teamId:{}", doctorId, teamId);
        drTeamService.dismissTeam(doctorId, teamId);
        return Result.success();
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
    public Result<PageResult<GroupNoticeVO>> teamNoticeList(@RequestParam("userUcId") Long userUcId,
                                                                @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
                                                                @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
                                                                @RequestParam("userType") Integer userType) {
        PageResult<GroupNoticeVO> list = drTeamService.pageMyNotice(userUcId, userType, current, size);
        return Result.success(list);
    }


    /**
     * 未读消息数量
     *
     * @return
     */
    @ApiOperation(value = "未读消息数量", notes = "未读消息数量")
    @GetMapping("/unReadMessageCount")
    public Result<DrTeamNoReadCountVO> unReadMessageCount(@RequestParam("doctorId") Long doctorId) {
        LOGGER.info("未读消息数量,doctorId:{}", doctorId);
        DrTeamNoReadCountVO drTeamNoReadCountVO = drTeamService.unReadMessageCount(doctorId);
        return Result.success(drTeamNoReadCountVO);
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
    public Result<List<DrTeamDataVO>> teamDataDoctorList(@RequestParam("teamId") Long teamId,
                                                             @RequestParam("datatype") Integer datatype,
                                                             @RequestParam(value = "type", required = false) Integer type) {
        LOGGER.info("团队数据对应医生列表,datatype:{},teamId:{}", datatype, teamId);
        List<DrTeamDataVO> drTeamDataVOS = drTeamService.teamDataDoctorList(teamId, datatype, type);
        return Result.success(drTeamDataVOS);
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
    public Result<Void> makeNoticeReadByIds(@RequestBody List<Long> noticeIds
    ) {
        LOGGER.info("通知变更已读:{}", noticeIds);
        drTeamService.makeNoticeReadByIds(noticeIds);
        return Result.success();
    }


    /**
     * 医助端 团队列表
     *
     * @return
     */
    @ApiOperation(value = "医助端 团队列表", notes = "医助端 团队列表")
    @PostMapping("/assistant/getMyTeamList")
    public CommonResponse<List<AssistantDrTeamVO>> getMyTeamList(AssistantDrTeamDTO assistantDrTeamDTO) {

        return CommonResponse.success(drTeamService.getMyTeamList(/*UserUtil.getUserId()*/6028207l, assistantDrTeamDTO));

    }
    @ApiImplicitParams({
            @ApiImplicitParam(name = "teamName", value = "团队名称 模糊匹配", dataType = "string", paramType = "query")
    })
    @PostMapping("/assistant/doctorTeamList")
    public Result<List<AssistantDrTeamVO>> myDoctorTeamList(AssistantDrTeamDTO assistantDrTeamDTO) {

        return Result.success(drTeamService.getMyDoctorTeamList(UserUtil.getUserId(), assistantDrTeamDTO));

    }



    @ApiOperation(value = "消息通知成员详情", notes = "消息通知成员详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "memberId", value = "成员用户id，团长不用传", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "memberType", value = "成员类型", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "筛选类型 1当月 默不传就是默认全部", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", dataType = "long", paramType = "query")
    }
    )
    @GetMapping("/memberGroupDetail")
    public Result<DrTeamMemberVO> memberGroupDetail(@RequestParam("memberId") String memberId, @RequestParam(name = "type", required = false) Integer type,
                                                        @RequestParam("groupId") Long groupId, @RequestParam("memberType") Integer memberType
            , @RequestParam("doctorId") Long userId

    ) {
        return Result.success(drTeamService.memberGroupDetail(memberId, groupId, type,memberType,userId));
    }


    /**
     * 医生自己团队详情
     *
     * @return
     */
    @ApiOperation(value = "医生自己团队详情", notes = "医生自己团队详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "筛选类型 1当月 默不传就是默认全部 2 上月", dataType = "long", paramType = "query")})
    @GetMapping("/myTeamDetail")
    public ResponseVO<DrTeamVO> teamDetail(@RequestParam("doctorId") Long doctorId, @RequestParam(name = "type", required = false) Integer type
    ) {
        LOGGER.info("医生自己团队详情,doctorId:{}", doctorId);
        DrTeamVO drTeamVO = drTeamService.teamDetail(doctorId, type);
        //没数据处理一下返回空数组
        if(null==drTeamVO.getId()){
            return  PublicService.returnResponseVO();
        }
        return PublicService.returnResponseVO(drTeamVO);
    }



    @ApiOperation(value = "团队数据获取（暂弃）")
    @PostMapping("/getTeamData")
    public Result<TeamDataResponse> getTeamData(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("团队数据获取,doctorTeamDataRequest:{}", doctorTeamDataRequest);
        return Result.success(drTeamService.getTeamData(doctorTeamDataRequest));
    }

    @ApiOperation(value = "我的团队数据明细获取")
    @PostMapping("/getTeamDataDetail")
    public Result<TeamDataDetailResponse> getMyTeamDataDetail(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("我的团队数据明细获取,doctorTeamDataRequest:{}", doctorTeamDataRequest);
        return Result.success(drTeamService.getTeamDataDetail(doctorTeamDataRequest));
    }

    @ApiOperation(value = "我加入团队的数据明细获取")
    @PostMapping("/getJoinTeamDataDetail")
    public Result<TeamDataDetailResponse> getTeamDataDetail(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("我加入团队的数据明细获取,doctorTeamDataRequest:{}", doctorTeamDataRequest);
        return Result.success(drTeamService.getTeamDataDetail(doctorTeamDataRequest));
    }

    @ApiOperation(value = "用药榜单明细获取")
    @PostMapping("/getDrugList")
    public Result<List<DrugListResponse>> getDrugList(@RequestBody DoctorDrugRequest doctorDrugRequest) {
        LOGGER.info("用药榜单明细获取,doctorDrugRequest:{}", doctorDrugRequest);
        return Result.success(drTeamService.getDrugList(doctorDrugRequest));
    }

    @ApiOperation(value = "根据skuId获取医生排名")
    @PostMapping("/getDrugDoctorListBySkuId")
    public Result<DrugDoctorListResponse> getDrugDoctorListBySkuId(@RequestBody DoctorDrugRequest doctorDrugRequest) {
        LOGGER.info("根据skuId获取医生排名,doctorDrugRequest:{}", doctorDrugRequest);
        return Result.success(drTeamService.getDrugDoctorListBySkuId(doctorDrugRequest));
    }

    @ApiOperation(value = "我的数据")
    @PostMapping("/getMyData")
    public Result<MyDataResponse> getMyData(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("我的数据,doctorTeamDataRequest:{}", doctorTeamDataRequest);
        return Result.success(drTeamService.getMyData(doctorTeamDataRequest));
    }

    @ApiOperation(value = "我的数据明细")
    @PostMapping("/getMyDataDetail")
    public Result<TeamDataInfoListResponse> getMyDataDetail(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("我的数据明细,doctorTeamDataRequest:{}", doctorTeamDataRequest);
        return Result.success(drTeamService.getMyDataDetail(doctorTeamDataRequest));
    }

    @ApiOperation(value = "医生团队数据看板(兼容新老团队)")
    @PostMapping("/getDoctorTeamDataInfo")
    public Result<DoctorTeamDataInfoResponse> getDoctorTeamDataInfo(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("医生团队数据看板,getDoctorTeamDataInfo request:{}", doctorTeamDataRequest);
        DoctorTeamDataInfoResponse response = drTeamService.getDoctorTeamDataInfo(doctorTeamDataRequest);
        LOGGER.info("医生团队数据看板,getDoctorTeamDataInfo response:{}", response);
        return Result.success(response);
    }

    @ApiOperation(value = "医生团队数据明细指标(兼容新老团队)")
    @PostMapping("/getDoctorTeamDataDetail")
    public Result<DoctorTeamDataDetailResponse> getDoctorTeamDataDetail(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {
        LOGGER.info("医生团队数据明细指标,getDoctorTeamDataDetail request:{}", doctorTeamDataRequest);
        DoctorTeamDataDetailResponse response = drTeamService.getDoctorTeamDataDetail(doctorTeamDataRequest);
        LOGGER.info("医生团队数据明细指标,getDoctorTeamDataDetail response:{}", response);
        return Result.success(response);
    }

    @ApiOperation(value = "医生团队数据-问诊明细列表")
    @PostMapping("/doctorTeam/cureConsultList")
    public Result<Page<DoctorTeamCureConsultResponse>> doctorTeamCureConsultList(@RequestBody @Valid DoctorTeamCommonRequest request) {
        LOGGER.info("医生团队数据-问诊明细列表,doctorTeamCureConsultList request:{}", request);
        Page<DoctorTeamCureConsultResponse> response = drTeamService.doctorTeamCureConsultList(request);
        LOGGER.info("医生团队数据-问诊明细列表,doctorTeamCureConsultList response:{}", response.getDataList());
        return Result.success(response);
    }

    @ApiOperation(value = "医生团队数据-问卷收集明细列表")
    @PostMapping("/doctorTeam/scaleList")
    public Result<Page<DoctorTeamScaleResponse>> doctorTeamScaleList(@RequestBody DoctorTeamCommonRequest request) {
        LOGGER.info("医生团队数据-问卷收集明细列表,doctorTeamScaleList request:{}", request);
        Page<DoctorTeamScaleResponse> response = drTeamService.doctorTeamScaleList(request);
        LOGGER.info("医生团队数据-问卷收集明细列表,doctorTeamScaleList response:{}", response.getDataList());
        return Result.success(response);
    }

    @ApiOperation(value = "医生团队数据-处方明细列表")
    @PostMapping("/doctorTeam/recommendList")
    public Result<Page<DoctorTeamRecommendResponse>> doctorTeamRecommendList(@RequestBody DoctorTeamCommonRequest request) {
        LOGGER.info("医生团队数据-处方明细列表,doctorTeamRecommendList request:{}", request);
        Page<DoctorTeamRecommendResponse> response = drTeamService.doctorTeamRecommendList(request);
        LOGGER.info("医生团队数据-处方明细列表,doctorTeamRecommendList response:{}", response.getDataList());
        return Result.success(response);
    }

    @ApiOperation(value = "医生团队数据-病例分享明细列表")
    @PostMapping("/doctorTeam/patientCaseList")
    public Result<Page<DoctorTeamPatientCaseResponse>> doctorTeamPatientCaseList(@RequestBody DoctorTeamCommonRequest request) {
        LOGGER.info("医生团队数据-病例分享明细列表,doctorTeamPatientCaseList request:{}", request);
        Page<DoctorTeamPatientCaseResponse> response = drTeamService.doctorTeamPatientCaseList(request);
        LOGGER.info("医生团队数据-病例分享明细列表,doctorTeamPatientCaseList response:{}", response.getDataList());
        return Result.success(response);
    }

}