package com.naiterui.ehp.bs.cms.modules.healthmall.servicePackage;

import com.drstrong.health.product.model.request.product.SaveOrUpdateServicePackageReq;
import com.drstrong.health.product.model.request.product.ServicePackageQueryReq;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageVO;
import com.drstrong.health.product.remote.api.servicePackage.ServicePackageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * @author huangpeng
 * @description ServicePackageController
 * @since 2025/1/8
 */
@RestController
@RequestMapping("/auth/servicePackage")
public class ServicePackageController {

    @Resource
    private ServicePackageRemoteApi servicePackageRemoteApi;

    @PreAuthorize("hasPermission(authenticated,'servicePackage:detail')")
    @GetMapping({"/detail"})
    public ResultVO<ServicePackageDetailVO> detail(@RequestParam("servicePackageCode") String servicePackageCode) {
        return servicePackageRemoteApi.detail(servicePackageCode);
    }

    @PreAuthorize("hasPermission(authenticated,'servicePackage:saveOrUpdate')")
    @PostMapping({"/saveOrUpdate"})
    public ResultVO<Void> saveOrUpdate(@RequestBody @Valid SaveOrUpdateServicePackageReq servicePackageReq) {
        JwtUser user = UserUtils.getUser();
        servicePackageReq.setOperatorId(user.getId());
        return servicePackageRemoteApi.saveOrUpdate(servicePackageReq);
    }

    @PreAuthorize("hasPermission(authenticated,'servicePackage:updateStatus')")
    @GetMapping({"/updateStatus"})
    public ResultVO<Void> updateStatus(@RequestParam("servicePackageCode") String servicePackageCode, @RequestParam("status") Integer status) {
        return servicePackageRemoteApi.updateStatus(servicePackageCode, status, UserUtils.getUser().getId());
    }

    @PreAuthorize("hasPermission(authenticated,'servicePackage:pageQuery')")
    @PostMapping({"/pageQuery"})
    public ResultVO<PageVO<ServicePackageVO>> pageQuery(@RequestBody ServicePackageQueryReq servicePackageQueryReq) {
        return servicePackageRemoteApi.pageQuery(servicePackageQueryReq);
    }
}
