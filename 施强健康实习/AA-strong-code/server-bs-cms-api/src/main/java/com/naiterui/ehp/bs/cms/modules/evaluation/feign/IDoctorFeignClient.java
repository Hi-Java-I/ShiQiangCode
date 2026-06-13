package com.naiterui.ehp.bs.cms.modules.evaluation.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.DoctorServiceRecordRequest;
import com.drstrong.health.common.request.SynthesisedEvaluationRequest;
import com.drstrong.health.common.vo.evaluation.DoctorServiceRecordVO;
import com.drstrong.health.common.vo.evaluation.SynthesisedEvaluationVO;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = FeignConfiguration.class)
public interface IDoctorFeignClient {

    /**
     * 医生锦旗开关和评价模块开关： key: pennant  evaluation
     *
     * @param ucDoctorId
     * @param switchType 2 锦旗  3 评价
     * @return
     */
    @PostMapping("/inner/doctor/switch/evaluation/update")
    Boolean updateEvaluationSwitch(@RequestParam("ucDoctorId") Long ucDoctorId,
                                   @RequestParam("switchType") Integer switchType,
                                   @RequestParam("switchStatus") Integer switchStatus);

    /**
     * 医生锦旗开关和评价模块开关： key: pennant  evaluation
     *
     * @param ucDoctorId
     * @return
     */
    @GetMapping("/inner/doctor/switch/evaluation/status")
    EvaluationSwitchVO getEvaluationAndPennantSwitchStatus(@RequestParam("ucDoctorId") Long ucDoctorId);


    /**
     * 医生综合评价分页列表
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/doctor/synthesised/evaluation/getEvaluationList")
    PageResult<SynthesisedEvaluationVO> getEvaluationList(@RequestBody SynthesisedEvaluationRequest request);


    /**
     * 医生服务记录分页列表
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/doctor/service/record/getRecordList")
    PageResult<DoctorServiceRecordVO> getRecordList(@RequestBody DoctorServiceRecordRequest request);

    /**
     * 医生服务记录详情
     *
     * @param id
     * @return
     */
    @GetMapping("/inner/doctor/service/record/getDetailById")
    DoctorServiceRecordVO getDetailById(@RequestParam("id") Long id);

    @GetMapping("user/getDoctorInfoByName")
    @ApiOperation("根据医生ID获取医生信息")
    List<DoctorInfoVO> getDoctorInfoByName(@RequestParam("name") String name);
}
