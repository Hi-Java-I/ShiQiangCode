package com.drstrong.health.cure.controller.api;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.cure.dto.CureServicePackModelDTO;
import com.drstrong.health.cure.service.ICureServicePackService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author xialiang
 * @Description
 * @date Created in 14:35 2021/9/7
 */
@RestController
@RequestMapping("/cure/api")
@Api(tags = "我的医生列表接口")
public class PatientApi {
    @Autowired
    ICureServicePackService cureServicePackService;
    /**
     * 1. 获取对应医生服务包信息 供患者端调用
     *1. 查询服务包列表
     * 2. 查询患者是否有购买的服务包
     * 3. 标记出已购买的服务包
     * 4. 返回
     * 服务包名称
     * 服务包字典id
     */
    @GetMapping(value = "my-doctor/service-packet-batch")
    public CommonResponse<Map<Integer, List<CureServicePackModelDTO>>> checkServiceOn(@RequestParam("hospitalIdList") List<Integer> hospitalIdList, @RequestParam("patientUserId") Long patientUserId){
        return cureServicePackService.checkServiceOn(hospitalIdList, patientUserId);
    }
}
