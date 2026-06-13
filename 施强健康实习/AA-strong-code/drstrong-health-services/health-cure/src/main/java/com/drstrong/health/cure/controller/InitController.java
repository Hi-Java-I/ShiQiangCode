package com.drstrong.health.cure.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.service.InitService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * <p>
 * 问诊 前端控制器
 * </p>
 *
 * @author lixing
 * @since 2021-09-05
 */

@RestController
@RequestMapping("/cure/init")
@Api(tags = "问诊")
public class InitController {

    @Autowired
    private InitService initService;


    /**
     * 问诊记录添加互联网医院属性，处理旧数据
     *
     * @param consultId 批量处理前，使用一条数据测试
     * @param deadline 处理该日期以前的数据
     * @param limit 每次处理多少条
     * @return {@link CommonResponse}
     * @author lx
     * @date 2022/5/27 15:11
     */
    @RequestMapping("/repairConsultInternetHospital")
    public CommonResponse repairConsultInternetHospital(@RequestParam(required = false, value = "consultId") Long consultId,
                                                        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date deadline,
                                                        @RequestParam(required = false, defaultValue = "500") Integer limit) {
        return initService.repairConsultInternetHospital(consultId, deadline, limit);
    }

    @RequestMapping("/repairConsultData")
    public CommonResponse repairConsultData(@RequestParam(required = false, value = "consultId") Long consultId) {
        return initService.repairConsultData(consultId);
    }

    @RequestMapping("/refund")
    public CommonResponse refundConsultData(@RequestParam(value = "orderNos") String orderNos) {
        return initService.refundConsultData(orderNos);
    }

    @PostMapping("/reserve/cure/repair")
    public CommonResponse reserveCureRepair() {
        return initService.reserveCureRepair();
    }

    @RequestMapping("/reserveRelationInit")
    public CommonResponse<Long> reserveRelationInit() {
        return initService.reserveRelationInit();
    }

//    @PostMapping("/cureConsult")
//    @ApiOperation(value = "初始化问诊表", httpMethod = "POST")
//    public CommonResponse batchInitCureConsult() {
//        if(!checkPermission()) {
//            return CommonResponse.fail("没有权限");
//        }
//        return initService.batchInitCureConsult();
//    }

//    private boolean checkPermission() {
//        // 2021-10-16 10:00:00   超过这个时间就不让用了
////        return System.currentTimeMillis() - 1634349600000L < 0;
//        //2021-10-18 12:00:00 1634529600000
//        return System.currentTimeMillis() - 1634529600000L < 0;
//    }
//
//    @PostMapping("/handleRedis")
//    @ApiOperation(value = "处理未成功存入redis的问诊", httpMethod = "POST")
//    public CommonResponse handleRedis() {
//        return initService.handleRedis();
//    }
//
//
//    @PostMapping("/handleWrongPrice")
//    @ApiOperation(value = "处理未成功存入redis的问诊", httpMethod = "POST")
//    public CommonResponse handleWrongPrice() {
//        return initService.handleWrongPrice();
//    }
}
