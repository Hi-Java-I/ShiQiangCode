package com.drstrong.health.assistant.feign;


import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.evaluation.SynthesisedEvaluationDTO;
import com.drstrong.health.common.dto.survey.PictureSurveySendDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author cf
 * @since 2022/5/31
 */
@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface IDoctorFeignClient {

    /**
     * 查询就医记录详情
     * @param
     * @return
     * @throws BusinessException
     */
    @GetMapping("/user/detail")
    ResponseVO<Map<String,Object>>detail(@RequestParam("doctorId") Long doctorId) throws BusinessException;

    /**
     * 新增随访图片量表，图片量表目前没有im，直接增加记录
     */
    @PostMapping("/inner/survey/saveOrUpdate/picture/survey")
    void saveOrUpdatePictureSurvey(@RequestBody PictureSurveySendDTO pictureSurveySendDto);

    /**
     * 筛选出诊时间未设置且复诊预约开关未打开的医生id
     * @param
     * @return
     * @throws BusinessException
     */
    @PostMapping("/inner/doctor/filterNoOpenSwitchDoctorIdList")
    CommonResponse<List<Long>> filterNoOpenSwitchDoctorIdList(@RequestParam("doctorIdList") List<Long> doctorIdList);



    @PostMapping("/inner/doctor/pool/list")
    Result<PageResult<DoctorPoolVO>> getDoctorPoolList(@RequestBody @Valid DoctorPoolParam doctorPoolParam);


    @PostMapping("/inner/doctor/synthesised/evaluation/addEvaluation")
    CommonResponse<Boolean> addEvaluation(@RequestBody SynthesisedEvaluationDTO evaluationDTO);


    /**
     * 医生综合评价分页列表
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/doctor/synthesised/evaluation/getEvaluationList")
    PageResult<SynthesisedEvaluationVO> getEvaluationList(@RequestBody SynthesisedEvaluationRequest request);

    /**
     * 判断医生的医院是否配置推送
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/inner/doctor/queryHospitalPushFollowup")
    Result<Boolean> queryHospitalPushFollowup(@RequestParam(value = "ucDoctorId") Long ucDoctorId);

}
