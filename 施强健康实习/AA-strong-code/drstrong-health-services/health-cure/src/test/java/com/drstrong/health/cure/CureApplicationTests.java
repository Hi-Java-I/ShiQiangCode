package com.drstrong.health.cure;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.common.vo.PatientDoctorConsultInfoVO;
import com.drstrong.health.cure.constants.RedisConstant;
import com.drstrong.health.cure.dto.ConsultOrderQueryDTO;
import com.drstrong.health.cure.dto.CureConsultDTO;
import com.drstrong.health.cure.dto.CureConsultOrderDTO;
import com.drstrong.health.cure.dto.DoctorChargeDTO;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.enums.CureServiceEnum;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.service.ICureConsultOrderService;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.ICureServicePackService;
import com.drstrong.health.cure.service.IDrMessageConsultChargeService;
import com.drstrong.health.cure.service.impl.CureServicePackOrderServiceImpl;
import com.drstrong.health.cure.vo.consult.ConsultInfoVO;
import com.drstrong.health.cure.vo.consult.ConsultOrderListVO;
import com.drstrong.health.cure.vo.consult.CureConsultListVO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

import java.util.*;
import java.util.concurrent.TimeUnit;

@SpringBootTest
class CureApplicationTests {

    @Autowired
    ICureConsultService iCureConsultService;
    @Autowired
    RedisTemplate<String, Object> redisTemplate;
    @Autowired
    RocketMQTemplate rocketMQTemplate;
    @Autowired
    CureServicePackOrderServiceImpl cureServicePackOrderService;
    @Autowired
    PatientFeign patientFeign;
    @Autowired
    ICureConsultOrderService orderService;

    @Autowired
    PayFeign payFeign;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    IDrMessageConsultChargeService chargeService;

    @Autowired
    DoctorFacade doctorFacade;

    @Autowired
    ICureServicePackService iCureServicePackService;

    @Test
    void saveConsult() {
        CureConsult consult = CureConsult.builder().consultType(1).consultStatus(0).creatorType(1).doctorId(2221L).patientId(333332L)
                .free(0).price(123).groupId("ste").startTime(new Date()).endTime(new Date()).createdBy(1L).changedBy(2L).build();
        iCureConsultService.save(consult);
        System.out.println(consult.getId());
    }
    @Test
    void testResdis(){
        redisTemplate.opsForHash().put(RedisConstant.CONSULT_EXIST_PREFIX,"22",22);

        Object o = redisTemplate.opsForHash().get(RedisConstant.CONSULT_EXIST_PREFIX, "22");

        HashMap<String, Object> map = new HashMap<>();
        redisTemplate.opsForHash().putAll(RedisConstant.CONSULT_EXIST_PREFIX,map);
        Object li = redisTemplate.opsForHash().get(RedisConstant.CONSULT_EXIST_PREFIX, "li");
        System.out.println(li);
    }

    @Test
    void testRocketMq(){
        ConsultCureMqMsg consultCureMqMsg = ConsultCureMqMsg.builder().consultId(123000000000L).build();
        Message<ConsultCureMqMsg> message = MessageBuilder.withPayload(consultCureMqMsg).build();
        //发送目标，格式是topic:tag
        String delayMsg30Topic = "topic_patient_24h_no_paid";
        String destination = String.format("%s:%s", delayMsg30Topic, "*");
        // RocketMQ不支持任意时间的延时，默认支持以下几个固定的延时等级，如1m就用5表示，10s用3表示
        // 1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
//        rocketMQTemplate.syncSend(destination, message, 3000, 1);
        rocketMQTemplate.send(destination, message);
    }

    @Test
    void testServiceOrder(){
        cureServicePackOrderService.updateOrder(36L, 2L, 1L, 120, new Date());
    }

    @Test
    void testLogicDeleteConsult(){
        iCureConsultService.getById(1436190660000309250L);
    }

    @Test
    public void testPushMsgToWX() {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("patientId", 1000831);
        paramMap.put("reserveId", "T2109170002222");
        paramMap.put("mobile", "13544465897");
        paramMap.put("reserveDate", "2021-09-27 20:16:11");
        paramMap.put("reserveStatus", "预约成功");
        patientFeign.messagePublishToWX(2,9, JSON.toJSONString(paramMap));
    }

    @Test
    void getConsultInfo(){
        CommonResponse<ConsultInfoVO> cosultInfo = iCureConsultService.getConsultInfo(6023941L, 6023929L);
        System.out.println(cosultInfo);
    }

    @Test
    void startConsult(){
        CureConsultDTO cureConsultDTO = new CureConsultDTO();
        cureConsultDTO.setConsultType(0);
        cureConsultDTO.setGroupId(String.valueOf(159775163744257L));
//        cureConsultDTO.setDoctorId(6023941L);
//        cureConsultDTO.setPatientId(6024342L);
        cureConsultDTO.setDoctorName("张三");
        iCureConsultService.startConsult(cureConsultDTO);
    }

    @Test
    void listOrder(){
        ConsultOrderQueryDTO queryDTO = new ConsultOrderQueryDTO();
//        queryDTO.setOrderNo("0021585805308639000000000672");
//        queryDTO.setAgencyId(1);
        queryDTO.setOrderBy("desc");
//        queryDTO.setOrderStatus(0);
        queryDTO.setOrderByField("pay_time");
//        queryDTO.setCreatedStartTime("2021-10-15");
//        queryDTO.setCreatedEndTime("2021-10-15");

        queryDTO.setPayStartTime("2021-10-15");
        queryDTO.setPayEndTime("2021-10-15");
       PageResult<ConsultOrderListVO> result = orderService.listConsultOrder(1, 10, queryDTO);
        System.out.println(result);
    }

    @Test
    void unblock(){
        //解除患者禁言
        Long patientId = 6024342L;
        String groupId = "159775163744257";
        CommonResponse<Void> voidCommonResponse = imServiceApi.unblockUserSendMsgToGroup(patientId, groupId);
        System.out.println(voidCommonResponse);

    }
    @Test
    void genOrderNumber(){
        ResponseVO<Map<String, String>> orderSn = payFeign.getOrderSn(2);
        System.out.println(orderSn);
    }
    @Test
    void getDoctorFee(){
//        SimpleConsultChargeVO doctorFee = chargeService.getDoctorFeeByUcUserId(6023941L, 2222L);
//        System.out.println(doctorFee);
    }

    @Test
    void createOrderAndPay(){
        CureConsultOrderDTO cureConsultOrderDTO = new CureConsultOrderDTO();
//        CommonResponse<UnifiedOrderResultBO> consultOrderAndPay = orderService.createConsultOrderAndPay(cureConsultOrderDTO);
//        System.out.println(consultOrderAndPay);
    }

    @Test
    void getDoctorInfo(){
        ArrayList<Long> longs = new ArrayList<>();
        longs.add(6023941L);
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(longs);
        System.out.println(listResult);
    }
    @Test
    void setDoctorPatientCharge(){
        DoctorChargeDTO chargeDTO = new DoctorChargeDTO();
        chargeDTO.setDoctorId(1001160L);
//        chargeDTO.setPatientIds(Arrays.asList(1000071L, 1000771L));
        chargeDTO.setPatientIds(Arrays.asList(100076411L));
        chargeDTO.setPrice(6677);
        CommonResponse response = chargeService.setDoctorPatientCharge(chargeDTO);
        System.out.println(response);
    }


    @Test
    void setDoctorGlobalCharge(){
        CommonResponse response = chargeService.setDoctorGlobalCharge(1001159L, 2233);
        System.out.println(response);
    }

    @Test
    void testRocketMq2(){
        Message<String> message = MessageBuilder.withPayload("你好aaaaaaaaaaaa22")
                .setHeader(RocketMQHeaders.KEYS,"主键id")
                .build();
        //发送目标，格式是topic:tag
        String testTopic = "TestTopic";
        String destination = String.format("%s:%s", testTopic, "*");
        rocketMQTemplate.send(destination, message);
    }

    @Test
    void getDoctorFeeByUcUserId(){
//        SimpleConsultChargeVO doctorFee = chargeService.getDoctorFeeByUcUserId(6023941L, 6023941L);
//        System.out.println(doctorFee);
    }
    @Test
    void getConsultStatusByDoctorAndPatient(){
//        CommonResponse<List<PatientDoctorConsultInfoVO>> response = iCureConsultService.getConsultInfoByDoctorAndPatient(6024342L, Arrays.asList(6023929L,6023942L,6023860L));
        CommonResponse<List<PatientDoctorConsultInfoVO>> response = iCureConsultService.getConsultInfoByDoctorAndPatient(6025511L, Arrays.asList(6023861L,6023941L));
        System.out.println(response);
    }

    @Test
    void doctorCloseConsult(){
        CommonResponse response = iCureConsultService.doctorCloseConsult(1442746787235467266L);
        System.out.println(response);
    }

    @Test
    void detail(){
        CommonResponse response = iCureConsultService.detail(1442764336320843777L);
        System.out.println(response);
    }

    @Test
    void servicePackIsC(){
        Long aLong = iCureServicePackService.serviceIsAvailable(6024303L, 6023861L, null, CureServiceEnum.ONLINE_COMM);
        System.out.println(aLong);
    }

    @Test
    void testQ(){
        LambdaQueryWrapper<CureConsult> lastConsultWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, 6023941L)
                .eq(CureConsult::getPatientId, 6023939L)
                .orderByDesc(CureConsult::getStartTime)
                .last("limit 1");
        List<CureConsult> cureConsults = iCureConsultService.list(lastConsultWrapper);
        System.out.println(cureConsults);
    }

    @Test
    void testRQ(){
        redisTemplate.opsForValue().set("aa",20, 20, TimeUnit.SECONDS);

        Long aa = redisTemplate.getExpire("aa", TimeUnit.SECONDS);

        System.out.println(aa);
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        Long aa2 = redisTemplate.getExpire("aa", TimeUnit.SECONDS);
        System.out.println(aa2);

        redisTemplate.expire("aa", 20, TimeUnit.SECONDS);
        Long aa3 = redisTemplate.getExpire("aa", TimeUnit.SECONDS);
        System.out.println(aa3);
    }
}
