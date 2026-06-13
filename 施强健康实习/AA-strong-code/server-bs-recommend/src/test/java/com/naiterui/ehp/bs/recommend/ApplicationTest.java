package com.naiterui.ehp.bs.recommend;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.im.RemainRecommendApplyMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.ConsultMqMsg;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.naiterui.ehp.bp.bo.im.HealthPresciptionSendItem;
import com.naiterui.ehp.bp.bo.patient.RequireReplyTemplateMsgBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrAddDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrDeleteDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrUpdateDrugsBO;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.HealthSendVO;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.AdvanceConsultationSummaryDTO;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mapper.DrModifyPrescriptionRecomLogMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.service.IAdvanceConsultationSummaryService;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
public class ApplicationTest {

    @Autowired
    IMedicationRecomDao medicationRecomDao;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Value(value = "${bs.recommend.rocketmq.topic.prescription-23h-no-buy-delay-msg}")
    private String recom23hNoBuyTopic;
    @Autowired
    RocketMQTemplate rocketMQTemplate;
    @Autowired
    private IDrHealthPrescriptionDao drHealthPrescriptionDao;
    @Autowired
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;
    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Autowired
    private DrModifyPrescriptionRecomLogMapper drModifyPrescriptionRecomLogMapper;

    @Resource
    private IAdvanceConsultationSummaryService advanceConsultationSummaryService;

    @Resource
    private RecommendMqService recommendMqService;

    @Resource
    private RecomUtil recomUtil;

    @Test
    public void testImApi(){
        Long recomId = 10455L;
        // 查询推荐数据
        MedicationRecom recom = medicationRecomDao.get(recomId);
        // 查询推荐药品详情列表
        List<MedicationRecomDetail> detail = medicationRecomDetailDao.findByRecommendId(recomId);
        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        //西药药品信息
        List<RecommandDrugItem> items = new ArrayList<>();
        detail.forEach(r -> {
            RecommandDrugItem recommandDrugItem = new RecommandDrugItem();
            recommandDrugItem.setProductId(r.getPid());
            recommandDrugItem.setSkuId(r.getSkuId());
            recommandDrugItem.setProductName(r.getName());
            recommandDrugItem.setQuantity(r.getQuantity());
            recommandDrugItem.setUsage(r.getUsages());
            recommandDrugItem.setBakup(r.getBakup());
            items.add(recommandDrugItem);
        });
        CustomMessageDTO customMessageDTO = new CustomMessageDTO(){
            {
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setFrom(recom.getUcDoctorId().toString());
                setFromType(UserTypeEnum.DOCTOR);
                setTo("159775163744257");
                String itemsJson= JSONArray.parseArray(JSON.toJSONString(items)).toString();
                setMsgType(MsgTypeEnum.WESTERN_RECOMMEND.getBusinessType());
                RecommandDrug recommandDrug = RecommandDrug.builder()
                        .recommandId(recom.getId())
                        .requireId(recom.getRequireId())
                        .recommandStatus(recom.getStatus())
                        .auditDesc(null)//审核字段暂时为空
                        .showPublicFee(recomInfo.getShowPublicFee())
                        .items(itemsJson)
                        .invalid(recom.getInvalid())
                        .build();
                String jsonStr = JSONObject.toJSONString(recommandDrug);
                Map paramMap = JSONObject.parseObject(jsonStr);
                setData(paramMap);
            }
        };
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
        System.out.println(msgVOCommonResponse.getMsg());
    }
    @Test
    public void testSendMqMessage(){
        Long recomId = 256975L;
        // 处方23小时未购提醒,发送mq23小时延迟消息,具体23h待配置
        ConsultMqMsg consultMqMsg = ConsultMqMsg.builder().recomId(recomId).build();
        String delayMsg30Topic = "topic_prescription_23h_no_buy";
        mqMessageHandler.sendDelyMsg(delayMsg30Topic,null, MqDelayLevelEnum._23_HOUR.getDelayLevel(), consultMqMsg);
    }
    @Test
    public void testChineseRecomImApi(){
        Long recomId = 10367L;
        // 查询推荐数据
        MedicationRecom recom = medicationRecomDao.get(recomId);
        // 查询推荐药品详情列表
        List<MedicationRecomDetail> detail = medicationRecomDetailDao.findByRecommendId(recomId);
        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        //中药药品信息
        List<RecommandDrugChineseItem> chineseItems = new ArrayList<>();
        detail.forEach(r -> {
            RecommandDrugChineseItem recommandDrugChineseItem = new RecommandDrugChineseItem();
            recommandDrugChineseItem.setId(r.getId());
            recommandDrugChineseItem.setName(r.getName());
            recommandDrugChineseItem.setGram(new BigDecimal(r.getQuantity()).divide(new BigDecimal(100)));
            recommandDrugChineseItem.setPrice(new BigDecimal(r.getSalePrice()).divide(new BigDecimal(100)));
            chineseItems.add(recommandDrugChineseItem);
        });
        //构建中药、西药对象消息体
        CustomMessageDTO customMessageDTO = new CustomMessageDTO(){
            {
                setChatType((ChartTypeEnum.CHAT_GROUPS.getValue()));
                setFrom(recom.getUcDoctorId().toString());
                setFromType(UserTypeEnum.DOCTOR);
                setTo("159775163744257");
                String chineseItemsJson= JSONArray.parseArray(JSON.toJSONString(chineseItems)).toString();
                setMsgType(MsgTypeEnum.CHINESE_RECOMMEND.getBusinessType());
                RecommandDrugChinese recommandDrugChinese = RecommandDrugChinese.builder()
                        .recommandId(recom.getId())
                        .requireId(recom.getRequireId())
                        .recommandStatus(recom.getStatus())
                        .showPublicFee(recomInfo.getShowPublicFee())
                        .items(chineseItemsJson)
                        .summation(recom.getSummation())
                        .taboo(recom.getTaboo())
                        .usage(recom.getUsageDosage())
                        .advice(recom.getAdvice())
                        .prescriptionAmount(String.valueOf(new BigDecimal(recom.getPrescriptionAmount()).divide(new BigDecimal(100))))
                        .invalid(recom.getInvalid())
                        .build();
                String jsonStr = JSONObject.toJSONString(recommandDrugChinese);
                Map paramMap = JSONObject.parseObject(jsonStr);
                setData(paramMap);
            }
        };
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
        System.out.println("中药处方================================");
        System.out.println(msgVOCommonResponse.getMsg());
    }

    @Test
    public void testHealthPrescriptionApi(){
        Long id = 836L;
        DrHealthPrescription prescription = drHealthPrescriptionDao.get(id);
        List<HealthPresciptionSendItem> sendItems = new ArrayList<>();
        List<DrHealthPrescriptionDetail> drHealthPrescriptionDetails = drHealthPrescriptionDetailDao.findByPrescriptionId(id);
        drHealthPrescriptionDetails.forEach(item -> {
            HealthPresciptionSendItem healthPresciptionSendItem = new HealthPresciptionSendItem();
            BeanUtils.copyProperties(item,healthPresciptionSendItem);
            sendItems.add(healthPresciptionSendItem);
        });
        //健康辅助方消息体
        CustomMessageDTO customMessageDTO = new CustomMessageDTO(){
            {
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setFrom(String.valueOf(prescription.getUcDoctorId()));
                setFromType(UserTypeEnum.DOCTOR);
                setTo("159775163744257");
                String itemsJson= JSONArray.parseArray(JSON.toJSONString(sendItems)).toString();
                setMsgType(MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType());
                HealthSendVO healthSendVO = HealthSendVO.builder()
                        .prescriptionId(prescription.getId())
                        .doctorId(prescription.getDoctorId())
                        .patientId(prescription.getPatientId())
                        .totalPrice(prescription.getTotalPrice())
                        .items(null)
                        .build();
                String jsonStr = JSONObject.toJSONString(healthSendVO);
                Map paramMap = JSONObject.parseObject(jsonStr);
                setData(paramMap);
            }
        };
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
        System.out.println("==============健康辅助方消息");
        System.out.println(msgVOCommonResponse.getMsg());
    }

    @Test
    public void testRequirePrescriptionApi(){
        Long id = 10595L;
        MedicationRecom recom = medicationRecomDao.get(id);
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO(){
            {
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setFrom(String.valueOf(recom.getUcPatientId()));
                setFromType(UserTypeEnum.PATIENT);
                setDoctorId(recom.getUcDoctorId());
                setPatientId(recom.getUcPatientId());
                setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_APPLY.getBusinessType());
                RemainRecommendApplyMessage remainRecommendApplyMessage = RemainRecommendApplyMessage.builder()
                        .oldRecommendId(String.valueOf(recom.getId()))
                        .build();
                Map<String, Object> paramData = JSON.parseObject(JSON.toJSONString(remainRecommendApplyMessage), Map.class);
                setData(paramData);
            }
        };
        //患者发起续方申请通知
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        System.out.println(msgVOCommonResponse);
        System.out.println("==============需方申请");
    }

    @Test
    public void testRequireSuspendApi(){
        Long id = 10595L;
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(id);
        CustomMessagePatientDoctorDTO customMessagePatientDoctorDTO = new CustomMessagePatientDoctorDTO(){
            {
                setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
                setFrom(String.valueOf(recomInfo.getUcDoctorId()));
                setFromType(UserTypeEnum.DOCTOR);
                setDoctorId(recomInfo.getUcDoctorId());
                setPatientId(recomInfo.getUcPatientId());
                setMsgType(MsgTypeEnum.REMAIN_RECOMMEND_FAILED.getBusinessType());
                RequireReplyTemplateMsgBO requireReplyTemplateMsgBO = RequireReplyTemplateMsgBO.builder()
                        .doctorName(recomInfo.getDoctorName())
                        .patientId(recomInfo.getUcPatientId())
                        .processRemark("停止用药测试")
                        .processTime(DateUtil.formatDate(new Date(), DateUtil.DATE_TIME_FORMAT))
                        .processStaus(MedicationRequire.APPLY_STATUS_SUSPEND_NAME)
                        .build();
                Map paramData = JSON.parseObject(JSON.toJSONString(requireReplyTemplateMsgBO), Map.class);
                setData(paramData);
            }
        };
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessagePatientDoctorDTO);
        System.out.println(msgVOCommonResponse);
        System.out.println("==============需方申请");
    }

    @Test
    public void testDrmodifyRecom(){
        MedicationRecom medicationRecom = medicationRecomDao.get(11841L);
        // 查询推荐药品详情列表
        List<MedicationRecomDetail> details = medicationRecomDetailDao.findByRecommendId(11841L);
        Map<Long,Integer> medicationRecomDetailMap = details.stream().collect(Collectors.toMap(MedicationRecomDetail :: getSkuId, t -> t.getQuantity()));
        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomId(medicationRecom.getPrescriptionId());
        Map<Long,PrescriptionRecomDetail> prescriptionRecomDetail = prescriptionRecomDetails.stream().collect(Collectors.toMap(PrescriptionRecomDetail :: getMedicineId, t -> t));
        Map<Long,MedicationRecomDetail> medicationRecomDetail = details.stream().collect(Collectors.toMap(MedicationRecomDetail :: getSkuId, t -> t));
        Map<Long,Integer> prescriptionRecomDetailMap = new HashMap<>();
        if(Objects.equals(medicationRecom.getRecomType(),MedicationRecom.RECOM_TYPE_WESTERN)){
            prescriptionRecomDetailMap = prescriptionRecomDetails.stream().collect(Collectors.toMap(PrescriptionRecomDetail :: getMedicineId, t -> t.getMedicineNum()));
        } else {
            prescriptionRecomDetailMap = prescriptionRecomDetails.stream().collect(Collectors.toMap(PrescriptionRecomDetail :: getMedicineId, t -> t.getMedicineGrams().multiply(BigDecimal.valueOf(100)).intValue()));
        }

        List<DrAddDrugsBO> addDrugsList = new ArrayList<>();
        List<DrDeleteDrugsBO> deleteDrugsList = new ArrayList<>();
        List<DrUpdateDrugsBO> updateDrugsList = new ArrayList<>();
        for(Map.Entry<Long, Integer> mMap : medicationRecomDetailMap.entrySet()){
            Integer medicationRecomDetailMapValue = mMap.getValue() == null ? 0 : mMap.getValue();
            Integer prescriptionRecomDetailMapValue = prescriptionRecomDetailMap.get(mMap.getKey()) == null ? 0 : prescriptionRecomDetailMap.get(mMap.getKey());
            //推荐模板中不存在的商品，医生自己新增
            if(prescriptionRecomDetailMapValue == 0){
                DrAddDrugsBO drAddDrugs = new DrAddDrugsBO();
                drAddDrugs.setSkuId(mMap.getKey());
                drAddDrugs.setQuantity(medicationRecomDetailMapValue);
                drAddDrugs.setSkuName(medicationRecomDetail.get(mMap.getKey()).getName());
                addDrugsList.add(drAddDrugs);
            }
            //推荐模板包含，药品数量改变
            if (!medicationRecomDetailMapValue.equals(prescriptionRecomDetailMapValue) && prescriptionRecomDetailMapValue != 0) {
                DrUpdateDrugsBO drUpdateDrugs = new DrUpdateDrugsBO();
                drUpdateDrugs.setSkuId(mMap.getKey());
                drUpdateDrugs.setQuantity(prescriptionRecomDetailMapValue);
                drUpdateDrugs.setUpdateQuantity(medicationRecomDetailMapValue);
                drUpdateDrugs.setSkuName(prescriptionRecomDetail.get(mMap.getKey()).getMedicineName());
                updateDrugsList.add(drUpdateDrugs);
            }
        }
        //推荐处方模板中的药品，在开方中不存在，则被医生删除
        for(Map.Entry<Long, Integer> pMap : prescriptionRecomDetailMap.entrySet()){
            if(medicationRecomDetailMap.get(pMap.getKey()) == null){
                DrDeleteDrugsBO drDeleteDrugs = new DrDeleteDrugsBO();
                drDeleteDrugs.setSkuId(pMap.getKey());
                drDeleteDrugs.setQuantity(pMap.getValue());
                deleteDrugsList.add(drDeleteDrugs);
            }
        }
        DrModifyPrescriptionRecomLog log = new DrModifyPrescriptionRecomLog();
        log.setRecomId(medicationRecom.getId());
        log.setPrescriptionRecomId(medicationRecom.getPrescriptionId());
        if(addDrugsList.size() > 0){
            log.setAddDrugs(JSONArray.parseArray(JSON.toJSONString(addDrugsList)).toString());
        }
        if(deleteDrugsList.size() > 0){
            log.setDeleteDrugs(JSONArray.parseArray(JSON.toJSONString(deleteDrugsList)).toString());
        }
        if(updateDrugsList.size() > 0){
            log.setUpdateDrugs(JSONArray.parseArray(JSON.toJSONString(updateDrugsList)).toString());
        }
        Integer result = drModifyPrescriptionRecomLogMapper.insert(log);
    }

    @Test
    public void testAdvanceConsultationSummary() {
        advanceConsultationSummaryService.saveAdvanceConsultationSummary(AdvanceConsultationSummaryDTO.builder()
                .advanceMedicalRecordId(999L)
                .medicationStatus(1)
                .medicationSituation(Arrays.asList("药品1", "药品2"))
                .medicationSupplementDescribe("该患者很好")
                .requiredFillIn(Boolean.TRUE)
                .ucBdId(6049811L)
                .build());
    }

    @Test
    public void sendMsg() {
        recommendMqService.sendSms("18858411495", 6278855L, "L012825051500002");
    }

}
