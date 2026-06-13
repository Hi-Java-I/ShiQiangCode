package com.naiterui.ehp.bs.emr.controller.sharecase;


import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.emr.dto.request.ShareDiseaseCaseRequest;
import com.naiterui.ehp.bs.emr.service.IShareDiseaseCaseService;
import com.naiterui.ehp.bs.emr.vo.ShareDiseaseCaseVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import javax.validation.Valid;

@RestController
@RequestMapping("/share-disease-case")
@Api(tags = "分享病例")
@Slf4j
public class ShareDiseaseCaseController {
    @Autowired
    private IShareDiseaseCaseService shareDiseaseCaseService;

    @ApiOperation(value = "保存并发送病例")
    @PostMapping("/save")
    public Result<Void> saveAndSend(@RequestBody @Valid ShareDiseaseCaseRequest request) {
        log.info("保存并发送病例, param={}", request);
        return shareDiseaseCaseService.saveAndSend(request);
    }

    @ApiOperation(value = "查看分享病历")
    @GetMapping("/detail")
    public Result<ShareDiseaseCaseVO> detail(@RequestParam("shareDiseaseCaseId") Long shareDiseaseCaseId) {
        return shareDiseaseCaseService.detail(shareDiseaseCaseId);
    }

}
