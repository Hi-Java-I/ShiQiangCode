package com.naiterui.ehp.bs.cms.modules.represent.feign;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.crm.model.BDStaffVo;
import cn.strong.crm.model.UserRelationVo;
import cn.strong.crm.model.request.AddRelationRequest;
import com.naiterui.ehp.bs.cms.modules.represent.utils.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/huihui/bd")
@FeignClient(name = "binding", url = "${crm.baseUrl}", configuration = FeignConfig.class)
public interface IBindingFeignClient {

    @GetMapping("/manage/doctorListByBD")
    Result<Page<UserRelationVo>>  doctorListByBD( );

    @GetMapping("/erp/getLeavingBDStaff")
    Result<Page<BDStaffVo>>  getLeavingBDStaff();

    @PostMapping("/manage/batchDeleteDoctor")
    Result batchDeleteDoctor(@RequestBody List<Long> doctorList);

    @PostMapping("/manage/batchAddDoctor")
    Result batchAddDoctor(List<AddRelationRequest> addRelationRequests);

    @PostMapping("/manage/addDoctor")
    Result addDoctor(@RequestParam("bindUserId") Integer bindUserId,
                     @RequestParam("createdBy") Integer createdBy,
                     @RequestParam("ownerId") Integer ownerId,
                     @RequestParam("staffSn") String staffSn);

}
