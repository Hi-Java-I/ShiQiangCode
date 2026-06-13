package com.naiterui.ehp.bs.doctor.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.DrTeamDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.mapper.DrTeamMapper;
import com.naiterui.ehp.bs.doctor.service.IDrTeamService;
import com.naiterui.ehp.bs.doctor.vo.DrTeamMemberVO;
import com.naiterui.ehp.bs.doctor.vo.DrTeamVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * 医生团队
 *
 * @author lyc
 * @date 2021-08-23 14:35:48
 */
@Api(value = "医生团队", tags = {"医生团队操作接口"})
@RestController
@RequestMapping(value = "/drTeam")
public class DrTeamController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrTeamController.class);

    @Autowired
    private IDrTeamService drTeamService;

    @Resource
    private DrTeamMapper drTeamMapper;


    /**
     * 创建医生团队
     */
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
    public ResponseVO<String> addOrUpdate(Long doctorId, @RequestBody DrTeamDTO drTeamDTO) throws BusinessException {
        LOGGER.info("新增或编辑医生团队:", JSONObject.toJSONString(drTeamDTO));
        String groupId = drTeamService.addOrUpdate(drTeamDTO, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,groupId);
    }

    /**
     * 上传医生团队
     *
     * @param file
     * @return
     */
    @ApiOperation(value = "医生团队头像上传", notes = "医生团队头像上传")
    @ApiImplicitParams({@ApiImplicitParam(name = "file", value = "单图", required = true, dataType = "file", paramType = "add"),
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add")})
    @PostMapping("/uploadTeamHeadUrlImg")
    public ResponseVO<String> uploadTeamHeadUrlImg(Long doctorId,
                                                   @RequestParam("file") MultipartFile file) throws Exception {
        LOGGER.info("医生团队头像上传,doctorId:{}", doctorId);
        String fileUrl = drTeamService.uploadFile(doctorId, file);
        return PublicService.returnResponseVO(fileUrl);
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
    public ResponseVO<DrTeamVO> joinTeam(@RequestParam("doctorId") Long doctorId, @RequestParam(value = "teamId",required = false) String teamId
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
        return PublicService.returnResponseVO(teamVO);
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
    public ResponseVO<DrTeamVO> bdJoinTeam(@RequestParam("userId") Long userId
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

        return PublicService.returnResponseVO(joinTeam);
    }




    /**
     * 成员信息列表
     *
     * @return
     */
    @ApiOperation(value = "成员信息列表", notes = "成员信息列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "1 拼音排序 默认不传 入团时间排序", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id", required = true, dataType = "long", paramType = "query")})
    @GetMapping("/memberList")
    public ResponseVO<List<DrTeamMemberVO>> memberList(@RequestParam("teamId") Long teamId, @RequestParam(name = "pageNo", required = false) Integer pageNo,
                                                       @RequestParam(name = "pageSize", required = false) Integer pageSize, @RequestParam(name = "type", required = false) Integer type
    )  {
        LOGGER.info("成员信息列表,teamId{}", teamId);
        List<DrTeamMemberVO> drTeamMemberIPage = drTeamService.memberList(teamId, pageNo, pageSize,type);
        return PublicService.returnResponseVO(drTeamMemberIPage);
    }


    /**
     * 自己加入的团队详情
     *
     * @return
     */
    @ApiOperation(value = "自己加入的团队详情", notes = "自己加入的团队详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "userId", value = "医助端的参数 用户id", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "医助端的参数 团队id", required = false, dataType = "long", paramType = "query")}
    )
    @GetMapping("/joinedTeamDetail")
    public ResponseVO<DrTeamVO> joinedTeamDetail(@RequestParam(value = "doctorId",required = false) Long doctorId,@RequestParam(value = "userId",required = false) Long memberId,
                                                 @RequestParam(value = "teamId",required = false) Long teamId
    ) {
        LOGGER.info("自己加入的团队详情,doctorId:{},memberId:{}", doctorId,memberId);
        if(memberId==null){
            memberId=doctorId;
        }
        DrTeamVO drTeamVO = drTeamService.joinedTeamDetail(memberId,teamId);
        //没数据处理一下返回空数组
        if(null==drTeamVO.getId()){
            return  PublicService.returnResponseVO();
        }
        return PublicService.returnResponseVO(drTeamVO);
    }

    /**
     * 成员详情
     *
     * @return
     */
    @ApiOperation(value = "成员详情", notes = "自己加入的团队详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "memberId", value = "成员用户id，团长不用传", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "筛选类型 1当月 默不传就是默认全部", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "teamId", value = "团队id", dataType = "long", paramType = "query")
    }
    )
    @GetMapping("/memberDetail")
    public ResponseVO<DrTeamMemberVO> memberDetail(@RequestParam("memberId") Long doctorId, @RequestParam(name = "type", required = false) Integer type,
                                                   @RequestParam("teamId") Long teamId,@RequestParam(value = "doctorId",required = false) Long userId
    ) {
        LOGGER.info("成员详情,doctorId:{},teamId:{}", doctorId);
        DrTeamMemberVO drTeamVO = drTeamService.memberDetail(doctorId, type,teamId, 1,userId);
        return PublicService.returnResponseVO(drTeamVO);
    }



    /**
     * 通知入口成员详情
     *
     * @return
     */
    @ApiOperation(value = "消息通知成员详情", notes = "自己加入的团队详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "memberId", value = "成员用户id，团长不用传", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "memberType", value = "成员类型", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "筛选类型 1当月 默不传就是默认全部", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", dataType = "long", paramType = "query")
    }
    )
    @GetMapping("/memberGroupDetail")
    public ResponseVO<DrTeamMemberVO> memberGroupDetail(@RequestParam("memberId") String memberId, @RequestParam(name = "type", required = false) Integer type,
                                                        @RequestParam("groupId") Long groupId, @RequestParam("memberType") Integer memberType
            ,@RequestParam("doctorId") Long userId

    ) {
        LOGGER.info("成员详情,doctorId:{},teamId:{}", memberId);
        //截取环信Id
        if(memberId.startsWith("a")){
            memberId=memberId.substring(1, memberId.length());
        }
        Long doctorId=Long.valueOf(memberId);
        QueryWrapper<DrTeam> wrapper = new QueryWrapper<>();
        wrapper.eq("group_id",groupId);
        DrTeam team = drTeamMapper.selectOne(wrapper);
        DrTeamMemberVO drTeamVO = drTeamService.memberDetail(doctorId, type,team.getId(),memberType,userId);
        return PublicService.returnResponseVO(drTeamVO);
    }

}