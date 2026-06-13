package com.naiterui.ehp.bs.cms.modules.doctorList.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.doctorList.dto.DoctorListDTO;
import com.naiterui.ehp.bs.cms.modules.doctorList.feign.IDoctorAssistantFeignClient;
import com.naiterui.ehp.bs.cms.modules.doctorList.vo.DoctorListCountVO;
import com.naiterui.ehp.bs.cms.modules.doctorList.vo.DoctorListLogVO;
import com.naiterui.ehp.bs.cms.modules.doctorList.vo.DoctorPageVO;
import com.naiterui.ehp.bs.cms.modules.evaluation.feign.IDoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/doctorList")
@Api(tags = "医生黑白名单列表")
public class DoctorListController {

    @Autowired
    private IDoctorAssistantFeignClient doctorAssistantFeignClient;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @PostMapping("/add")
    @ApiOperation(value = "新增名单")
    public CommonResponse<Void> addList(@RequestBody @Valid DoctorListDTO request) throws BusinessException {
        JwtUser user = UserUtils.getUser();
        request.setOperationId(user.getId());
        return doctorAssistantFeignClient.addList(request);
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除名单")
    public CommonResponse<Void> delete(@RequestBody @Valid DoctorListDTO request) throws BusinessException {
        JwtUser user = UserUtils.getUser();
        request.setOperationId(user.getId());
        return doctorAssistantFeignClient.delete(request);
    }


    @GetMapping("/doctorPageList")
    @ApiOperation(value = "医生信息列表")
    public CommonResponse<Page<DoctorPageVO>> doctorPageList(DoctorListDTO request) throws BusinessException {
        Integer pageSize = request.getPageSize();
        Integer currPage = request.getCurrPage();
        if (Objects.isNull(pageSize) || Objects.isNull(currPage)) {
            throw new com.drstrong.health.common.exception.BusinessException("分页参数不得为空");
        }
        Ensure.that(request.getListType()).isNotNull().orThrowBusinessException("名单类型不得为空");
        return doctorAssistantFeignClient.doctorPageList(request);
    }

    @GetMapping("/logPageList")
    @ApiOperation(value = "日志信息列表")
    public CommonResponse<Page<DoctorListLogVO>> logPageList(DoctorListDTO request) throws BusinessException {
        Integer pageSize = request.getPageSize();
        Integer currPage = request.getCurrPage();
        if (Objects.isNull(pageSize) || Objects.isNull(currPage)) {
            return CommonResponse.fail("分页参数不得为空");
        }
        if(request.getListType()==null){
            return CommonResponse.fail("名单类型不得为空");
        }
        return doctorAssistantFeignClient.logPageList(request);
    }

    @GetMapping("/doctorCountList")
    @ApiOperation(value = "获取医生黑白名单统计")
    public CommonResponse<List<DoctorListCountVO>> doctorCountList() throws BusinessException {
        return doctorAssistantFeignClient.doctorCountList();
    }

    @GetMapping("/getDoctorInfoByName")
    @ApiOperation(value = "根据姓名模糊搜索医生列表")
    public Result<List<DoctorInfoVO>> getDoctorInfoByName(@RequestParam("name") String name) {
        return Result.success(doctorFeignClient.getDoctorInfoByName(name));
    }

}
