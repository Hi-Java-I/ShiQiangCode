package com.naiterui.ehp.bs.doctor.controller.inner;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorTeamRequest;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.drstrong.health.common.vo.team.*;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.DoctorInTeamTimeDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.request.DoctorInTeamTimeListRequest;
import com.naiterui.ehp.bs.doctor.service.IDrTeamMemberService;
import com.naiterui.ehp.bs.doctor.service.IDrTeamPatientPoolService;
import com.naiterui.ehp.bs.doctor.service.IDrTeamService;
import com.naiterui.ehp.bs.doctor.vo.DrTeamVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


@Slf4j
@RestController
@RequestMapping("/inner/team")
public class InnerTeamController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InnerTeamController.class);

    @Autowired
    private IDrTeamService drTeamService;

    @Autowired
    private IDrTeamPatientPoolService teamPatientPoolService;

    @Resource
    private IDrTeamMemberService drTeamMemberService;

    @PostMapping("exitGroup")
    public ResponseVO<Void> exitGroup(@RequestParam("userId") Long memberId,
                                      @RequestParam("teamId") Long teamId,
                                      @RequestParam("userType") Integer memberType) throws BusinessException {
        LOGGER.info("退群,memberId:{},teamId:{}", memberId);
        //1 被移除团队
        drTeamService.exitGroup(memberId, teamId, memberType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("getBdTeamId")
    public ResponseVO<List<Long>> getBDTeamIds(@RequestParam("memberId") Long memberId, @RequestParam("doctorIds") List<Long> doctorIds) {
        if (memberId == null || doctorIds == null) {
            return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, "参数错误", null);
        }
        return PublicService.returnResponseVO(drTeamService.getBdTeamIds(memberId, doctorIds));
    }

    /**
     * 暂弃
     */
    @PostMapping("/getAllTeamData")
    public AllTeamDataByByAssistantResponse getAllTeamDataByDoctorIds(@RequestBody TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest) {

        return drTeamService.getAllTeamDataByDoctorIds(teamDataByDoctorIdsRequest);
    }

    /**
     * 暂弃
     */
    @PostMapping("/getTeamDataByTeamId")
    public TeamDataInfoListByAssistant getTeamDataByTeamId(@RequestBody TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest) {

        return drTeamService.getTeamDataByTeamId(teamDataByDoctorIdsRequest);
    }

    @PostMapping("/getTeamDataDetailByAssistant")
    public TeamDataDetailResponse getTeamDataDetailByAssistant(@RequestBody DoctorTeamDataRequest doctorTeamDataRequest) {

        return drTeamService.getTeamDataDetail(doctorTeamDataRequest);
    }

    @GetMapping("/getTeamDataByAssistant")
    public TeamDataByAssistantResponse getTeamDataByAssistant(@RequestParam("teamId") Long teamId) {

        return drTeamService.getTeamDataByAssistant(teamId);
    }

    @PostMapping("/getDrugList")
    public List<DrugListResponse> getDrugList(@RequestBody DoctorDrugRequest doctorDrugRequest) {

        return drTeamService.getDrugList(doctorDrugRequest);
    }

    @PostMapping("/getDrugDoctorListAndTrendBySkuId")
    public DrugDoctorListByAssistantResponse getDrugDoctorListAndTrendBySkuId(@RequestBody DoctorDrugRequest doctorDrugRequest) {

        return drTeamService.getDrugDoctorListAndTrendBySkuId(doctorDrugRequest);
    }

    @PostMapping("/getDrugXdfListAndTrendBySkuCode")
    public DrugDoctorListByAssistantResponse getDrugXdfListAndTrendBySkuCode(@RequestBody DoctorDrugRequest doctorDrugRequest) {

        return drTeamService.getDrugXdfListAndTrendBySkuCode(doctorDrugRequest);
    }

    @GetMapping("/joinedTeamDetailByAssistant")
    public DrTeamVO joinedTeamDetailByAssistant(@RequestParam("userId") Long userId, @RequestParam("teamId") Long teamId, @RequestParam("verificationIdentity") Integer verificationIdentity) {

        return drTeamService.joinedTeamDetailByAssistant(userId, teamId, verificationIdentity);
    }

    @PostMapping("/getTeamList")
    public List<DrTeam> getTeamList(@RequestBody List<Long> doctorIds) {
        return drTeamService.getTeamList(doctorIds);
    }

    @PostMapping("/getDoctorInTeamTimeList")
    public List<DoctorInTeamTimeDTO> getDoctorInTeamTimeList(@RequestBody DoctorInTeamTimeListRequest doctorInTeamTimeListRequest) {
        return drTeamService.getDoctorInTeamTimeList(doctorInTeamTimeListRequest);
    }

    @GetMapping("/patientExistDoctorTeam")
    public ResponseVO<Boolean> patientExistDoctorTeam(@RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(teamPatientPoolService.patientExistDoctorTeam(ucPatientId));
    }

    @GetMapping("/patientJoinDoctorTeam/list")
    public ResponseVO<List<DrTeamVO>> patientJoinDoctorTeamList(@RequestParam("ucPatientId") Long ucPatientId) {
        return PublicService.returnResponseVO(teamPatientPoolService.patientJoinDoctorTeamList(ucPatientId));
    }

    @PostMapping("/patientJoinDoctorTeam")
    public ResponseVO<Void> patientJoinDoctorTeam(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("teamId") Long teamId) {
        teamPatientPoolService.patientJoinDoctorTeam(ucPatientId, teamId);
        return PublicService.returnResponseVO();
    }

    @GetMapping("/getTeamName/by-id")
    public ResponseVO<String> getTeamNameById(@RequestParam("teamId") Long teamId) {
        return PublicService.returnResponseVO(drTeamService.getTeamNameById(teamId));
    }

    @GetMapping("/getTeamSpreadCode")
    public ResponseVO<String> getTeamSpreadCode(@RequestParam("teamId") Long teamId, @RequestParam("doctorId") Long doctorId) {
        return PublicService.returnResponseVO(drTeamService.getTeamSpreadCode(teamId, doctorId));
    }


    /**
     * 不能查询出 上级专家
     *
     * @param doctorId
     * @return
     */
    @GetMapping("/getTeamIdByDoctorId")
    public ResponseVO<Long> getTeamIdByDoctorId(@RequestParam("doctorId") Long doctorId) {
        Long teamId = drTeamService.getTeamIdByDoctorId(doctorId);
        log.info("/inner/team/getTeamIdByDoctorId, doctorId:{},teamId:{}", doctorId, teamId);
        return PublicService.returnResponseVO(teamId);
    }

    @GetMapping("/getTeamIdByLeaderIdAndName")
    public PageResult<TeamAndTeamLeadInfoResponse> getTeamIdByLeaderIdAndName(@RequestParam(value = "leaderId", required = false) Long leaderId,
                                                                              @RequestParam(value = "leaderName", required = false) String leaderName,
                                                                              @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                                              @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        return drTeamService.getTeamIdByLeaderIdAndName(leaderId, leaderName, pageNo, pageSize);
    }

    @GetMapping("/listTeamMemberByTeamId")
    public ResponseVO<List<DoctorTeamMemberResponse>> listTeamMemberByTeamId(@RequestParam("teamId") Long teamId) {
        return PublicService.returnResponseVO(drTeamMemberService.listTeamMemberByTeamId(teamId));
    }

    @GetMapping("/getTeamByTeamId")
    public ResponseVO<DoctorTeamDetailResponse> getTeamByTeamId(@RequestParam("teamId") Long teamId) {
        return PublicService.returnResponseVO(drTeamService.getTeamByTeamId(teamId));
    }

    /**
     * 根据id查询 不过滤已解散的团队   只过滤删除的团队
     *
     * @param teamIds
     * @return
     */
    @PostMapping("/listTeamInfos")
    public Result<List<DoctorTeamDetailResponse>> listTeamInfos(@RequestBody List<Long> teamIds) {
        return Result.success(drTeamService.listTeamInfos(teamIds));
    }

    @ApiOperation(value = "手动处理加入上级专家")
    @PostMapping("/addInstructor")
    public Result<String> addInstructor(@RequestBody @Valid DoctorTeamAddInstructorRequest request) {
        LOGGER.info("/inner/team/addInstructor：request={}", request);
        return Result.success(drTeamService.addInstructor(request));
    }


    @ApiOperation(value = "医生团队列表搜索")
    @PostMapping("/listDoctorTeam")
    public Result<PageResult<DoctorTeamDetailResponse>> listDoctorTeam(@RequestBody @Valid DoctorTeamRequest request) {
        log.info("/inner/team/listDoctorTeam：request={}", request);
        PageResult<DoctorTeamDetailResponse> pageResult = drTeamService.listDoctorTeam(request);
        return Result.success(pageResult);
    }

    @ApiOperation(value = "初始化医生团队隶属关系记录")
    @PostMapping("/initDoctorTeamAffiliation")
    public Result<String> initDoctorTeamAffiliation(@RequestParam("request") String request) {
        log.info("/inner/team/initDoctorTeamAffiliation：request={}", request);
        return Result.success(drTeamService.initDoctorTeamAffiliation(request));
    }

}
