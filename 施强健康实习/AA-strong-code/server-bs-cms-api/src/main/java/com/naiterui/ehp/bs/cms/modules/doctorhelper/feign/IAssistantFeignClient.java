package com.naiterui.ehp.bs.cms.modules.doctorhelper.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.dto.DoctorHelperDTO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.request.DoctorHelperRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("inner/doctor/helper")
@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface IAssistantFeignClient {

    @PostMapping("/saveOrUpdate")
    @ApiOperation(value = "注册/编辑辅助账号")
    CommonResponse<Void> saveOrUpdateDoctorHelper(@RequestBody @Validated DoctorHelperDTO dto) throws BusinessException;


    @PostMapping("/page/list")
    @ApiOperation(value = "医生辅助账号分页")
    CommonResponse<PageResult<DoctorHelperInfoVO>> doctorHelperPageList(@RequestBody DoctorHelperRequest request);

}
