package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.common.response.BannerInfoResponse;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.app.service.BannerService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/10 17:15
 */
@RequestMapping("/inner/banner")
@RestController
public class InnerBannerController {


    @Resource
    private BannerService bannerService;


    @PostMapping("/listByIds")
    public ResponseVO<List<BannerInfoResponse>> listByIds(@RequestBody List<Long> ids) {
        return PublicService.returnResponseVO(bannerService.listByIds(ids));
    }

}
