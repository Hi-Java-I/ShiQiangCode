package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.DoctorServiceRecordRequest;
import com.drstrong.health.common.vo.evaluation.DoctorServiceRecordVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.service.IDrServiceRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


/**
 * @author zzw
 */
@Slf4j
@RequestMapping("inner/doctor/service/record")
@RestController
public class InnerServiceRecordController {

    @Resource
    private IDrServiceRecordService serviceRecordService;

    /**
     * 医生综合评价分页列表
     */
    @PostMapping("/getRecordList")
    public PageResult<DoctorServiceRecordVO> getEvaluationList(@RequestBody DoctorServiceRecordRequest request) throws BusinessException {
        PageResult<DoctorServiceRecordVO> result = serviceRecordService.getServiceRecordList(request);
        return result;
    }

    /**
     * 医生综合评价详情
     */
    @GetMapping("/getDetailById")
    public ResponseVO<DoctorServiceRecordVO> getDetailById(@RequestParam("id") Long id) throws BusinessException {
        DoctorServiceRecordVO result = serviceRecordService.getDetailById(id);
        return PublicService.returnResponseVO(result);
    }
}
