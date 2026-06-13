package com.naiterui.ehp.bs.cms.modules.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.feign.EmrFeignClient;
import com.naiterui.ehp.bs.cms.modules.user.service.IPatientService;
import com.naiterui.ehp.bs.cms.modules.user.vo.PatientDetailsVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.PatientPageVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.patient.CancelPatientLogVo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;

@RestController
@Api(tags = "患者管理")
@Slf4j
@RequestMapping("/user")
public class PatientController extends AbstractController {

    @Autowired
    private IPatientService patientService;
    @Autowired
    private EmrFeignClient emrFeignClient;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private UcUserFacade ucUserFacade;

    /**
     * 列表
     */
    @ResponseBody
    @SysLog("患者列表")
    @GetMapping("/patient/list")
    @PreAuthorize("hasPermission(authenticated,'user:patient:list')")
    public ResponseEntity<PageVO<PatientPageVO>> list(PageParamsVO pageParamsVO, PatientPageVO patientPageVO) {
        PageVO<PatientPageVO> page = this.patientService.queryPage(pageParamsVO, patientPageVO);
        return ResponseEntity.ok(page);
    }

    @SysLog("患者详情")
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasPermission(authenticated,'user:patient:list')")
    public ResponseEntity<PatientDetailsVO> get(@PathVariable("patientId") Long patientId) {
        PatientDetailsVO patientDetailsVO = this.patientService.getPatientDetailsVO(patientId);
        return ResponseEntity.ok(patientDetailsVO);
    }

    @SysLog("病例列表")
    @GetMapping("/patient/case")
    @PreAuthorize("hasPermission(authenticated,'user:patient:list')")
    public ResponseEntity<Object> caseList(Long patientId, PageParamsVO pageParamsVO) throws BusinessException {
        return ResponseEntity.ok(this.emrFeignClient.patientCaseList(patientId, pageParamsVO.getPageNo(), pageParamsVO.getPageSize()));
    }

    @GetMapping("/patient/detail/simple")
    public Result<PatientVO> getSimplePatient(@NotNull(message = "患者用户中心id为空") Long ucPatientId) {
        log.info("根据患者用户中心id/id查询：{}", ucPatientId);
        return patientFacade.selectByUcUserId(ucPatientId);
    }

    @GetMapping("/cancelPatient")
    @PreAuthorize("hasPermission(authenticated,'user:patient:cancel')")
    public Result<Void> cancelPatient(@RequestParam("phone") String phone) {
        return ucUserFacade.cancelPatient(phone);
    }

    @GetMapping("/cancel-patient-log/page")
    @PreAuthorize("hasPermission(authenticated,'user:patient:cancel:log')")
    public Result<PageVO<CancelPatientLogVo>> cancelPatientLogPage(@RequestParam(value = "phone", required = false) String phone,
                                                               @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                                                               @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return Result.success(patientService.cancelPatientLogPage(phone, page, pageSize));
    }

    @GetMapping("/getByMobile")
    @PreAuthorize("hasPermission(authenticated,'user:patient:getByMobile')")
    public Result<PatientVO> getByMobile(@RequestParam("mobile") String mobile) {
        return patientFacade.selectPatientInfoByPhone(mobile);
    }
}
