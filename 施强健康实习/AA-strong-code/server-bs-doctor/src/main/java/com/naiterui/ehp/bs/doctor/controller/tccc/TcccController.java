package com.naiterui.ehp.bs.doctor.controller.tccc;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.tccc.response.TcccSeatVO;
import com.naiterui.ehp.bs.doctor.service.tccc.TcccService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 虚拟电话controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:28 2025/11/10
 * @description ：虚拟电话controller
 */
@RestController
@RequestMapping(value = "/tccc")
public class TcccController {

    @Resource
    private TcccService tcccService;

    /**
     * 获取tccc坐席信息
     * @return
     */
    @GetMapping(value = "/info")
    public Result<TcccSeatVO> getTcccInfo() {
        return Result.success(tcccService.getTcccInfo());
    }

}
