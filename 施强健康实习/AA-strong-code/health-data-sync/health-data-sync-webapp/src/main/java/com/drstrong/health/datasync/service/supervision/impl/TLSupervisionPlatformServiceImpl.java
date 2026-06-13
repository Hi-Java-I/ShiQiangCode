package com.drstrong.health.datasync.service.supervision.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.constants.domain.model.supervision.constant.SupervisionConstant;
import com.drstrong.health.datasync.constants.domain.model.supervision.request.OnlineConsultationRequest;
import com.drstrong.health.datasync.constants.domain.model.supervision.request.OnlineCureRequest;
import com.drstrong.health.datasync.constants.domain.model.supervision.request.OnlineOrderRequest;
import com.drstrong.health.datasync.constants.domain.model.supervision.request.OnlineRecomRequest;
import com.drstrong.health.datasync.constants.domain.model.supervision.response.SupervisionCommonResponse;
import com.drstrong.health.datasync.dao.mybatis.ehp.CureConsultMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.DoctorMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrLicenceMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrMedicationRecomDetailMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrMedicationRecomDiagnosisMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrMedicationRecomMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PatientMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.order.OmsOrderItemMapper;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.Doctor;
import com.drstrong.health.datasync.model.ehp.entity.DrLicence;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecom;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDetail;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDiagnosis;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import com.drstrong.health.datasync.service.supervision.TLSupervisionPlatformService;
import com.drstrong.health.datasync.service.supervision.utils.AesUtil;
import com.drstrong.health.datasync.service.supervision.utils.ShaUtil;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description TLSupervisionPlatformServiceImpl
 * @since 2024/6/6
 */
@Slf4j
@Service
public class TLSupervisionPlatformServiceImpl implements TLSupervisionPlatformService {

    @Resource
    private CureConsultMapper cureConsultMapper;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private DrLicenceMapper drLicenceMapper;

    @Resource
    private DrMedicationRecomMapper drMedicationRecomMapper;

    @Resource
    private DrMedicationRecomDetailMapper drMedicationRecomDetailMapper;

    @Resource
    private DrMedicationRecomDiagnosisMapper drMedicationRecomDiagnosisMapper;

    @Resource
    private OmsOrderItemMapper omsOrderItemMapper;

    // 注意这里最后有个空格，因为监管平台中就是有一个空格的，不能去掉。。。。
    @Value("${organ.id:MA2GP5HG433012215A1002 }")
    public String organId;
    @Value("${unit.id:477C97B9-597F-4425-B2A2-E08579592C81}")
    public String unitId;
    @Value("${organ.name:杭州桐庐施强医院}")
    public String organName;
    @Value("${app.key:ngari5ef021c1e6fe3a29}")
    public String appKey;
    @Value("${app.key.secret:e6fe3a298e776a6f}")
    public String appKeySecret;
    @Value("${aes.ecode.key:5ef021c19cd0501b}")
    public String aesEcodeKey;

    @Value("${sign.log.enable:false}")
    public Boolean signatureLogEnable;

    private static String HMAC_SHA_256 = "HmacSHA256";
    private static final String DEFAULT_ENCODING = "UTF-8";
    private static final String PADDING = "AES/ECB/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";
    private static final String PUSH_ONLINE_CONSULTATION_URL = "https://223.4.72.51:28212/province/supervise/data";

    /**
     * 推送在线咨询信息
     *
     * @param consultIds 问诊ID
     */
    @Override
    public void pushOnlineConsultation(List<Long> consultIds) {
        log.info("invoke pushOnlineConsultation cureConsultList:{}", JSONObject.toJSONString(consultIds));
        List<CureConsult> cureConsultList = cureConsultMapper.selectBatchIds(consultIds);
        if (CollectionUtil.isEmpty(cureConsultList)) {
            log.warn("未获取到任何问诊信息,不处理");
            return;
        }
        // 1.获取患者和医生id
        Set<Long> patientIdList = Sets.newHashSetWithExpectedSize(cureConsultList.size());
        Set<Long> doctorIdList = Sets.newHashSetWithExpectedSize(cureConsultList.size());
        cureConsultList.forEach(cureConsult -> {
            patientIdList.add(cureConsult.getPatientId());
            doctorIdList.add(cureConsult.getDoctorId());
        });
        Map<Long, Patient> patientIdPatientMap = queryPatientMapByIds(patientIdList);
        Map<Long, String> doctorIdNumberMap = queryDoctorNumberByIds(doctorIdList);
        // 2.组装参数并调用
        List<OnlineConsultationRequest> onlineConsultationRequestList = Lists.newArrayListWithCapacity(cureConsultList.size());
        for (CureConsult cureConsult : cureConsultList) {
            Patient patient = patientIdPatientMap.getOrDefault(cureConsult.getPatientId(), new Patient());
            OnlineConsultationRequest onlineConsultationRequest = OnlineConsultationRequest.builder()
                    .organID(organId)
                    .unitID(unitId)
                    .organName(organName)
                    .bussID(cureConsult.getId().toString())
                    .subjectCode("03")
                    .subjectName("内科")
                    .doctorCertID(doctorIdNumberMap.get(cureConsult.getDoctorId()))
                    .patientCertType("1")
                    .patientCertID(StrUtil.nullToEmpty(patient.getIdCard()))
                    .sex(patient.getGender() == 0 ? "女" : "男")
                    .consultationType("1")
                    .onsultationAttribute("1")
                    .answerFlag("1")
                    .platForm("01")
                    .updateTime(new Date())
                    .applyDate(cureConsult.getCreatedAt())
                    .build();
            onlineConsultationRequestList.add(onlineConsultationRequest);
        }
        // 3.调用并校验
        SupervisionCommonResponse supervisionCommonResponse = executeSupervisionInterface(onlineConsultationRequestList, SupervisionConstant.ONLINE_CONSULTATION_SERVICE_ID, SupervisionConstant.ONLINE_CONSULTATION_METHOD);
        if (!supervisionCommonResponse.checkResponseIsSuccess()) {
            throw new RuntimeException("在线咨询信息推送失败");
        }
    }

    /**
     * 根据ucDoctorId获取医生的身份证号信息
     *
     * @author liuqiuyi
     * @date 2024/6/28 14:30
     */
    private Map<Long, String> queryDoctorNumberByIds(Set<Long> doctorIdList) {
        // 1.先根据 ucId 获取普通 id
        LambdaQueryWrapper<Doctor> queryWrapper = new LambdaQueryWrapper<Doctor>().in(Doctor::getUcUserId, doctorIdList);
        Map<Long, Long> idAndUcIdMap = doctorMapper.selectList(queryWrapper).stream()
                .collect(Collectors.toMap(Doctor::getId, Doctor::getUcUserId, (v1, v2) -> v1));
        // 2.根据普通 id 查询身份证信息
        LambdaQueryWrapper<DrLicence> queryDrLicenceWrapper = new LambdaQueryWrapper<DrLicence>()
                .in(DrLicence::getDoctorId, idAndUcIdMap.keySet())
                .eq(DrLicence::getType, 4);
        return drLicenceMapper.selectList(queryDrLicenceWrapper).stream()
                .collect(Collectors.toMap(drLicence -> idAndUcIdMap.getOrDefault(drLicence.getDoctorId(), 0L), DrLicence::getNumber, (o, n) -> n));
    }

    /**
     * 根据ucDoctorId获取医生信息
     *
     * @author liuqiuyi
     * @date 2024/6/28 14:30
     */
    private Map<Long, Doctor> queryDoctorByIds(Set<Long> doctorIdList) {
        // 1.先根据 ucId 获取普通 id
        LambdaQueryWrapper<Doctor> queryWrapper = new LambdaQueryWrapper<Doctor>().in(Doctor::getUcUserId, doctorIdList);
        return doctorMapper.selectList(queryWrapper).stream()
                .collect(Collectors.toMap(Doctor::getUcUserId, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 根据患者 id 查询患者信息
     *
     * @author liuqiuyi
     * @date 2024/6/27 17:01
     */
    private Map<Long, Patient> queryPatientMapByIds(Set<Long> patientIdList) {
        LambdaQueryWrapper<Patient> queryWrapper = new LambdaQueryWrapper<Patient>().in(Patient::getUcUserId, patientIdList);
        return patientMapper.selectList(queryWrapper).stream().collect(Collectors.toMap(Patient::getUcUserId, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 推送在线复诊信息
     *
     * @param consultIds 问诊ID
     */
    @Override
    public void pushOnlineCure(List<Long> consultIds) {
        log.info("invoke pushOnlineCure cureConsultList:{}", JSONObject.toJSONString(consultIds));
        List<CureConsult> cureConsultList = cureConsultMapper.selectBatchIds(consultIds);
        if (CollectionUtil.isEmpty(cureConsultList)) {
            log.warn("未获取到任何问诊信息,不处理");
            return;
        }
        // 1.获取患者和医生id
        Set<Long> patientIdList = Sets.newHashSetWithExpectedSize(cureConsultList.size());
        Set<Long> doctorIdList = Sets.newHashSetWithExpectedSize(cureConsultList.size());
        Set<Long> cureIdList = Sets.newHashSetWithExpectedSize(cureConsultList.size());
        cureConsultList.forEach(cureConsult -> {
            patientIdList.add(cureConsult.getPatientId());
            doctorIdList.add(cureConsult.getDoctorId());
            cureIdList.add(cureConsult.getId());
        });
        Map<Long, Patient> patientIdPatientMap = queryPatientMapByIds(patientIdList);
        Map<Long, Doctor> doctorIdInfoMap = queryDoctorByIds(doctorIdList);
        Map<Long, String> doctorIdNumberMap = queryDoctorNumberByIds(doctorIdList);
        // 2.根据问诊查询处方，获取处方的诊断
        LambdaQueryWrapper<DrMedicationRecom> queryDrMedicationRecomWrapper = new LambdaQueryWrapper<DrMedicationRecom>()
                .in(DrMedicationRecom::getSessionId, cureIdList);
        List<DrMedicationRecom> drMedicationRecomList = drMedicationRecomMapper.selectList(queryDrMedicationRecomWrapper);
        if (CollectionUtil.isEmpty(drMedicationRecomList)) {
            log.warn("根据问诊id未获取到处方信息，不上传数据到监管平台，问诊id为：{}", cureIdList);
            return;
        }
        Map<Long, List<DrMedicationRecom>> cureIdRecomListMap = drMedicationRecomList.stream().collect(Collectors.groupingBy(DrMedicationRecom::getSessionId));
        // 3.获取处方的诊断信息
        LambdaQueryWrapper<DrMedicationRecomDiagnosis> queryDrMedicationRecomDiagnosisWrapper = new LambdaQueryWrapper<DrMedicationRecomDiagnosis>()
                .in(DrMedicationRecomDiagnosis::getRecommendId, drMedicationRecomList.stream().map(DrMedicationRecom::getId).collect(Collectors.toList()));
        Map<Long, List<DrMedicationRecomDiagnosis>> recomIdDiagnosisMap = drMedicationRecomDiagnosisMapper.selectList(queryDrMedicationRecomDiagnosisWrapper)
                .stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        // 4.组装参数
        List<OnlineCureRequest> onlineCureRequestList = Lists.newArrayListWithCapacity(cureConsultList.size());
        for (CureConsult cureConsult : cureConsultList) {
            if (!cureIdRecomListMap.containsKey(cureConsult.getId())) {
                log.warn("当前问诊为产生处方信息，不处理，当前问诊id为：{}", cureConsult.getId());
                continue;
            }
            // 获取处方对应的诊断
            String diagnosisName = cureIdRecomListMap.get(cureConsult.getId()).stream()
                    .flatMap(drMedicationRecom -> recomIdDiagnosisMap.getOrDefault(drMedicationRecom.getId(), Lists.newArrayList()).stream())
                    .map(DrMedicationRecomDiagnosis::getName)
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .collect(Collectors.joining("|"));
            if (StrUtil.isBlank(diagnosisName)) {
                log.warn("当前处方不存在诊断信息，不处理，当前问诊id为：{}", cureConsult.getId());
                continue;
            }
            Patient patient = patientIdPatientMap.getOrDefault(cureConsult.getPatientId(), new Patient());
            Doctor doctor = doctorIdInfoMap.getOrDefault(cureConsult.getDoctorId(), new Doctor());
            OnlineCureRequest onlineCureRequest = OnlineCureRequest.builder()
                    .organID(organId)
                    .unitID(unitId)
                    .organName(organName)
                    .bussID(cureConsult.getId().toString())
                    .subjectCode("03")
                    .subjectName("内科")
                    .doctorCertID(doctorIdNumberMap.getOrDefault(cureConsult.getDoctorId(), CharSequenceUtil.EMPTY))
                    .doctorName(doctor.getName())
                    .patientCertID(StrUtil.nullToEmpty(patient.getIdCard()))
                    .patientName(StrUtil.nullToEmpty(patient.getName()))
                    .age(patient.getAge())
                    .sex(patient.getGender() == 0 ? "女" : "男")
                    .platForm("01")
                    .thisDiagnosis(diagnosisName)
                    .answerFlag("1")
                    .updateTime(new Date())
                    .applyDate(cureConsult.getCreatedAt())
                    .build();
            onlineCureRequestList.add(onlineCureRequest);
        }
        // 5.调用获取结果
        SupervisionCommonResponse supervisionCommonResponse = executeSupervisionInterface(onlineCureRequestList, SupervisionConstant.ONLINE_FOLLOW_UP_SERVICE_ID, SupervisionConstant.ONLINE_FOLLOW_UP_METHOD);
        if (!supervisionCommonResponse.checkResponseIsSuccess()) {
            throw new RuntimeException("在线复诊信息推送失败");
        }
    }

    /**
     * 推送在线处方信息
     *
     * @param recomIds 处方ID
     */
    @Override
    public void pushOnlineRecom(List<Long> recomIds) {
        log.info("invoke pushOnlineRecom recomIds:{}", JSONObject.toJSONString(recomIds));
        // 1.查询处方信息
        List<DrMedicationRecom> drMedicationRecomList = drMedicationRecomMapper.selectBatchIds(recomIds);
        if (CollectionUtil.isEmpty(drMedicationRecomList)) {
            log.warn("根据处方id未查询到处方信息，处方id为：{}", JSONUtil.toJsonStr(recomIds));
            return;
        }
        // 2.查询处方的药品信息
        LambdaQueryWrapper<DrMedicationRecomDetail> queryDrMedicationRecomDetailWrapper = new LambdaQueryWrapper<DrMedicationRecomDetail>()
                .in(DrMedicationRecomDetail::getRecommendId, recomIds);
        Map<Long, List<DrMedicationRecomDetail>> drMedicationRecomDetailMap = drMedicationRecomDetailMapper.selectList(queryDrMedicationRecomDetailWrapper)
                .stream().collect(Collectors.groupingBy(DrMedicationRecomDetail::getRecommendId));
        // 3.获取医生信息和患者信息
        Set<Long> patientIdList = Sets.newHashSetWithExpectedSize(drMedicationRecomList.size());
        Set<Long> doctorIdList = Sets.newHashSetWithExpectedSize(drMedicationRecomList.size());
        drMedicationRecomList.forEach(medicationRecom -> {
            patientIdList.add(medicationRecom.getUcPatientId());
            doctorIdList.add(medicationRecom.getUcDoctorId());
        });
        Map<Long, Patient> patientIdPatientMap = queryPatientMapByIds(patientIdList);
        Map<Long, Doctor> doctorIdInfoMap = queryDoctorByIds(doctorIdList);
        Map<Long, String> doctorIdNumberMap = queryDoctorNumberByIds(doctorIdList);
        // 4.查询处方诊断信息
        LambdaQueryWrapper<DrMedicationRecomDiagnosis> queryDrMedicationRecomDiagnosisWrapper = new LambdaQueryWrapper<DrMedicationRecomDiagnosis>()
                .in(DrMedicationRecomDiagnosis::getRecommendId, recomIds);
        Map<Long, List<DrMedicationRecomDiagnosis>> drMedicationRecomDiagnosisMap = drMedicationRecomDiagnosisMapper.selectList(queryDrMedicationRecomDiagnosisWrapper)
                .stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        // 5.组装参数
        List<OnlineRecomRequest> onlineRecomRequestList = Lists.newArrayList();
        for (DrMedicationRecom drMedicationRecom : drMedicationRecomList) {
            Patient patient = patientIdPatientMap.getOrDefault(drMedicationRecom.getUcPatientId(), new Patient());
            Doctor doctor = doctorIdInfoMap.get(drMedicationRecom.getUcDoctorId());
            // 处方诊断信息
            String originalDiagnosis = drMedicationRecomDiagnosisMap.getOrDefault(drMedicationRecom.getId(), Lists.newArrayList())
                    .stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.joining("|"));
            // 处方药品信息
            List<OnlineRecomRequest.RecomDetailInfo> recomDetailInfos = drMedicationRecomDetailMap.getOrDefault(drMedicationRecom.getId(), Lists.newArrayList())
                    .stream().map(drMedicationRecomDetail -> OnlineRecomRequest.RecomDetailInfo.builder()
                            .drcode(drMedicationRecomDetail.getSkuId().toString())
                            .drname(drMedicationRecomDetail.getName())
                            .build())
                    .collect(Collectors.toList());
            // 组装参数
            OnlineRecomRequest recomRequest = OnlineRecomRequest.builder()
                    .organID(organId)
                    .unitID(unitId)
                    .organName(organName)
                    .bussID(drMedicationRecom.getSessionId().toString())
                    .originalDiagnosis(originalDiagnosis)
                    .subjectCode("03")
                    .doctorCertID(doctorIdNumberMap.getOrDefault(drMedicationRecom.getUcDoctorId(), CharSequenceUtil.EMPTY))
                    .doctorName(doctor.getName())
                    .auditDoctorCertID(doctorIdNumberMap.getOrDefault(drMedicationRecom.getUcDoctorId(), CharSequenceUtil.EMPTY))
                    .patientCertID(Objects.nonNull(patient.getIdCard()) ? patient.getIdCard() : CharSequenceUtil.EMPTY)
                    .patientName(Objects.nonNull(patient.getName()) ? patient.getName() : patient.getNickName())
                    .sex(patient.getGender() == 0 ? "女" : "男")
                    .recipeUniqueID(drMedicationRecom.getSerialNumber())
                    .recipeID(drMedicationRecom.getSerialNumber())
                    .recipeFileId(drMedicationRecom.getId().toString())
                    .datein(drMedicationRecom.getCreatedAt())
                    .platForm("01")
                    .updateTime(new Date())
                    .orderList(recomDetailInfos)
                    .build();
            onlineRecomRequestList.add(recomRequest);
        }
        // 5.调用获取结果
        SupervisionCommonResponse supervisionCommonResponse = executeSupervisionInterface(onlineRecomRequestList, SupervisionConstant.ONLINE_PRESCRIPTION_SERVICE_ID, SupervisionConstant.ONLINE_PRESCRIPTION_METHOD);
        if (!supervisionCommonResponse.checkResponseIsSuccess()) {
            throw new RuntimeException("在线处方信息推送失败");
        }
    }

    /**
     * 推送订单处方信息
     *
     * @param orderSnList 订单编号
     */
    @Override
    public void pushOnlineOrder(Set<String> orderSnList) {
        log.info("invoke pushOnlineOrder recomIds:{}", JSONObject.toJSONString(orderSnList));
        // 1.查看订单详情
        LambdaQueryWrapper<OmsOrderItemDO> queryOmsOrderDoWrapper = new LambdaQueryWrapper<OmsOrderItemDO>()
                .in(OmsOrderItemDO::getOrderSn, orderSnList)
                .eq(OmsOrderItemDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        List<OmsOrderItemDO> omsOrderItemDOList = omsOrderItemMapper.selectList(queryOmsOrderDoWrapper);
        if (CollectionUtil.isEmpty(omsOrderItemDOList)) {
            log.warn("根据订单编号未获取到订单详情，不处理，订单编号为：{}", JSONUtil.toJsonStr(orderSnList));
            return;
        }
        Map<String, Long> orderSnBusinessIdMap = Maps.newHashMapWithExpectedSize(omsOrderItemDOList.size());
        Map<String, OmsOrderItemDO> orderSnOmsOrderItemDOMap = Maps.newHashMapWithExpectedSize(omsOrderItemDOList.size());
        omsOrderItemDOList.forEach(omsOrderItemDO -> {
            orderSnBusinessIdMap.put(omsOrderItemDO.getOrderSn(), omsOrderItemDO.getBusinessId());
            orderSnOmsOrderItemDOMap.put(omsOrderItemDO.getOrderSn(), omsOrderItemDO);
        });
        // 2.根据处方id查询对应的问诊id
        Map<Long, Long> recommIdSessionIdMap = drMedicationRecomMapper.selectBatchIds(orderSnBusinessIdMap.values())
                .stream().collect(Collectors.toMap(DrMedicationRecom::getId, DrMedicationRecom::getSessionId, (v1, v2) -> v1));
        // 3.组装数据
        List<OnlineOrderRequest> onlineOrderRequestList = orderSnList.stream().map(orderSn -> {
            Long businessId = orderSnBusinessIdMap.get(orderSn);
            Long sessionId = recommIdSessionIdMap.get(businessId);
            OmsOrderItemDO omsOrderItemDO = orderSnOmsOrderItemDOMap.get(orderSn);
            return OnlineOrderRequest.builder()
                    .organID(organId)
                    .unitID(unitId)
                    .organName(organName)
                    .bussID(Objects.isNull(sessionId) ? "" : sessionId.toString())
                    .recipeUniqueID(businessId.toString())
                    .recipeID(businessId.toString())
                    .deliveryType("2")
                    .updateTime(DateUtils.localDateTimeToDate(omsOrderItemDO.getCreatedAt()))
                    .build();
        }).collect(Collectors.toList());
        // 4.调用获取结果
        SupervisionCommonResponse supervisionCommonResponse = executeSupervisionInterface(onlineOrderRequestList, SupervisionConstant.PROVINCE_DATA_UPLOAD_SERVICE_ID, SupervisionConstant.PROVINCE_DATA_UPLOAD_METHOD);
        if (!supervisionCommonResponse.checkResponseIsSuccess()) {
            throw new RuntimeException("在线处方核销信息推送失败");
        }
    }

    /**
     * 调用监管平台的公共方法
     *
     * @author liuqiuyi
     * @date 2024/6/28 14:47
     */
    private SupervisionCommonResponse executeSupervisionInterface(Object obj, String serviceId, String serviceMethod) {
        log.info("调用桐庐监管平台上传数据，请求的方法为：{}，请求的参数为：{}", serviceId + "_" + serviceMethod, JSONUtil.toJsonStr(obj));
        try {
            String requestBody = JSON.toJSONString(obj, SerializerFeature.DisableCircularReferenceDetect);
            String encryptRequestBody = AesUtil.encrypt(requestBody, aesEcodeKey);
            Map<String, String> headers = getHeaders(serviceId, serviceMethod, encryptRequestBody);

            HttpRequest request = HttpRequest
                    .post(PUSH_ONLINE_CONSULTATION_URL)
                    .addHeaders(headers)
                    .body(encryptRequestBody);

            log.info("调用监管平台的请求信息为:{}", request.toString());

            // TODO
//            HttpResponse response = request.execute();
//            log.info("调用桐庐监管平台上传数据，请求的结果为：{}", JSONUtil.toJsonStr(response));
//            return JSONUtil.toBean(response.body(), SupervisionCommonResponse.class);
            return new SupervisionCommonResponse(200, "");
        } catch (Exception e) {
            log.error("调用桐庐监管平台上传数据出现异常，请检查代码", e);
            throw new RuntimeException("监管平台上传数据失败！");
        }
    }


    private Map<String, String> getHeaders(String serviceId, String serviceMethod, String encryptRequestBody) throws Exception {
        Map<String, String> headers = Maps.newHashMap();
        headers.put("X-Service-Id", serviceId);
        headers.put("X-Service-Method", serviceMethod);
        headers.put("X-Ca-Timestamp", System.currentTimeMillis() + "");
        //请求唯一标识
        headers.put("X-Ca-Nonce", UUID.randomUUID().toString());
        //appkey
        headers.put("X-Ca-Appkey", appKey);
        headers.put("X-Ca-Encryption", "AES");
        String signature = ShaUtil.hmacSHA256EncryptToBase64(getSignature(encryptRequestBody, headers), appKeySecret);
        if (signatureLogEnable) {
            log.info("签名后数据:{}", signature);
        }
        //签名
        headers.put("X-Ca-Signature", signature);
        return headers;
    }

    private String getSignature(String encryptRequestBody, Map<String, String> headers) {
        String signStr = "requestBody=" + encryptRequestBody +
                "&secret=" + appKeySecret +
                "&X-Ca-Appkey=" + headers.get("X-Ca-Appkey") +
                "&X-Ca-Encryption=" + headers.get("X-Ca-Encryption") +
                "&X-Ca-Nonce=" + headers.get("X-Ca-Nonce") +
                "&X-Ca-Timestamp=" + headers.get("X-Ca-Timestamp") +
                "&X-Service-Id=" + headers.get("X-Service-Id") +
                "&X-Service-Method=" + headers.get("X-Service-Method");
        if (signatureLogEnable) {
            log.info("签名前数据:{}", signStr);
        }
        return signStr;
    }

    /**
     * 获取签名
     *
     * @param encryptparms aes加密后的接口请求参数
     */
    private String getSign(String encryptparms, Map<String, String> headers) {
        return "requestBody=" + encryptparms +
                "&secret=" + appKeySecret +
                "&X-Ca-Appkey=" + headers.get("X-Ca-Appkey") +
                "&X-Ca-Encryption=" + headers.get("X-Ca-Encryption") +
                "&X-Ca-Nonce=" + headers.get("X-Ca-Nonce") +
                "&X-Ca-Timestamp=" + headers.get("X-Ca-Timestamp") +
                "&X-Service-Id=" + headers.get("X-Service-Id") +
                "&X-Service-Method=" + headers.get("X-Service-Method");
    }

    /**
     * HmacSHA256加密
     *
     * @param content
     * @param secret
     * @return
     */
    public static String hmacSHA256Encrypt(String content, String secret) throws Exception {
        Mac mac = Mac.getInstance(HMAC_SHA_256);
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA_256);
        mac.init(keySpec);
        byte[] bytes = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        return new String(Hex.encodeHex(bytes));
    }

    /**
     * AES加密
     *
     * @param content
     * @param encryptKey
     * @return
     */
    public static String aesEncrypt(String content, String encryptKey) {
        if (content == null && encryptKey == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(PADDING);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptKey.getBytes(DEFAULT_ENCODING), KEY_ALGORITHM));
            return Base64.encodeBase64String(cipher.doFinal(content.getBytes(DEFAULT_ENCODING)));
        } catch (Exception e) {
            log.error("加密异常,加密前内容:{},加密key:{}", new Object[]{content, encryptKey, e});
            return null;
        }
    }
}