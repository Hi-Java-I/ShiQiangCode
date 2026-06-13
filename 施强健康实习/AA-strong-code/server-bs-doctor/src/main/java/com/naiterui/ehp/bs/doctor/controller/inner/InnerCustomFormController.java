package com.naiterui.ehp.bs.doctor.controller.inner;

import cn.strong.common.base.Result;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.INewImService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName InnerCustomFormController
 * @Description
 * @Author xuchenkang
 * @Date 2025/7/30 15:29
 */
@RequestMapping("/inner/cure/survey")
@RestController
@Slf4j
public class InnerCustomFormController {
    @Autowired
    private INewImService imService;

    /**
     * 发送量表
     *
     * @param request
     * @return
     */
    @PostMapping("/saveForThirdParty")
    public Result<CustomFormFillThirdPartyResponse> saveForThirdParty(@RequestBody CustomFormFillThirdPartyRequest request) {
        return Result.ok(imService.saveForThirdParty(request));
    }
}
