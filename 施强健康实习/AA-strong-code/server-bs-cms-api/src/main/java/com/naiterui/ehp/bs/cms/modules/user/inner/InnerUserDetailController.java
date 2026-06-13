package com.naiterui.ehp.bs.cms.modules.user.inner;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.bo.doctor.DoctorAuditParamBO;
import com.naiterui.ehp.bp.bo.doctor.DoctorInfoParamBO;
import com.naiterui.ehp.bp.bo.doctor.RecordParamAuditBO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.service.ICityService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ExistFailureReasonsBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ModifyReson;
import com.naiterui.ehp.bs.cms.modules.user.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorDetailsVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorPageVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.StandardDictVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Api(tags = "医生管理")
@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping("/inner/user/doctor")
public class InnerUserDetailController {


    @Autowired
    private final IDoctorService doctorService;

    @Autowired
    private IUserService userService;

    /**
     * 批量根据医生id获取医生信息
     */
    @SysLog("批量根据医生id获取医生信息")
    @GetMapping("/doctorList")
    public List<DoctorPageVO> doctorList(@RequestParam("list") List<Long> list) {
        List<DoctorPageVO> page = this.doctorService.innerList(list);
        return page;
    }

    /**
     * 批量获取cms用户姓名
     */
    @SysLog("批量获取cms用户姓名")
    @GetMapping("/userList")
    public List<User> userList(@RequestParam("list") List<Long> list) {
        List<User> page = this.userService.userList(list);
        return page;
    }


}
