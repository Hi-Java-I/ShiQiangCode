package com.drstrong.health.datasync.controller;

import com.drstrong.health.datasync.service.supervision.TLSupervisionPlatformService;
import com.drstrong.health.product.model.response.result.ResultVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author huangpeng
 * @description TLSupervisionPlatformController
 * @since 2024/6/6
 */
@RestController
@RequestMapping("/inner/tl/supervision/platform")
public class TLSupervisionPlatformController {

    @Resource
    private TLSupervisionPlatformService tlSupervisionPlatformService;

    /**
     * 推送在线咨询信息
     *
     * @param consultIds 问诊ID
     */
    @PostMapping("/pushOnlineConsultation")
    public ResultVO<Void> pushOnlineConsultation(@RequestBody List<Long> consultIds) {
        tlSupervisionPlatformService.pushOnlineConsultation(consultIds);
        return ResultVO.success();
    }

    /**
     * 在线复诊信息
     *
     * @author liuqiuyi
     * @date 2024/7/6 10:53
     */
    @PostMapping("/pushOnlineCure")
    public ResultVO<Void> pushOnlineCure(@RequestBody List<Long> consultIds) {
        tlSupervisionPlatformService.pushOnlineCure(consultIds);
        return ResultVO.success();
    }

    /**
     * 推送在线处方信息
     *
     * @author liuqiuyi
     * @date 2024/7/6 10:53
     */
    @PostMapping("/pushOnlineRecom")
    public ResultVO<Void> pushOnlineRecom(@RequestBody List<Long> recomIds) {
        tlSupervisionPlatformService.pushOnlineRecom(recomIds);
        return ResultVO.success();
    }

    /**
     * 推送订单处方信息
     *
     * @author liuqiuyi
     * @date 2024/7/6 10:53
     */
    @PostMapping("/pushOnlineOrder")
    public ResultVO<Void> pushOnlineOrder(@RequestBody Set<String> orderSnList) {
        tlSupervisionPlatformService.pushOnlineOrder(orderSnList);
        return ResultVO.success();
    }
}
