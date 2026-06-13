package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.enums.WorkOrderTypeEnum;
import com.drstrong.health.assistant.feign.HealthDoctorFeignClient;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.service.IDaDoctorAssistantService;
import com.drstrong.health.assistant.strategy.generateOrder.impl.MedicationSignImpl;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.Sequence;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
@Api(tags = "工单")
@Slf4j
public class TestController {


    @Autowired
    private MedicationSignImpl medicationSign;

    @Resource
    HealthDoctorFeignClient healthDoctorFeignClient;
    @Resource
    IDaDoctorAssistantService daDoctorAssistantService;

    @GetMapping("/test")
    @ApiOperation(value = "待办工单工单状态")
    public void orderStatusList() {

        GenerateOrderRequest request = new GenerateOrderRequest();
         request.setDoctorId(1001302l);
        request.setUcDoctorId(6029326l);
        request.setPatientId(100076885l);
        request.setBusinessId("R016822041900002");
        request.setEventId("DrugReceipt");
        request.setDoctorId(null);
        medicationSign.generateOrder(request);
    }

    @GetMapping("/testBindingCount")
    public Long testBindingCount(Long doctorId){
        Long count=healthDoctorFeignClient.bindingCount(doctorId);
        System.out.println(count);
        return count;
    }

    @GetMapping("/testQueryUcUserInfoId")
    public Map<Long,Long> queryUcUserInfoId(Long[] doctorIds){
        List<Long> doctorIdList=new ArrayList<>();
        doctorIdList.add(23491L);
        doctorIdList.add(23917L);
        doctorIdList.add(1665L);
        doctorIdList.add(1332L);
        if(doctorIds!=null){
            List<Long> list= Arrays.asList(doctorIds);
            doctorIdList.addAll(list);
        }
        Map<Long,Long> map=healthDoctorFeignClient.queryUcUserInfoId(doctorIdList);
        return map;
    }

    @GetMapping("/test2")
    public Boolean test2(Long doctorId){
        Long ucUserId=healthDoctorFeignClient.bindingCount(doctorId);
        if(ucUserId==null){
            return false;
        }
        //查询销售是否可用
        DaDoctorAssistantVO daDoctorAssistantVo = daDoctorAssistantService.queryDoctorAssistantByUserId(ucUserId);
        if(daDoctorAssistantVo == null){
            return false;
        }
        return WorkOrderTypeEnum.BD_ASSISTANT.getWorkOrderType().equals(daDoctorAssistantVo.getWorkOrderType());
    }

    @GetMapping("/test/getWorkId")
    public Long testGetWorkId(){
        long datacenterId = Sequence.getDatacenterId(-1L ^ (-1L << 5L));
        long maxWorkerId = Sequence.getMaxWorkerId(datacenterId, -1L ^ (-1L << 5L));
        log.info("获取获取requestId-datacenterId：{}，maxWorkerId：{}",datacenterId,maxWorkerId);
        long id = IdWorker.getId();
        log.info("获取requestId：{}",id);
        return id;
    }
}
