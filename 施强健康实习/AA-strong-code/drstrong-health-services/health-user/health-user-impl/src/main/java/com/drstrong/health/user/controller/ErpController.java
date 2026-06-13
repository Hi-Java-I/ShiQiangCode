package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ErpFacade;
import com.drstrong.health.user.dto.StaffInfoDTO;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.vo.erp.ErpDepartmentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/user/erp")
public class ErpController implements ErpFacade {

    @Resource
    private IErpService erpService;

    @Override
    public Result<List<ErpDepartmentVO>> getWholeDepartmentTree() {
        return Result.success(erpService.getWholeDepartmentTree());
    }

    @Override
    public Boolean getIsGrassrootsEmployee(String erpId) {
        log.info("判断员工是否为基层员工，erpId：{}", erpId);
        Boolean isGrassrootsEmployee = this.erpService.getIsGrassrootsEmployee(erpId);
        return  isGrassrootsEmployee ;
    }

    @Override
    @Deprecated
    public Map<String, StaffInfoDTO> baseInfoList(List<String> staffSnList) {
        log.info("baseInfoList，staffSnList：{}", staffSnList);
        return erpService.baseInfoList(staffSnList);
    }

    @Override
    public Map<String, StaffInfoDTO> newBaseInfoList(List<String> staffSnList) {
        log.info("newBaseInfoList，staffSnList：{}", staffSnList);
        return erpService.baseInfoList(staffSnList);
    }
}
