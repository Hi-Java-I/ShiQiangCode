package com.drstrong.health.cure;

import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.cure.config.RocketMqDelayLevelProperties;
import com.drstrong.health.cure.dto.ConsultOrderQueryDTO;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.service.ICureConsultOrderService;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.ICureServicePackService;
import com.drstrong.health.cure.service.IDrMessageConsultChargeService;
import com.drstrong.health.cure.service.handler.ImMessageHandler;
import com.drstrong.health.cure.service.handler.MqMessageHandler;
import com.drstrong.health.cure.service.impl.CureServicePackOrderServiceImpl;
import com.drstrong.health.cure.util.JacksonUtils;
import com.drstrong.health.cure.util.PropertiesHolderUtils;
import com.drstrong.health.cure.vo.consult.*;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.api.DoctorFacade;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

@SpringBootTest
class MyTests {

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

    @Autowired
    ImMessageHandler imMessageHandler;
    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    RocketMqDelayLevelProperties rocketMqDelayLevelProperties;

    @Value("${health.cure.rocketmq.topic.doctor_not_accept_consult_after_47h}")
    private String _47hDoctorNotAcceptTopic;


    @Test
    void clearDirtyData() {
//        LambdaQueryWrapper<CureConsult> eq = Wrappers.<CureConsult>lambdaQuery()
//                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING);
//        List<CureConsult> list = iCureConsultService.list(eq);
//
//        list.forEach(cureConsult -> {
//            String consultKey = RedisKeyGenerator.genConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId());
//            if (redisTemplate.hasKey(consultKey)) {
//                System.out.println("删除key：" +consultKey);
//                redisTemplate.delete(consultKey);
//            } else {
//                System.out.println("不存在该key：" + consultKey);
//            }
//            LambdaUpdateWrapper<CureConsult> set = Wrappers.<CureConsult>lambdaUpdate().eq(CureConsult::getId, cureConsult.getId())
//                    .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.FINISHED);
//            boolean update = iCureConsultService.update(set);
//
//            System.out.println("更新结果" + update);
//        });
//        List<CureConsult> rest = iCureConsultService.list(eq);
//        System.out.println(rest);
    }

    @Test
    void batchCountConsultByDoctorIdAndPatientId(){
        List<DoctorPatientConsultInfoVO> param = new ArrayList<>();
        DoctorPatientConsultInfoVO vo = new DoctorPatientConsultInfoVO();
        vo.setDoctorId(1001101l);
        vo.setPatientId(100076418L);
        param.add(vo);
        CommonResponse<List<DoctorPatientConsultInfoVO>> listCommonResponse = iCureConsultService.batchCountConsultByDoctorIdAndPatientId(param);
        System.out.println(listCommonResponse);
    }

    @Test
    void getDoctorFeeByUcId(){
        SimpleConsultChargeVO doctorFeeByUcId = chargeService.getDoctorFeeByUcId(6023941L,6023899L);
        System.out.println(doctorFeeByUcId);
    }


    @Test
    void getConsultInfo(){
        CommonResponse<ConsultInfoVO> consultInfo = iCureConsultService.getConsultInfo(6023944L, 6023927L);
        System.out.println(consultInfo);
    }

    @Test
    void consultDetail(){
        CommonResponse<CureConsultDetailVO> detail = iCureConsultService.detail(1449728194155433985L);
        System.out.println(detail);
    }

    @Test
    void listOrder(){
        ConsultOrderQueryDTO queryDTO = new ConsultOrderQueryDTO();
        queryDTO.setUserId(6023939L);
        queryDTO.setOrderNo("0021585805308639000000000672");
        queryDTO.setOrderStatus(2);
        queryDTO.setAgencyId(2);
        queryDTO.setPayStatus(6);
        queryDTO.setCreatedStartTime("2021-09-10");
        queryDTO.setCreatedEndTime("2021-10-21");
        queryDTO.setPayStartTime("2009-09-10");
        queryDTO.setPayEndTime("2099-12-30");
        PageResult<ConsultOrderListVO> result = orderService.listConsultOrder(1, 100, queryDTO);
        System.out.println("个数"+result.getList().size());
        System.out.println(result);
    }

    @Test
    void cureINfo(){
        List<DoctorPatientConsultInfoVO> doctorPatientConsultInfoVOS = new ArrayList<>();
        DoctorPatientConsultInfoVO vo = new DoctorPatientConsultInfoVO();
        vo.setDoctorId(1001363L);
        vo.setPatientId(100076440L);
        DoctorPatientConsultInfoVO vo1 = new DoctorPatientConsultInfoVO();
        vo1.setDoctorId(1001363L);
        vo1.setPatientId(100076676L);
        DoctorPatientConsultInfoVO vo2 = new DoctorPatientConsultInfoVO();
        vo2.setDoctorId(1001363L);
        vo2.setPatientId(100076674L);
        doctorPatientConsultInfoVOS.add(vo);
        doctorPatientConsultInfoVOS.add(vo1);
        doctorPatientConsultInfoVOS.add(vo2);
        CommonResponse<List<DoctorPatientConsultInfoVO>> listCommonResponse = iCureConsultService.batchCountConsultByDoctorIdAndPatientId(doctorPatientConsultInfoVOS);
        System.out.println(listCommonResponse);
    }

    @Test
    void mute(){
        // 患者禁言，多次调用不会失败
        CommonResponse<Void> voidCommonResponse = imServiceApi.blockUserSendMsgToGroup(6023929L, "164783803400207");
        System.out.println(voidCommonResponse);
    }
    @Test
    void unmute(){
        // 移除患者禁言，多次调用不会失败
        CommonResponse<Void> voidCommonResponse = imServiceApi.unblockUserSendMsgToGroup(6023929L, "164783803400207");
        System.out.println(voidCommonResponse);
    }

    @Test
    void getCharges(){
        List<SimpleConsultChargeVO> vos = new ArrayList<>();
        SimpleConsultChargeVO vo = new SimpleConsultChargeVO();
        vo.setDoctorId(4825L);
        vo.setPatientId(849925L);
        SimpleConsultChargeVO vo1 = new SimpleConsultChargeVO();
        vo1.setDoctorId(4825222L);
        vo1.setPatientId(849923L);
        SimpleConsultChargeVO vo2 = new SimpleConsultChargeVO();
        vo2.setDoctorId(38672L);
        vo2.setPatientId(850033L);
        vos.add(vo);
        vos.add(vo1);
        vos.add(vo2);
        List<SimpleConsultChargeVO> result = chargeService.batchGetConsultChargeByDoctorIdsAndPatientIds(vos);
        System.out.println(result);
    }
    @Test
    void getCharges2(){
        List<DoctorPatientConsultInfoVO> doctorPatientConsultInfoVOS = new ArrayList<>();
        DoctorPatientConsultInfoVO vo = new DoctorPatientConsultInfoVO();
        vo.setDoctorId(1001363L);
        vo.setPatientId(100076440L);
        DoctorPatientConsultInfoVO vo1 = new DoctorPatientConsultInfoVO();
        vo1.setDoctorId(42403L);
        vo1.setPatientId(870312L);
        DoctorPatientConsultInfoVO vo2 = new DoctorPatientConsultInfoVO();
        vo2.setDoctorId(42400L);
        vo2.setPatientId(870312L);
        doctorPatientConsultInfoVOS.add(vo);
        doctorPatientConsultInfoVOS.add(vo1);
        doctorPatientConsultInfoVOS.add(vo2);
        CommonResponse<List<DoctorPatientConsultInfoVO>> r = iCureConsultService.batchGetDoctorPatientConsultInfo(doctorPatientConsultInfoVOS);
        System.out.println(r);
    }

    @Test
    void sendMapMsg(){
        HashMap<String, Object> map = new HashMap<>();
        map.put("docName", "testnmame");
        map.put("hospital", "解放军第一医院");
        map.put("age", 1);
        System50Msg system50Msg = new System50Msg();
        String toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.patient"), "doctorName");
        String toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.doctor");
        String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.bd");
        String toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.da"), "patientName", "doctorName");
        system50Msg.setToPatient(toPatient);
        system50Msg.setToDoctor(toDoctor);
        system50Msg.setToBd(toBd);
        system50Msg.setToDa(toDa);
        system50Msg.setExt(JacksonUtils.toJsonString(map));
        imMessageHandler.sendMessageWithGroupId(UserTypeEnum.PATIENT,"123456", "170014749556737", MsgTypeEnum.DOCTOR_ACCEPT_CONSULT.getBusinessType(), system50Msg);
    }

    @Test
    void sendCustomMessageToGroupByAdmin(){
        HashMap<String, Object> map = new HashMap<>();
        map.put("docName", "testnmame2");
        map.put("hospital", "解放军第一医院2");
        map.put("age", 11);
        System50Msg system50Msg = new System50Msg();
        String toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.patient"), "doctorName");
        String toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.doctor");
        String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.bd");
        String toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult.da"), "patientName", "doctorName");
        system50Msg.setToPatient(toPatient);
        system50Msg.setToDoctor(toDoctor);
        system50Msg.setToBd(toBd);
        system50Msg.setToDa(toDa);
        system50Msg.setExt(JacksonUtils.toJsonString(map));
        imMessageHandler.sendCustomMessageToGroupByAdmin("170014749556737", MsgTypeEnum.DOCTOR_ACCEPT_CONSULT.getBusinessType(), system50Msg);
    }

    @Test
    void testSelfDefineDelayMsg(){
        ConsultCureMqMsg consultCureMqMsg = new ConsultCureMqMsg();
        consultCureMqMsg.setConsultId(9999999999L);
//        mqMessageHandler.sendSelfDefineDelayMsg("topic_doctor_not_accept_consult_after_47h", null, 30L,consultMqMsg);
        mqMessageHandler.sendSelfDefineDelayMsg(_47hDoctorNotAcceptTopic, null, 30L, consultCureMqMsg);
    }

}

