package com.naiterui.ehp.bs.cms.modules.healthmall.servicePackage;

import com.drstrong.health.product.model.request.product.PostDiagnosisServicesQueryReq;
import com.drstrong.health.product.model.request.product.SaveOrUpdatePostDiagnosisServicesReq;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.servicePackage.PostDiagnosisServiceVO;
import com.drstrong.health.product.model.response.servicePackage.PostDiagnosisServicesVO;
import com.drstrong.health.product.remote.api.servicePackage.PostDiagnosisServicesRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author huangpeng
 * @description PostDiagnosisServicesControler
 * @since 2025/1/8
 */
@RestController
@RequestMapping("/auth/postDiagnosisServices")
public class PostDiagnosisServicesControler {

    @Resource
    private PostDiagnosisServicesRemoteApi postDiagnosisServicesRemoteApi;

    @PreAuthorize("hasPermission(authenticated,'postDiagnosisServices:detail')")
    @GetMapping({"/detail"})
    public ResultVO<PostDiagnosisServicesVO> detail(@RequestParam("id") Long id) {
        return postDiagnosisServicesRemoteApi.detail(id);
    }

    @PreAuthorize("hasPermission(authenticated,'postDiagnosisServices:saveOrUpdate')")
    @PostMapping({"/saveOrUpdate"})
    public ResultVO<Void> saveOrUpdate(@RequestBody @Valid SaveOrUpdatePostDiagnosisServicesReq saveOrUpdatePostDiagnosisServicesReq) {
        JwtUser user = UserUtils.getUser();
        saveOrUpdatePostDiagnosisServicesReq.setOperatorId(user.getId());
        return postDiagnosisServicesRemoteApi.saveOrUpdate(saveOrUpdatePostDiagnosisServicesReq);
    }

    @PreAuthorize("hasPermission(authenticated,'postDiagnosisServices:pageQuery')")
    @PostMapping({"/pageQuery"})
    public ResultVO<PageVO<PostDiagnosisServiceVO>> pageQuery(@RequestBody PostDiagnosisServicesQueryReq postDiagnosisServicesQueryReq) {
        return postDiagnosisServicesRemoteApi.pageQuery(postDiagnosisServicesQueryReq);
    }

    @PreAuthorize("hasPermission(authenticated,'postDiagnosisServices:list')")
    @PostMapping({"/list"})
    public ResultVO<List<PostDiagnosisServiceVO>> list(@RequestBody PostDiagnosisServicesQueryReq postDiagnosisServicesQueryReq) {
        return postDiagnosisServicesRemoteApi.list(postDiagnosisServicesQueryReq);
    }

    @PreAuthorize("hasPermission(authenticated,'postDiagnosisServices:updateStatus')")
    @GetMapping({"/updateStatus"})
    public ResultVO<Void> updateStatus(@RequestParam("id") Long id, @RequestParam("status") Integer status) {
        return postDiagnosisServicesRemoteApi.updateStatus(id, status);
    }

}
