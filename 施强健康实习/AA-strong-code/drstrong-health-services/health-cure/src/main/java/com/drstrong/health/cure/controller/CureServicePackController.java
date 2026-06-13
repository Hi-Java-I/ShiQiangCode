package com.drstrong.health.cure.controller;

import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.service.ICureServicePackService;
import com.drstrong.health.cure.vo.servicepack.CureDefaultServicePackVO;
import com.drstrong.health.cure.vo.servicepack.CureMyServicePackVO;
import com.drstrong.health.cure.vo.servicepack.CureReserveVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author xialiang
 * @Description
 * @date Created in 9:52 2021/9/7
 */
@RestController
@RequestMapping("/cure/service-pack")
@Api(tags = "服务包")
@Slf4j
public class CureServicePackController {
    @Autowired
    ICureServicePackService cureServicePackService;
    /**
     * 2.服务包内容展示
     * 1. 调用医生接口，获取医生信息
     * 2. 查询对应服务包id，联2张字典表查询服务信息
     */
    @ApiOperation(value = "服务包详情", httpMethod = "GET")
    @GetMapping(value = "/default")
    public CommonResponse<CureDefaultServicePackVO> getDefaultServicePack(@RequestParam("packId")Long packId){
        return cureServicePackService.getDefaultServicePack(packId);
    }

    /**
     * 4.我的权益
     * done
     */
    @ApiOperation(value = "我的权益", httpMethod = "GET")
    @GetMapping(value = "/my-service-pack")
    public CommonResponse<CureMyServicePackVO> myServicePackage(@RequestParam("packId")Long packId,
                                                                @RequestHeader(value = GlobalConstant.USER_ID_HEADER) Long userId){
        return cureServicePackService.myServicePackage(packId, userId);
    }
    /**
     * 5.预约接口
     * 预约成功推送消息
     *入参为用户填写信息及医生信息
     * @return
     */
    @ApiOperation(value = "预约提交", httpMethod = "POST")
    @PostMapping(value = "/reserve")
    public CommonResponse<Integer> reserve(@Validated  @RequestBody CureReserveVO cureReserveVO,
                                           @RequestHeader(value = GlobalConstant.USER_ID_HEADER) Long ucPatientId){
        log.info("收到预约信息：{}", cureReserveVO);
        cureReserveVO.setUcPatientId(ucPatientId);
        return cureServicePackService.reserve(cureReserveVO);
    }

}
