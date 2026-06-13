package com.drstrong.health.cure.controller;


import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.EvaluationTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.ef.AssistantServiceEvaluationDTO;
import com.drstrong.health.cure.dto.ef.ConsultEvaluationUpdateDTO;
import com.drstrong.health.cure.dto.ef.EvaluationQueryDTO;
import com.drstrong.health.cure.service.IEfEvaluationService;
import com.drstrong.health.cure.vo.ef.EfEvaluationVO;
import com.drstrong.health.cure.vo.ef.EvaluationConsultAvgVO;
import com.drstrong.health.cure.vo.ef.EvaluationScoreVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 评价 前端控制器
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@RestController
@RequestMapping("/cure/ef-evaluation")
public class EfEvaluationController {

    @Autowired
    private IEfEvaluationService efEvaluationService;

    @GetMapping("/detail")
    @ApiOperation(value = "根据主键id获取评价详情", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "evaluationId", value = "评价id", required = true, paramType = "query", dataType = "Long")
    })
    public CommonResponse<EfEvaluationVO> detail(@RequestParam("evaluationId") Long evaluationId) {
        return efEvaluationService.detail(evaluationId);
    }

    @GetMapping("/detail-by-consult-id")
    @ApiOperation(value = "根据问诊id获取评价详情", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "consultId", value = "问诊id", required = true, paramType = "query", dataType = "Long")
    })
    public CommonResponse<EfEvaluationVO> detailByConsultId(@RequestParam("consultId") Long consultId) {
        return efEvaluationService.getOneByBusinessIdAndType(consultId, EvaluationTypeEnum.CONSULT.getValue());
    }

    @PostMapping("/update")
    @ApiOperation(value = "医助或患者为问诊评分", httpMethod = "POST")
    public CommonResponse<Void> updateConsultEvaluate(@RequestBody @Valid ConsultEvaluationUpdateDTO consultEvaluateDTO) {
        return efEvaluationService.updateConsultEvaluate(consultEvaluateDTO);
    }

    @GetMapping("/score")
    @ApiOperation(value = "三个月评分及满意度 type 1三个月 2 6个月 0 全部", httpMethod = "GET")
    public CommonResponse<EvaluationScoreVO> score(Integer type, Long ucDoctorId) {
        return CommonResponse.success(efEvaluationService.score(type,ucDoctorId));
    }

    /**
     * 患者端、医生端、销售端评价列表
     * */
    @PostMapping("/evaluation/page")
    @ApiOperation(value = "患者端、医生端、销售端评价列表", httpMethod = "POST")
    public CommonResponse<EvaluationConsultAvgVO> getEvaluationPage(@RequestBody @Validated EvaluationQueryDTO evaluationQueryDTO){
        return efEvaluationService.getEvaluationPage(evaluationQueryDTO, null);
    }

    /**
     * 患者端评价列表  添加白名单 需要可分享
     * */
    @PostMapping("/evaluation/page/patient")
    @ApiOperation(value = "患者端、医生端、销售端评价列表", httpMethod = "POST")
    public CommonResponse<EvaluationConsultAvgVO> getEvaluationPagePatient(@RequestBody @Validated EvaluationQueryDTO evaluationQueryDTO){
        return efEvaluationService.getEvaluationPage(evaluationQueryDTO, AccountTypeEnum.PATIENT.getValue());
    }

    /**
     * 批量计算医生平均满意度及得分
     * @param doctorIds
     * @return
     */
    @PostMapping("/evaluation/batchScore")
    @ApiOperation(value = "三个月评分及满意度 type 1三个月 2 6个月 0 全部", httpMethod = "GET")
    public CommonResponse<List<EvaluationScoreVO>> batchScore(@RequestParam(value = "doctorIds") List<Long> doctorIds){
        return CommonResponse.success(efEvaluationService.batchScore(doctorIds));
    }

    @GetMapping("/assistantService/showEntrance")
    @ApiOperation(value = "展示医助服务评价入口", httpMethod = "GET")
    public CommonResponse<Boolean> showEvaluationEntrance(@RequestParam(value = "bdUcId", required = false) Long bdUcId, @RequestParam(value = "ucDoctorId") Long ucDoctorId, @RequestParam(value = "groupId", required = false) String groupId) {
        return CommonResponse.success(efEvaluationService.showEvaluationEntrance(bdUcId, ucDoctorId, groupId));
    }

    @GetMapping("/sendMsg/joinAI")
    @ApiOperation(value = "发送消息加入AI", httpMethod = "GET")
    public CommonResponse<Boolean> sendMsgJoinAI(@RequestParam(value = "bdUcId", required = false) Long bdUcId,
                                                 @RequestParam(value = "ucDoctorId") Long ucDoctorId
    ) {
        return CommonResponse.success(efEvaluationService.sendMsgJoinAi(bdUcId, ucDoctorId));
    }

    @PostMapping("/save/assistantService/evaluation")
    @ApiOperation(value = "保存医助服务评价", httpMethod = "POST")
    public CommonResponse<Void> saveAssistantServiceEvaluation(@RequestBody @Valid AssistantServiceEvaluationDTO evaluationDTO) {
        efEvaluationService.saveAssistantServiceEvaluation(evaluationDTO);
        return CommonResponse.success();
    }

    @GetMapping("/check/assistantService/evaluation")
    @ApiOperation(value = "校验是否评价过医助服务", httpMethod = "GET")
    public CommonResponse<Boolean> checkAssistantServiceEvaluation(@RequestParam(value = "groupId") String groupId) {
        return CommonResponse.success(efEvaluationService.checkAssistantServiceEvaluation(groupId));
    }

}
