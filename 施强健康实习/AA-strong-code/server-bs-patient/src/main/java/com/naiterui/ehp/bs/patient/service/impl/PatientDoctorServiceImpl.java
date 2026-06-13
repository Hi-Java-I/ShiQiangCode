package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.RecommendDoctorResponse;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DoctorUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.DoctorDetailVO;
import com.drstrong.health.common.vo.PatientDoctorConsultInfoVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.drstrong.health.cooperation.hospital.model.bo.CheckStartReserveBO;
import com.drstrong.health.cooperation.hospital.model.request.HospitalIdInfoRequest;
import com.drstrong.health.cooperation.hospital.remote.api.CooperationHospitalRemoteApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.dto.request.DoctorTeamVestRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordPageRequest;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.AgencyTypeEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.mongodb.util.JSON;
import com.mysql.jdbc.exceptions.jdbc4.MySQLIntegrityConstraintViolationException;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.im.ApplyInterviewPramsBO;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.bo.patient.RevisitDoctorBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.constants.PayStatus;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.charge.DrServiceItems;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import com.naiterui.ehp.bp.support.context.ResourceHolder;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.event.EventUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.patient.bo.notice.OutlineMsg;
import com.naiterui.ehp.bs.patient.constants.PatientJumperEnum;
import com.naiterui.ehp.bs.patient.dao.*;
import com.naiterui.ehp.bs.patient.dao.mongo.MessageDao;
import com.naiterui.ehp.bs.patient.dto.bind.MyDoctorDTO;
import com.naiterui.ehp.bs.patient.dto.cure.TeamDoctorConsultDTO;
import com.naiterui.ehp.bs.patient.dto.doctor.MenopauseDoctorDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyEvaluationDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyEvaluationNewDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.EfficacyFeedbackDTO;
import com.naiterui.ehp.bs.patient.dto.evaluation.SatisfactionEvaluationDTO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.*;
import com.naiterui.ehp.bs.patient.handler.PatientBindDoctorMQHandler;
import com.naiterui.ehp.bs.patient.handler.IMGroupHandler;
import com.naiterui.ehp.bs.patient.handler.TeamDoctorConsultHandler;
import com.naiterui.ehp.bs.patient.handler.data.WxMsgEvent;
import com.naiterui.ehp.bs.patient.mapper.DrBusinessSwitchMapper;
import com.naiterui.ehp.bs.patient.mapper.DrRecordRelationMapper;
import com.naiterui.ehp.bs.patient.mapper.PatientDoctorMapper;
import com.naiterui.ehp.bs.patient.plus.CureFeignClientPlus;
import com.naiterui.ehp.bs.patient.plus.DoctorFeignClientPlus;
import com.naiterui.ehp.bs.patient.plus.ImServicePlus;
import com.naiterui.ehp.bs.patient.plus.UserFeignClientPlus;
import com.naiterui.ehp.bs.patient.prodocl.Message;
import com.naiterui.ehp.bs.patient.rpc.IRemoter;
import com.naiterui.ehp.bs.patient.rpc.im.IConsultSessionRemoter;
import com.naiterui.ehp.bs.patient.service.*;
import com.naiterui.ehp.bs.patient.service.message.IMessageSendService;
import com.naiterui.ehp.bs.patient.utils.*;
import com.naiterui.ehp.bs.patient.utils.cache.BaseParamCacheUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.validation.PatientValidation;
import com.naiterui.ehp.bs.patient.vo.consult.TeamDoctorConsultVO;
import com.naiterui.ehp.bs.patient.vo.doctor.*;
import com.naiterui.ehp.bs.patient.vo.parameters.DepartmentVO;
import com.naiterui.ehp.bs.patient.vo.patient.PatientAssistantVO;
import com.naiterui.ehp.bs.patient.vo.patient.PatientVO;
import com.naiterui.ehp.bs.patient.vo.patient.PersonalRelation;
import com.naiterui.ehp.bs.patient.vo.remote.DoctorSearchVO;
import com.naiterui.ehp.bs.patient.vo.remote.ResponseObject;
import com.naiterui.ehp.bs.patient.vo.requestparam.QueryDoctorParam;
import com.naiterui.ehp.bs.patient.vo.team.DrTeamInfoVO;
import com.naiterui.ehp.bs.patient.vo.team.PatientTeamVO;
import com.naiterui.ehp.bs.wechat.protocol.params.CodeActionInfo;
import com.naiterui.ehp.bs.wechat.protocol.result.QrCodeResult;
import com.naiterui.ehp.bs.wechat.service.IAccessTokenService;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import com.naiterui.ehp.bs.wechat.service.IWebAuthorizeApiService;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.SetUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.awt.*;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URLEncoder;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 患者医生关系管理业务实现
 *
 * @version 2015年6月22日 下午12:04:01 by Amber
 * @see IPatientDoctorService
 */

@Slf4j
@Service
public class PatientDoctorServiceImpl implements IPatientDoctorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientDoctorServiceImpl.class);

    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private MessageDao messageDao;

    @Autowired
    private IDepartmentDao departmentDao;

    @Autowired
    private IDoctorChargeService doctorChargeService;

    @Autowired
    private IRewardPropDao rewardPropDao;

    @Autowired
    private IRewardService rewardService;

    @Autowired
    private IRewardDao rewardDao;

    @Autowired
    private IPayInfoService payInfoService;

    @Autowired
    private IConsultSessionDao consultSessionDao;

    @Autowired
    private IPayInfoDao payInfoDao;

    @Autowired
    private IPayInfoItemDao payInfoItemDao;

    @Autowired
    private IDoctorChargeDao doctorChargeDao;

    @Autowired
    private IHospitalDao hospitalDao;

    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;

    @Autowired
    private IDrServiceItemService drServiceItemService;

    @Autowired
    private IDrMessageConsultChargeDao drMessageConsultChargeDao;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IConsultSessionRemoter consultSessionRemoter;

    @Autowired
    private IRemoter remoter;

    @Autowired
    private ICustomMsgApiService customMsgApiService;

    @Autowired
    private IWebAuthorizeApiService webAuthorizeApiServiceImpl;

    @Autowired
    private EmrFeginClient emrFeginClient;

    @Autowired
    private ImFeginClient imFeginClient;

    @Autowired
    private IPatientDoctorService patientDoctorService;

    @Autowired
    private PatientDoctorMapper patientDoctorMapper;

    @Autowired
    private ITemplateNoticeService templateNoticeService;

    @Autowired
    private IConsultSessionService consultSessionService;

    @Autowired
    private IMessageSendService messageSendService;

    @Autowired
    private IMessageConsultOrderService messageConsultOrderService;

    @Autowired
    private IAccessTokenService accessTokenService;

    @Autowired
    private IMGroupHandler impGroupHandler;

    @Autowired
    CureFeignClient cureFeignClient;

    @Autowired
    private CureFeignClientPlus cureFeignClientPlus;

    @Autowired
    private UcUserFacade userFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private CooperationHospitalRemoteUtils cooperationHospitalRemoteUtils;

    @Resource
    private CooperationHospitalRemoteApi cooperationHospitalRemoteApi;

    @Resource
    private DrBusinessSwitchMapper drBusinessSwitchMapper;

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Autowired
    private DoctorFeignClientPlus doctorFeignClientPlus;

    @Autowired
    private DoctorAssistantFeignClient assistantFeignClient;

    @Autowired
    private IDrTeamPatientPoolService patientPoolService;

    @Autowired
    private TeamDoctorConsultHandler consultHandler;

    @Resource
    private PatientBindDoctorMQHandler patientBindDoctorMQHandler;

    @Resource
    private DrRecordRelationMapper drRecordRelationMapper;

    @Resource
    private ImServicePlus imServicePlus;

    @Resource
    private UserFeignClientPlus userFeignClientPlus;

    @Value(value = "${bs.patient.forceRemove:true}")
    private boolean patientForceRemove;

    @Value("#{'${team.doctor.blocked.list}'.split(',')}")
    private List<Long> blockedUcDoctorIds;

    @Value("${bs.patient.menopause.doctor}")
    private String menopauseDoctor;
    @Value("${bs.patient.menopause.doctor.new}")
    private String menopauseDoctorNew;

    @Value("#{'${bs.patient.find.doctor.need.city.from:ACT_GNQ}'.split(',')}")
    private List<String> needCityFrom;

    private static final String DEFAULT_KEY = "0";

    private static final String DEFAULT_CODE = "ACT_GNQ";

    /**
     * 根据患者id查询患者的所有私人医生列表ids
     *
     * @param patientId
     * @return
     * @Description IDoctorDao.getMyPrivateDoctor()
     * @Author linhf
     * @Date 2016年4月14日
     * @since 1.0.0
     */
    @Override
    public PageVO<DoctorVO> getMyPrivateDoctor(Long patientId, int page, int num, Integer accountStatus) {
        PageVO<DoctorVO> pageVo = new PageVO<>();
        // 根据条件查询医生集合
        Map<String, Object> resultMap = this.doctorDao.getMyPrivateDoctor(patientId, page, num, accountStatus);
        // 获取医生列表
        List<Object[]> list = (List<Object[]>) resultMap.get("list");

        Iterator it = list.iterator();// 查询医生 科室
        Iterator its = list.iterator();// 查询医生信息
        // 从缓存里获取医生科室信息
        Map<Long, String> dMap = new HashMap<>();
        StringBuilder departmentIds = new StringBuilder();// 科室ids

        // 缓存中获取科室信息
        while (it.hasNext()) {
            Object[] obj = (Object[]) it.next();
            if (obj[4] != null && Integer.parseInt(obj[4].toString()) != 0) {// 存在科室，且非自定义
                // 缓存中获取科室信息
                DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(NumberUtils.toInt(obj[4].toString()));
                if (departmentVO != null) {// 缓存中存在科室
                    dMap.put(Long.parseLong(obj[4].toString()), departmentVO.getName());
                } else {
                    departmentIds
                            .append(departmentIds.length() <= 0 ? NumberUtils.toInt(obj[4].toString()) : "," + NumberUtils.toInt(
                                    obj[4].toString()));// 缓存中未查询到的科室信息
                }
            }
        }

        // 缓存没有科室信息，数据库读取
        if (departmentIds.length() > 0) {
            List<Department> departmentList = this.departmentDao.getDepartmentList(departmentIds.toString());
            for (Department dep : departmentList) {
                dMap.put(dep.getId().longValue(), dep.getName());// 持久层查出的科室列表：key=id，value=科室名称
            }
        }
        List<DoctorVO> resultList = new ArrayList<>();
        while (its.hasNext()) {
            Object[] obj = (Object[]) its.next();
            DoctorVO vo = new DoctorVO();
            vo.setDoctorId(Long.parseLong(obj[0].toString()));// 医生id
            vo.setName(obj[1].toString());// 医生名称
            vo.setStatus(Integer.parseInt(obj[2].toString()));// 状态
            vo.setPhoto(null != obj[3] ? ImgUtil.getFilePath(obj[3].toString()) : "");// 头像地址
            // 科室名
            if (null == obj[4] || StringUtils.isEmpty(obj[4].toString())) {
                vo.setDepartment(null == obj[5] ? "" : obj[5].toString());
            } else {
                vo.setDepartment(null == dMap.get(Long.parseLong(obj[4].toString())) ? "" : dMap.get(NumberUtils.toLong(obj[4].toString())));// 科室名
            }
            // 职称
            vo.setTitle(null != obj[6] ? TitleUtil.getTitle(NumberUtils.toInt(obj[6].toString())) : "");
            // 账户状态0:正常，1:禁用
            vo.setAccountStatus(null != obj[7] ? NumberUtils.toInt(obj[7].toString()) : null);
            resultList.add(vo);
        }

        pageVo = CustomizedPageConvertor.buildPageVOWithCustom(page, num <= 0 ? 1 : num, resultList,
                NumberUtils.toInt(resultMap.get("totalCount").toString()));
        return pageVo;
    }

    /**
     * 医患绑定成功发送消息
     *
     * @param patient
     */
    @Override
    public void sendBindSuccessMessage(Patient patient, Doctor doctor) {
        try {
            log.info("sendCustomMessageToPatientToPlatformGroupWithPdByAdmin 医患绑定成功发送消息 patient ucUserId:{}", patient.getUcUserId());
            Map<String, Object> map = new HashMap<>();
            map.put("content", MsgTypeEnum.PATIENT_BIND_DOCTOR_NEW.getDesc());
            map.put("toPatient", MsgTypeEnum.PATIENT_BIND_DOCTOR_NEW.getDesc());
            map.put("toPatientLinkMsg", "发起问诊");
            map.put("toDa", "患者绑定医生成功，");
            map.put("toDaLinkMsg", "查看绑定的医生");
            map.put("ucDoctorId", doctor.getUcUserId());
            map.put("doctorId", doctor.getId());
            map.put("doctorName", doctor.getName());
            PatientGroupChatIdDTO groupChatIdDTO = imServiceApi.getPatientGroupChatIdByGroupType(patient.getUcUserId(), doctor.getUcUserId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()).getData();
            if (Objects.nonNull(groupChatIdDTO)) {
                map.put("groupId", groupChatIdDTO.getGroupId());
            }
            imServiceApi.sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(patient.getUcUserId(), String.valueOf(MsgTypeEnum.PATIENT_BIND_DOCTOR_NEW.getBusinessType()), map);
        } catch (Exception e) {
            log.error("发送绑定成功消息失败 e:{}", e.toString());
        }
    }

    @Override
    public PersonalRelation addPersonalDoctor(Long doctorId, Long patientId, Integer firstRecom, int soucre) throws Exception {
        Patient patient = this.patientDao.get(patientId);
        Doctor doctor = this.doctorDao.get(doctorId);
        PersonalRelation personalRelation = this.addPersonalDoctor(patient, doctor, soucre);
        // 设置首推医生
        if (firstRecom == 1) {
            patient.setRecomDoctor(doctorId);
            // 注册来源为推荐
            patient.setRegistSource(PatientConstant.REGIST_SOURCE_RECOM);
            this.patientDao.saveOrUpdatePatient(patient);
        }
        if(soucre == 10){
            // 医患绑定成功发送消息
            sendBindSuccessMessage(patient,doctor);
        }
        // TODO 与产品讨论这块逻辑先不做，需要重新设计方案
//        try {
//            patientLeaveGroup(patient.getUcUserId());
//        }catch (Exception e){
//            log.error("导诊群绑定医生且健管退群后，对该患者做退群操作；失败! e:{}",e.toString());
//        }
        return personalRelation;

    }

    /**
     * 导诊群绑定医生且健管退群后，对该患者做退群操作
     *
     * @param ucPatientId 患者ucId
     */
    private void patientLeaveGroup(@NonNull Long ucPatientId) {
        log.info("导诊群绑定医生且健管退群后，对该患者做退群操作；patientId :{}", ucPatientId);
        if (!patientForceRemove) {
            log.warn("导诊群绑定医生且健管退群后，对该患者做退群操作 配置关闭");
            return;
        }
        // 查询患者导诊群
        PatientGroupChatIdDTO patientGroupChatIdDTO = getGroupInfo(ucPatientId, null);
        if (patientGroupChatIdDTO == null || StringUtils.isBlank(patientGroupChatIdDTO.getGuideConsultGroupId())) {
            log.info("导诊群绑定医生且健管退群后，对该患者做退群操作;未查询导诊群");
            return;
        }
        String guideConsultGroupId = patientGroupChatIdDTO.getGuideConsultGroupId();
        CommonResponse<GroupMemberVO> commonResponse = imServiceApi.getGroupMembersInfo(guideConsultGroupId, ucPatientId, null);
        if (!commonResponse.isSuccess() || commonResponse.getData() == null) {
            log.info("导诊群绑定医生且健管退群后，对该患者做退群操作;未查询导群组成员");
            return;
        }
        if (commonResponse.getData().getDoctorAssistantInfos().stream().anyMatch(i -> !Boolean.TRUE.equals(i.getDeleteFlag()))) {
            log.info("导诊群绑定医生且健管退群后，对该患者做退群操作;健管未退群");
            return;
        }
        CommonResponse<Void> commonResponse1 = imServiceApi.forceRemove(guideConsultGroupId);
        log.info("将患者移除导诊群成功: {}", commonResponse1);
    }


    public PatientGroupChatIdDTO getGroupInfo(Long ucPatientId, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        if (response.isSuccess() && response.getData() != null) {
            return response.getData();
        } else {
            return new PatientGroupChatIdDTO();
        }
    }

    /**
     * <绑定医生></p>
     * 设置医生和患者的私人医生关系
     *
     * @param patient 患者实体
     * @param doctor  医生实体
     * @return
     * @throws BusinessException PersonalRelation <返回值描述>
     * @Throws 异常信息
     * @History 2015年11月5日 下午11:16:24 by Amber
     */
    private PersonalRelation addPersonalDoctor(Patient patient, Doctor doctor, int source) throws Exception {

        // 患者信息校验
        // 患者不存在
        if (patient == null || patient.getId() == null) {
            LOGGER.error("addPersonalDoctor Error ; patient not exist : patientId {}, doctorId {}", null, doctor == null ? null : doctor.getId());
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("addPersonalDoctor Error ; patient account status wrong : patientId {}, doctorId{}", patient.getId(),
                    doctor == null ? null : doctor.getId());
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }

        // 医生信息校验
        if (doctor == null || doctor.getId() == null) {
            LOGGER.error("addPersonalDoctor Error ; doctor not exist : patientId {}, doctorId {}", patient.getId(), null);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        // 医生账号被禁用
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("addPersonalDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patient.getId(), doctor.getId());
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_ACCOUNT_ERROR);
        }

        Long patientId = patient.getId();
        Long doctorId = doctor.getId();

        PatientPersonDoctor patientPersonDoctor = this.patientPersonDoctorDao.get(new PatientPersonDoctorPK(patientId, doctorId));
        if (patientPersonDoctor != null) {
            if (patientPersonDoctor.getRelationFlag() == PatientPersonDoctor.RELATION_FLAG_DELETE) {
                LOGGER.debug("医患关系已经删除 doctorId:{} patientId:{}", doctorId, patientId);
                throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_RELATION_DELETE);
            } else {
                //使用ResourceHolder回传患者id
                ResourceHolder.bindResource("patientId", patient.getId());
                // 已经绑定，无需再绑定
                LOGGER.error("addPersonalDoctor Error ; have bound : patientId {}, doctorId {}", patient.getId(), doctor.getId());
                throw new PatientBusinessException(ExceptionCodes.HAVE_BOUND);
            }
        }

        // 绑定私人医生关系
        try {
            this.patientDao.addPersonalDoctor(doctorId, patientId, source);
            patientBindDoctorMQHandler.sendPatientBindDoctorMQ(patient.getUcUserId(), doctor.getUcUserId(), source);
        } catch (Exception e) {
            // 同一用户重复请求会引起唯一建索引冲突，此处对此类异常做处理，终止第二次请求
            Exception target = (Exception) e.getCause();
            // 最底层异常
            while (target.getCause() != null) {
                target = (Exception) target.getCause();
            }
            // 主键外键冲突
            if (target instanceof MySQLIntegrityConstraintViolationException) {
                LOGGER.error("double savePatientPersonalDoctor!! patientId {}, doctorId {} ", doctorId, patientId);
            } else {
                // 其他异常增加日志记录
                LOGGER.error("error savePatientPersonalDoctor!! patientId {}, doctorId {} ", doctorId, patientId, e);
                throw new PatientBusinessException(ExceptionCodes.FAILED);
            }
        }

        // 解除关注关系
        if (this.patientDao.existAttendRelation(patientId, doctor.getId())) {
            this.deleteAttend(patientId, doctor.getId());
        }

        // 获取患者的个人医生信息
        PersonalRelation personalRelation = this.findPersonalDoctor(doctor, patient);

        // 更新患者最新绑定医生缓存
        DoctorVO newPersonal = this.buildNewPersonalDoctor(doctor);

        newPersonal.setBindTime(System.currentTimeMillis());
        PatientCacheUtil.addPatientNewPersonalDoctorToRedis(patientId, newPersonal);

        // 优先级低，避免影响原有妥投回调逻辑 by mudou
        /*try {
            this.scaleService.saveMouthTest(doctorId, patientId, patient.getOpenId());
            this.scaleService.publishEdu(doctor, patientId);
        } catch (Exception e) {
            LOGGER.error("[患者扫码量表信息存储]saveScaleRemind ERROR ", e);
        }*/
        //绑定私人医生后，设置医生图文咨询费
        //this.remoter.addDoctorDefaultMessageCharge(patientId, doctorId);
        // 异步处理通知
        NoticeUtil.newPatientNotice(doctorId, patientId);
        return personalRelation;
    }

    @Override
    public PersonalRelation findPersonalDoctorByIds(Long doctorId, Long patientId) throws BusinessException {
        Patient patient = this.patientDao.get(patientId);
        Doctor doctor = this.doctorDao.get(doctorId);
        return this.findPersonalDoctor(doctor, patient);
    }

    @Override
    public DoctorVO addAttendDoctor(Long patientId, Long doctorId) throws BusinessException {
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("addAttendDoctor Error ; patient not exist : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("addAttendDoctor Error ; patient account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }

        Doctor doctor = this.doctorDao.get(doctorId);
        // TODO:密钥校验

        if (doctor == null || doctor.getAccountStatus() != 0) {
            LOGGER.error("addAttendDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        // 已经关注无需再关注
        if (this.patientDao.existAttendRelation(patientId, doctorId)) {
            LOGGER.error("addAttendDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.HAVE_ATTENDED);
        }

        // 关注医生
        this.patientDao.attendDoctor(doctorId, patientId);

        DoctorVO doctorVo = new DoctorVO();
        doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_ATTEND);
        return doctorVo;
    }

    @Override
    public DoctorVO deleteAttend(Long patientId, Long doctorId) throws BusinessException {
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("deleteAttend Error ; patient not exist : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("deleteAttend Error ; patient account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 不存在关注关系，不需要解除关注
        if (!this.patientDao.existAttendRelation(patientId, doctorId)) {
            LOGGER.error("deleteAttend Error ; no attention : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.HAVE_NO_ATTENTION);
        }

        // 删除关联关系
        this.patientDao.cancelAttend(patientId, doctorId);
        DoctorVO doctorVo = new DoctorVO();
        doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_NULL);
        return doctorVo;
    }

    @Override
    public PageVO<DoctorVO> getMyDoctors(Long patientId, int page, int num) throws BusinessException {
        Patient patient = this.patientDao.get(patientId);

        PatientValidation.accountStatusValidate(patient, String.format("getMyDoctors Error ; patient not exist : patientId %s", patientId));

        this.patientService.isAllDoctorsDisable(patientId);

        Page<DoctorVO> doctorPage = this.doctorDao.getMyDoctors(patientId, page, num);
        List<DoctorVO> results = doctorPage.getResult();
        // 获取医生信息
        this.getDoctorDetailInfo(patientId, results, null);
        //问诊状态
        List<Long> doctorIds = results.stream().map(DoctorVO::getDoctorId).collect(Collectors.toList());
        Map<Long, Integer> status = messageConsultOrderService.getStatus(patientId, doctorIds);
        results.forEach(doctorVO -> {
            doctorVO.setConsultStatus(status.get(doctorVO.getDoctorId()));
        });

        return CustomizedPageConvertor.pageConvert(doctorPage, results);
    }

    private void setDoctorTeamHasVest(PageVO<DoctorVO> doctorVOPageVO,Long ucPatientId) {
        List<DoctorTeamVestRequest> request = doctorVOPageVO.getResult().stream().map(i -> {
            DoctorTeamVestRequest doctorTeamVestRequest = new DoctorTeamVestRequest();
            doctorTeamVestRequest.setUcPatientId(ucPatientId);
            doctorTeamVestRequest.setUcDoctorId(i.getDoctorUserId());
            return doctorTeamVestRequest;
        }).collect(Collectors.toList());
        List<DoctorTeamVestResponse> responses = userFeignClientPlus.batchDoctorTeamVest(request);
        if (CollUtil.isEmpty(responses)) {
            return;
        }
        Map<Long, DoctorTeamVestResponse> doctorVOInfoMap = responses.stream().collect(Collectors.toMap(DoctorTeamVestResponse::getUcDoctorId, Function.identity(), (k1, k2) -> k1));
        doctorVOPageVO.getResult().forEach(i -> {
            if (Objects.nonNull(doctorVOInfoMap.get(i.getDoctorUserId()))) {
                i.setDoctorTeamVestResponse(doctorVOInfoMap.get(i.getDoctorUserId()));
            }
        });
    }


    @Override
    public PageVO<DoctorVO> getMyDoctorsByUserCenter(Long patientUserId, MyDoctorDTO myDoctorDTO) throws BusinessException {
        //根据用户中心查询关注的医生
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<PatientPoolVO> page2 = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(myDoctorDTO.getPage(), myDoctorDTO.getNum());
        IPage<DoctorVO> myDoctorPage = patientDoctorMapper.getMyDoctorByUcPatientId(page2, patientUserId, myDoctorDTO.getUcDoctorIds());
        Page<DoctorVO> doctorPage = Page.buildPage((int) myDoctorPage.getCurrent(), (int) myDoctorPage.getSize(), myDoctorPage.getRecords(), myDoctorPage.getTotal());
        List<DoctorVO> results = doctorPage.getResult();

        if (CollectionUtils.isEmpty(results)) {
            return CustomizedPageConvertor.pageConvert(doctorPage, results);
        }

        // 查询医生信息
        List<Long> ucDoctorIds = doctorPage.getResult().stream().map(DoctorVO::getDoctorUserId).collect(Collectors.toList());
        Page<DoctorVO> doctorsByUcDoctorId = doctorDao.getDoctorsByUcDoctorId(ucDoctorIds, 1, doctorPage.getPageSize());
        Map<Long, DoctorVO> doctorVOInfoMap = doctorsByUcDoctorId.getResult().stream().collect(Collectors.toMap(DoctorVO::getDoctorUserId, Function.identity(), (k1, k2) -> k1));
        results.forEach(i -> {
            if (Objects.nonNull(doctorVOInfoMap.get(i.getDoctorUserId()))) {
                BeanUtils.copyProperties(doctorVOInfoMap.get(i.getDoctorUserId()), i);
            }
            // 医生头像地址会重复，重新设置值
            i.setPhoto(i.getPhotoStr());

            if (StrUtil.isNotEmpty(i.getCommonConfigItem())) {
                DoctorCommonConfigItemDto doctorCommonConfigItemDto = com.alibaba.fastjson.JSON.parseObject(i.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
                i.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
            }
            i.setAgencyName(AgencyTypeEnum.getDescriptionByValue(i.getAgencyId()));
        });

        // 获取医生信息
        this.getDoctorDetailInfo(patientUserId, results, null);

        //问诊状态  问诊状态改为从Cure服务获取
//        List<Long> doctorIds = results.stream().map(DoctorVO::getDoctorId).collect(Collectors.toList());
//        Map<Long, Integer> status = messageConsultOrderService.getStatus(patientUserId, doctorIds);
        List<Integer> hospitalIds = results.stream().map(DoctorVO::getHospitalId).collect(Collectors.toList());
        Map<Integer, List<CureServicePackVO>> data;
        if (!CollectionUtils.isEmpty(hospitalIds)) {
            List<Integer> serviceOnHospital = patientDoctorMapper.getServiceOnHospital(hospitalIds);
            log.info("get hospitalIds, before:{}, after:{}", hospitalIds, serviceOnHospital);
            if (!CollectionUtils.isEmpty(serviceOnHospital)) {
                data = cureFeignClient.checkServiceOnBatch(serviceOnHospital, patientUserId).getData();
            } else {
                data = new HashMap<>();
            }
        } else {
            data = new HashMap<>();
        }
        results.forEach(doctorVO -> {
            doctorVO.setCureServicePackVOS(data.get(doctorVO.getHospitalId()));
//            doctorVO.setConsultStatus(status.get(doctorVO.getDoctorId()));
        });

        //从问诊服务获取问诊状态和问诊诊费
        List<Long> doctorUserIds = results.stream().map(DoctorVO::getDoctorUserId).collect(Collectors.toList());
        CommonResponse<List<PatientDoctorConsultInfoVO>> result = cureFeignClient.getConsultInfoByDoctorAndPatient(patientUserId, doctorUserIds);
        log.info("调用 crue 获取问诊状态: code:{}, msg:{}", result.getCode(), result.getMsg());
        if (!result.isSuccess()) {
            log.error("调用 crue 获取问诊状态和诊费是失败，返回参数：[{}]", result);
        }
        List<PatientDoctorConsultInfoVO> resultData = result.getData();
        Map<Long, PatientDoctorConsultInfoVO> map = Optional.ofNullable(resultData).orElse(new ArrayList<>())
                .stream().collect(Collectors.toMap(PatientDoctorConsultInfoVO::getDoctorId, Function.identity()));

        List<DoctorVO> finalResult = results.stream().map(doctorVO -> {
            PatientDoctorConsultInfoVO patientDoctorConsultInfoVO = map.get(doctorVO.getDoctorUserId());
            if (patientDoctorConsultInfoVO != null) {
                doctorVO.setConsultStatus(patientDoctorConsultInfoVO.getConsulting() ? DoctorVO.FREE_CONSULT : DoctorVO.NO_CONSULT);
                doctorVO.setConsultCost(patientDoctorConsultInfoVO.getCharge());
            }
            return doctorVO;
        }).collect(Collectors.toList());


        //远程校验是否合作医院及 开启预约挂号开关
        List<HospitalIdInfoRequest> hospitalIdInfoRequests = new ArrayList<>(finalResult.size());
        for (DoctorVO doctorVO : finalResult) {
            if (doctorVO.getDepartmentId() == null || doctorVO.getHospitalId() == null) {
                continue;
            }
            HospitalIdInfoRequest hospitalIdInfoRequest = new HospitalIdInfoRequest();
            hospitalIdInfoRequest.setHospitalId(Long.valueOf(doctorVO.getHospitalId()));
            hospitalIdInfoRequest.setDepartmentId(Long.valueOf(doctorVO.getDepartmentId()));
            hospitalIdInfoRequests.add(hospitalIdInfoRequest);
        }
        //空集合返回
        if (CollectionUtils.isEmpty(hospitalIdInfoRequests)) {
            return CustomizedPageConvertor.pageConvert(doctorPage, finalResult);
        }
        log.info("开始调用远程接口调用:{}", finalResult);
        Result<List<CheckStartReserveBO>> listResult = cooperationHospitalRemoteApi.listCheckStartReserve(hospitalIdInfoRequests);
        log.info("校验远程接口调用结果:{}", listResult);
        checkCooper(listResult, finalResult);

        Map<Long, List<DoctorCooperationInfoResponse>> cooperationInfoMap = doctorFeignClientPlus.getCooperationInfoByDoctorIds(new DoctorCooperationInfoRequest(finalResult.stream().map(DoctorVO::getDoctorId).collect(Collectors.toList()),new ArrayList<>()));
        finalResult.forEach(doctorVo -> {
            doctorVo.setCooperationInfoResponses(cooperationInfoMap.get(doctorVo.getDoctorId()));
        });
        // 设置群聊id
        setImGroupId(patientUserId,results);

        // 查询医生电话咨询配置是否开启,ucPatient默认查询为0L的，status默认查询为开启的。
        List<DoctorConsultationFeeConfigVo> configs = cureFeignClientPlus.getDoctorPhoneConfiguration(new HashSet<>(ucDoctorIds), null, null);
        Map<Long, List<DoctorConsultationFeeConfigVo>> configMap = configs.stream().collect(Collectors.groupingBy(DoctorConsultationFeeConfigVo::getUcDoctorId));
        finalResult.forEach(doctorVO -> {
            doctorVO.setIsOpenPhone(CollectionUtil.isEmpty(configMap.get(doctorVO.getDoctorUserId())) ? 0 : 1);
        });

        // 查询视频咨询配置是否开始
        List<DoctorConsultationFeeConfigVo> videoConfigs = cureFeignClientPlus.getDoctorVideoConfiguration(new HashSet<>(ucDoctorIds), null, null);
        Map<Long, List<DoctorConsultationFeeConfigVo>> videoConfigMap = videoConfigs.stream().collect(Collectors.groupingBy(DoctorConsultationFeeConfigVo::getUcDoctorId));
        finalResult.forEach(doctorVO -> {
            doctorVO.setIsOpenVideo(CollectionUtil.isEmpty(videoConfigMap.get(doctorVO.getDoctorUserId())) ? 0 : 1);
        });




        PageVO<DoctorVO> doctorVOPageVO = CustomizedPageConvertor.pageConvert(doctorPage, finalResult);
        setDoctorTeamHasVest(doctorVOPageVO, UserUtil.getUserId());
        return doctorVOPageVO;
    }

    @Override
    public void applyInquiry(String openId) throws BusinessException {
        Patient patient = this.patientDao.getPatientByOpenId(openId);
        // 客服电话
        if (patient == null || patient.getAccountStatus() != 0) {
            // 客服消息——>很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务");
            return;
        }

        if (Patient.REAL_STATUS_SUCCESS != patient.getStatus()) {
            //患者未认证：客服消息——>您还未完善个人信息，点击完善(个人信息认证链接)
//            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "感谢您信任并使用施强健康，线上问诊需实名认证，否则无法咨询医生，感谢您的配合。\n----------\n" +
//                    webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
//                            PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(), "点击完成认证"));
//            return;
        }

        Long doctorId;
        String doctorStr = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM, patient.getId().toString());
        if (StringUtils.isNumeric(doctorStr)) {
            doctorId = Long.valueOf(doctorStr);
        } else {
            List<PatientPersonDoctor> patientDoctorList = patientPersonDoctorDao.getPersonPatientBindDoctor(patient.getId());
            if (patientDoctorList.size() <= 0) {
                // 无关联医生：客服消息——>抱歉，您的消息未能发送成功，请先扫描医生二维码吧。
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "抱歉，您的消息未能发送成功，请先扫描医生二维码吧。");
                return;
            } else if (patientDoctorList.size() > 1) {
                // 多个关联医生：客服消息——>请先选择您要咨询的医生(医生列表链接)
                customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "请先选择您要咨询的医生。" +
                        webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                                PatientJumperEnum.DOCTOR_LIST.encodeWxParamStr(), "医生列表"));
                return;
            } else {
                // 一个关联医生：修改患者指向医生为该医生
                doctorId = patientDoctorList.get(0).getPersonPK().getDoctorId();
            }
        }
        // 医生账户状态
        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            // 客服消息——>无法获取医生信息，请联系客服
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "很抱歉，无法获取医生信息，请联系客服");
            return;
        } else if (doctor.getAccountStatus() == 1) {
            // 客服消息——>你关注的XXX医生已关闭在线问诊服务，如想进一步了解病情，请移步线下咨询！
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "您关注的" + doctor.getName() + "医生已关闭在线问诊服务，如想进一步了解病情，请移步线下咨询!");
            return;
        }

        ApplyInterviewPramsBO applyInterviewPramsBO = new ApplyInterviewPramsBO();
        applyInterviewPramsBO.setPatientId(patient.getId());
        applyInterviewPramsBO.setDoctorId(doctorId);
        applyInterviewPramsBO.setApplyType(ApplyInterviewPramsBO.PATIENT_TYPE);
        DoctorVO doctorVo = this.patientDoctorService.getDoctorDetail(doctorId, patient.getId());
        applyInterviewPramsBO.setDoctorName(doctorVo.getName());
        imFeginClient.applyInquiry(applyInterviewPramsBO);
    }

    /**
     * @param patientId
     * @param results
     * @throws BusinessException
     * @Title: getDoctorDetailInfo
     * @author: chengqiang
     * @Description: 设置医生详细信息
     * @date: 2018年8月8日 下午5:33:09
     * @return: void
     */
    private void getDoctorDetailInfo(Long patientId, List<DoctorVO> results, Long doctorId) throws BusinessException {
        if (CollectionUtils.isEmpty(results)) {
            return;
        }
        List<Long> doctorIdList = new ArrayList<>();
        Set<Integer> hospitalIdSet = new HashSet<>();
        for (DoctorVO vo : results) {
            doctorIdList.add(vo.getDoctorId());
            hospitalIdSet.add(vo.getHospitalId());
            // 设置选中医生
            if (null != doctorId && vo.getDoctorId().equals(doctorId)) {
                vo.setChecked(true);
            }
        }

        // 获取医生开通服务集合 key:医生id value：服务信息
        Map<Long, DrServiceItems> drServiceItemsMap = this.drServiceItemService.getDoctorChargeItemsMap(doctorIdList);
        // 医生收费信息集合 key:医生id；value收费信息
        Map<Long, DoctorCharge> drChargeMap = this.doctorChargeDao.getChargeMap(doctorIdList, DrChargeConfig.TYPE_VIDEO);
        // 相关医院集合 key：医院id；value：医院
        Map<Integer, Hospital> hospitalMap = this.hospitalDao.getHospitalMap(hospitalIdSet);

        // 图文咨询集合key：医生id value：收费金额
        Map<Long, Integer> consultCostMap = new HashMap<>();
        // 图文咨询付费状态集合 key：医生id value：是否付费
        Map<Long, Boolean> consultPayStatusMap = new HashMap<>();
        if (doctorIdList.size() > 0) {
            consultCostMap = this.drMessageConsultChargeDao.getChargeListByPatientId(patientId, doctorIdList);
            Long[] dids = new Long[doctorIdList.size()];
            //原来切换医生需要先支付问诊费，现在不需要
//            consultPayStatusMap = this.consultSessionRemoter.aliveMap(patientId, doctorIdList.toArray(dids));
            doctorIdList.forEach(d -> consultPayStatusMap.put(d, true));
            // this.drMessageConsultOrderService.findPayStatusByPatientAndDoctors(patientId,
            // doctorIdList);
        }

        // 医生科室名处理
        for (DoctorVO vo : results) {
            // 科室
            if (vo.getDepartmentId() != null && vo.getDepartmentId() != 0) {// 存在科室，且非自定义
                // 医生有科室，先从缓存查询科室信息
                DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(vo.getDepartmentId());
                if (departmentVO != null) {
                    // 设置患者科室
                    vo.setDepartment(departmentVO.getName());
                } else {
                    // 缓存中没有则去读库查询
                    Department department = this.departmentDao.get(vo.getDepartmentId());
                    if (department != null) {
                        // 设置患者科室
                        vo.setDepartment(department.getName());
                    }
                }
            } else {
                vo.setDepartment(vo.getDepartment() == null ? "" : vo.getDepartment());
            }

            // 医院信息设置
            Hospital hospital = hospitalMap.get(vo.getHospitalId());
            if (hospital != null) {
                vo.setHospital(hospital.getName());
            }

            // 图文咨询费用，新版不再用屏蔽by xuchong
            // setDoctorChargeInfo(vo);

            // 设置患者发送的最后一条消息
            vo.setMessage(this.getFirstMesageByPD(patientId, vo.getDoctorId()));

            // 设置当前患者未支付账单数 新版不在用屏蔽by xuchong
            // vo.setNoPayNum(unPayNum);

            Integer consultCost = consultCostMap.get(vo.getDoctorId()) != null ? consultCostMap.get(vo.getDoctorId()) : 0;
            // 会话是否收费
            vo.setConsultPayType(consultCost > 0 ? CommonConstant.CONSULT_PAYTYPE_CHARGE : CommonConstant.CONSULT_PAYTYPE_FREE);
            // 图文咨询费用
            vo.setConsultCost(consultCost);
            // 图文支付状态
            boolean sessionAlive = consultPayStatusMap.get(vo.getDoctorId()) == null ? false : consultPayStatusMap.get(vo.getDoctorId());
            vo.setPayStatus(sessionAlive ? DrMessageConsultOrder.MESSAGE_PAY_STATUS_YES : DrMessageConsultOrder.MESSAGE_PAY_STATUS_NO);
            // 在线状态，默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
            vo.setStatus(1);

            if (drServiceItemsMap != null && drServiceItemsMap.get(vo.getDoctorId()) != null
                    && drServiceItemsMap.get(vo.getDoctorId()).validateOpenItem(DrChargeConfig.TYPE_VIDEO)) {
                // 获取医生服务信息
                DoctorCharge doctorCharge = drChargeMap.get(vo.getDoctorId());
                Integer videoCost = (doctorCharge.getCharge() != null) ? doctorCharge.getCharge() : Integer.valueOf(0);
                Long chargePeriod = (doctorCharge.getChargePeriod() != null) ? doctorCharge.getChargePeriod() : Long.valueOf(0);
                // 转化成分钟
                Integer videoLength = chargePeriod.intValue() / (1000 * 60);
                // 设置视频咨询费用
                vo.setVideoCost(videoCost);
                // 设置视频咨询收费时长
                vo.setVideoLength(videoLength);
                // 已开通视频咨询
                vo.setIsOpenVideo(1);
            } else {
                // 未开通视频咨询
                vo.setIsOpenVideo(0);
            }

            // 患者微信是否咨询中
            String aimDoctor = RedisUtil.hashOps().hget(CommonConstant.CONSULT_PATIENT_AIM, patientId.toString());
            if (StringUtils.isNumeric(aimDoctor) && Long.valueOf(aimDoctor).equals(vo.getDoctorId())) {
                vo.setChatting(true);
            }

        }
    }

    @Override
    public DoctorVO getDoctorDetail(Long doctorId, Long patientId) throws BusinessException {
        // 判断医患关系是否删除
        this.patientService.isdDleteDoctorPatientRelation(doctorId, patientId);
        // 密钥验证
        Doctor doctor = this.doctorDao.get(doctorId);
        // 医生不存在
        if (doctor == null) {
            LOGGER.error("getDoctorDetail Error ; doctor not exist : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        // 医生账号异常
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("getDoctorDetail Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_ACCOUNT_DISABLE);
        }

        // 看全部医生是否禁用

        DoctorVO doctorVo = new DoctorVO();

        if (patientId != null) {
            Patient patient = this.patientDao.get(patientId);
            // 患者不存在
            if (patient == null) {
                LOGGER.error("getDoctorDetail Error ; patient not exist : patientId {}, doctorId {}", patientId, doctorId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            // 患者账号被禁用
            if (patient.getAccountStatus() != 0) {
                LOGGER.error("getDoctorDetail Error ; patient account status wrong : patientId {}, doctorId {}", patientId, doctorId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
            }
        }

        // 获取患者未支付账单数 新版本不在使用，屏蔽by xuchong
        // int unPayNum = consultBillService.getPatientUnPayBillNum(patientId);

        // 基础信息
        doctorVo.setDoctorId(doctor.getId());
        doctorVo.setName(doctor.getName() == null ? "" : doctor.getName());
        doctorVo.setAuthStatus(doctor.getStatus());
        doctorVo.setPhotoOnState(doctor.getHeadUrl(), doctor.getStatus());
        doctorVo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        doctorVo.setExpertise(doctor.getExpertise() == null ? "" : doctor.getExpertise());
        doctorVo.setIntroduction(doctor.getIntroduction() == null ? "" : doctor.getIntroduction());
        doctorVo.setNotice(doctor.getNotice());
        doctorVo.setConsultationTime(doctor.getConsultationTime());

        // 获取医生患者数
        Integer paitentNum = this.doctorDao.getPatientNum(doctorId);
        doctorVo.setPatientNum(paitentNum);

        // 获取医生好评数,总评价数计算好评率
        Map<String, Integer> commentNumMap = this.doctorDao.getDoctorCommentNum(doctorId);
        // 总评价数
        Integer allCommentNum = commentNumMap.get("all");
        // 好评数
        Integer goodCommentNum = commentNumMap.get("good");
        // 好评率
        Integer praiseRate = 0;
        if (allCommentNum == 0 || allCommentNum.intValue() == goodCommentNum.intValue()) {
            praiseRate = 100;
        } else {
            Double result = Double.parseDouble(goodCommentNum.toString()) / Double.parseDouble(allCommentNum.toString());
            BigDecimal bigdecimalPraise = new BigDecimal(result * 100).setScale(0, BigDecimal.ROUND_HALF_UP);
            praiseRate = bigdecimalPraise.intValue();
        }
        doctorVo.setPraiseRate(praiseRate + "%");

        // 是否已关注 绑定也算关注
        boolean attended = this.patientDao.existAttendRelation(patientId, doctorId);
        boolean personal = this.patientDao.existPersonalRelation(patientId, doctorId);
        if (personal) {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_PERSONAL);
        } else if (attended) {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_ATTEND);
        } else {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_NULL);
        }
        // 科室
        if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            if (departmentVO != null) {
                // 设置患者科室
                doctorVo.setDepartment(departmentVO.getName());
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    // 设置患者科室
                    doctorVo.setDepartment(department.getName());
                }
            }
        } else {
            doctorVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }

        // 医院名称
        String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());
        if (StringUtils.isEmpty(hpName)) {
            doctorVo.setHospital(doctor.getHospitalName() == null ? "" : doctor.getHospitalName());
        } else {
            doctorVo.setHospital(hpName);
        }

        // 在线状态 默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
        doctorVo.setStatus(1);

        // 线上线下问诊时间
        doctorVo.setOutlineTime(this.getDoctorConsults(doctorId));
        // 大白云诊时间
        // doctorVo.setOnlineTimes(getDoctorBayConsults(doctorId));

        // 门诊地址
        if (doctor.getHospitalId() != null) {
            Hospital hospital = this.doctorDao.getDoctorHospital(doctor.getHospitalId());
            doctorVo.setOutlineOn(hospital == null || hospital.getAddress() == null ? "" : hospital.getAddress());
        } else {
            doctorVo.setOutlineOn("");
        }
        // 图文咨询支付相关，已经不需要，屏蔽by xuchong
        // setDoctorChargeInfo(doctorVo);
        // 设置当前患者未支付账单数，已经不需要，屏蔽by xuchong
        // doctorVo.setNoPayNum(unPayNum);

        Integer consultCost = this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        // 设置是否收费
        doctorVo.setConsultPayType(consultCost > 0 ? CommonConstant.CONSULT_PAYTYPE_CHARGE : CommonConstant.CONSULT_PAYTYPE_FREE);
        // 图文咨询费用
        doctorVo.setConsultCost(consultCost);

        // 查询医生和患者之间是否有进行中的会话
        Map<Long, Boolean> aliveMap = this.consultSessionRemoter.aliveMap(patientId, doctorId);
        boolean alive = aliveMap.get(doctorId) == null ? false : aliveMap.get(doctorId);
        // 有开启会话订单已付费，没有都设置为未付费
        doctorVo.setPayStatus(alive ? DrMessageConsultOrder.MESSAGE_PAY_STATUS_YES : DrMessageConsultOrder.MESSAGE_PAY_STATUS_NO);

        // 获取医生开通服务
        DrServiceItems drServiceItem = this.drServiceItemService.getDoctorChargeItems(doctor.getId());

        if (drServiceItem != null && drServiceItem.validateOpenItem(DrChargeConfig.TYPE_VIDEO)) {
            // 视频咨询获取
            DoctorCharge doctorCharge = this.doctorChargeDao.getCharge(doctor.getId(), DrChargeConfig.TYPE_VIDEO);
            Integer videoCost = (doctorCharge.getCharge() != null) ? doctorCharge.getCharge() : Integer.valueOf(0);
            Long chargePeriod = (doctorCharge.getChargePeriod() != null) ? doctorCharge.getChargePeriod() : Long.valueOf(0);
            // 转化成分钟
            Integer videoLength = chargePeriod.intValue() / (1000 * 60);
            // 设置视频咨询费用
            doctorVo.setVideoCost(videoCost);
            // 设置视频咨询收费时长
            doctorVo.setVideoLength(videoLength);
            // 已开通视频咨询
            doctorVo.setIsOpenVideo(1);
        } else {
            // 未开通视频咨询
            doctorVo.setIsOpenVideo(0);
        }


        // 微信端返回打赏列表，app端不返回打赏列表
        /*
        if (clientType == 2) {
            // 设置医生打赏信息
            PageVO<RewardVO> pageVoResult = this.rewardService.getRewardListByDoctorId(doctorId, 1, 2);
            doctorVo.setTotleReward(pageVoResult.getTotalCount());
            // 设置打赏列表
            doctorVo.setRewardList(pageVoResult.getResult());
        }
        */
        return doctorVo;
    }


    @Override
    public DoctorVO getDoctorDetailByUserCenter(Long doctorUserId, Long patientUserId) throws BusinessException {

        List<SimplePatientVO> simpleList = userFacade.ucId2Patient(patientUserId).getData();

        if (CollectionUtils.isEmpty(simpleList)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取患者信息失败");
        }

        Map<Long, SimplePatientVO> patientMap = simpleList.stream().collect(Collectors.toMap(SimplePatientVO::getPatientId, Function.identity()));
        UcUserIdDTO userIdDTO = UcUserIdDTO.builder().ucDoctorId(doctorUserId).build();
        BusinessUserIdVO businessId = userFacade.ucId2businessId(userIdDTO).getData();

        Long doctorId = businessId.getDoctorId();
        if (doctorId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取医生信息失败");
        }
        Doctor doctor = doctorDao.getDoctorById(doctorId);

        List<PatientPersonDoctor> patientDoctorList = patientPersonDoctorDao.getPatientDoctorRelationByUserCenter(new ArrayList<>(patientMap.keySet()), doctorId);
        Long patientId;
        if (CollectionUtils.isEmpty(patientDoctorList)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "患者医生绑定关系有误");
        }
        if (patientDoctorList.size() == 1) {
            patientId = patientDoctorList.get(0).getPersonPK().getPatientId();
        } else {
            PatientPersonDoctor patientPersonDoctor = patientDoctorList.stream().filter(p -> AgencyContant.TONGLU_AGENCY.equals(patientMap.get(p.getPersonPK().getPatientId()).getAgencyId())).findFirst()
                    .orElse(patientDoctorList.get(0));
            patientId = patientPersonDoctor.getPersonPK().getPatientId();
        }
        DoctorVO doctorVo = new DoctorVO();

        // 基础信息
        doctorVo.setDoctorId(doctor.getId());
        doctorVo.setName(doctor.getName() == null ? "" : doctor.getName());
        doctorVo.setAuthStatus(doctor.getStatus());
        doctorVo.setPhotoOnState(doctor.getHeadUrl(), doctor.getStatus());
        doctorVo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        doctorVo.setExpertise(doctor.getExpertise() == null ? "" : doctor.getExpertise());
        doctorVo.setIntroduction(doctor.getIntroduction() == null ? "" : doctor.getIntroduction());
        doctorVo.setNotice(doctor.getNotice());
        doctorVo.setConsultationTime(doctor.getConsultationTime());

        // 获取医生患者数
        Integer patientNum = this.doctorDao.getPatientNum(doctorId);
        doctorVo.setPatientNum(patientNum);

        // 获取医生好评数,总评价数计算好评率
        Map<String, Integer> commentNumMap = this.doctorDao.getDoctorCommentNum(doctorId);
        // 总评价数
        Integer allCommentNum = commentNumMap.get("all");
        // 好评数
        Integer goodCommentNum = commentNumMap.get("good");
        // 好评率
        Integer praiseRate = 0;
        if (allCommentNum == 0 || allCommentNum.intValue() == goodCommentNum.intValue()) {
            praiseRate = 100;
        } else {
            Double result = Double.parseDouble(goodCommentNum.toString()) / Double.parseDouble(allCommentNum.toString());
            BigDecimal bigdecimalPraise = new BigDecimal(result * 100).setScale(0, BigDecimal.ROUND_HALF_UP);
            praiseRate = bigdecimalPraise.intValue();
        }
        doctorVo.setPraiseRate(praiseRate + "%");

        // 是否已关注 绑定也算关注
        boolean attended = this.patientDao.existAttendRelation(patientId, doctorId);
        boolean personal = this.patientDao.existPersonalRelation(patientId, doctorId);
        if (personal) {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_PERSONAL);
        } else if (attended) {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_ATTEND);
        } else {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_NULL);
        }
        // 科室
        if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            if (departmentVO != null) {
                // 设置患者科室
                doctorVo.setDepartment(departmentVO.getName());
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    // 设置患者科室
                    doctorVo.setDepartment(department.getName());
                }
            }
        } else {
            doctorVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }

        // 医院名称
        String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());
        if (StringUtils.isEmpty(hpName)) {
            doctorVo.setHospital(doctor.getHospitalName() == null ? "" : doctor.getHospitalName());
        } else {
            doctorVo.setHospital(hpName);
        }

        // 在线状态 默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
        doctorVo.setStatus(1);

        // 线上线下问诊时间
        doctorVo.setOutlineTime(this.getDoctorConsults(doctorId));


        // 门诊地址
        if (doctor.getHospitalId() != null) {
            Hospital hospital = this.doctorDao.getDoctorHospital(doctor.getHospitalId());
            doctorVo.setOutlineOn(hospital == null || hospital.getAddress() == null ? "" : hospital.getAddress());
        } else {
            doctorVo.setOutlineOn("");
        }


        Integer consultCost = this.drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        // 设置是否收费
        doctorVo.setConsultPayType(consultCost > 0 ? CommonConstant.CONSULT_PAYTYPE_CHARGE : CommonConstant.CONSULT_PAYTYPE_FREE);
        // 图文咨询费用
        doctorVo.setConsultCost(consultCost);

        // 查询医生和患者之间是否有进行中的会话
        Map<Long, Boolean> aliveMap = this.consultSessionRemoter.aliveMap(patientId, doctorId);
        boolean alive = aliveMap.get(doctorId) == null ? false : aliveMap.get(doctorId);
        // 有开启会话订单已付费，没有都设置为未付费
        doctorVo.setPayStatus(alive ? DrMessageConsultOrder.MESSAGE_PAY_STATUS_YES : DrMessageConsultOrder.MESSAGE_PAY_STATUS_NO);

        // 获取医生开通服务
        DrServiceItems drServiceItem = this.drServiceItemService.getDoctorChargeItems(doctor.getId());

        if (drServiceItem != null && drServiceItem.validateOpenItem(DrChargeConfig.TYPE_VIDEO)) {
            // 视频咨询获取
            DoctorCharge doctorCharge = this.doctorChargeDao.getCharge(doctor.getId(), DrChargeConfig.TYPE_VIDEO);
            Integer videoCost = (doctorCharge.getCharge() != null) ? doctorCharge.getCharge() : Integer.valueOf(0);
            Long chargePeriod = (doctorCharge.getChargePeriod() != null) ? doctorCharge.getChargePeriod() : Long.valueOf(0);
            // 转化成分钟
            Integer videoLength = chargePeriod.intValue() / (1000 * 60);
            // 设置视频咨询费用
            doctorVo.setVideoCost(videoCost);
            // 设置视频咨询收费时长
            doctorVo.setVideoLength(videoLength);
            // 已开通视频咨询
            doctorVo.setIsOpenVideo(1);
        } else {
            // 未开通视频咨询
            doctorVo.setIsOpenVideo(0);
        }

//        String qrCode = getQRCode(doctorId, patientMap.get(patientId).getAgencyId());
//        doctorVo.setQrCode(qrCode);
        return doctorVo;
    }


    @Override
    public DoctorVO getDoctorDetailByUserCenterShare(Long doctorUserId) throws BusinessException {
        UcUserIdDTO userIdDTO = UcUserIdDTO.builder().ucDoctorId(doctorUserId).build();
        BusinessUserIdVO businessId = userFacade.ucId2businessId(userIdDTO).getData();
        Long doctorId = businessId.getDoctorId();
        if (doctorId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "获取医生信息失败");
        }
        Doctor doctor = doctorDao.getDoctorById(doctorId);

        DoctorVO doctorVo = new DoctorVO();

        // 基础信息/user/doctor/my
        doctorVo.setDoctorId(doctor.getId());
        doctorVo.setName(doctor.getName() == null ? "" : doctor.getName());
        doctorVo.setAuthStatus(doctor.getStatus());
        doctorVo.setPhotoOnState(doctor.getHeadUrl(), doctor.getStatus());
        doctorVo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        doctorVo.setExpertise(doctor.getExpertise() == null ? "" : doctor.getExpertise());
        doctorVo.setIntroduction(doctor.getIntroduction() == null ? "" : doctor.getIntroduction());
        doctorVo.setNotice(doctor.getNotice());
        doctorVo.setConsultationTime(DoctorUtil.getConsultationTimeByFlag(doctor.getRegisterFlag(), doctor.getConsultationTime()));
        doctorVo.setRegisterFlag(doctor.getRegisterFlag());
        if (StrUtil.isNotEmpty(doctor.getCommonConfigItem())) {
            DoctorCommonConfigItemDto doctorCommonConfigItemDto = com.alibaba.fastjson.JSON.parseObject(doctor.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
            doctorVo.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
        }
        Integer agencyId = drRecordRelationMapper.selectAgencyIdByDoctorId(doctor.getId());
        doctorVo.setAgencyId(agencyId);
        doctorVo.setAgencyName(AgencyTypeEnum.getDescriptionByValue(doctorVo.getAgencyId()));

        Integer drBusinessSwitch = drBusinessSwitchMapper.getDrBusinessSwitch(doctorId);
        doctorVo.setEvaluationFlag(drBusinessSwitch);

        // 获取医生患者数
        Integer patientNum = this.doctorDao.getPatientNum(doctorId);
        doctorVo.setPatientNum(patientNum);

        // 获取医生好评数,总评价数计算好评率
        Map<String, Integer> commentNumMap = this.doctorDao.getDoctorCommentNum(doctorId);
        // 总评价数
        Integer allCommentNum = commentNumMap.get("all");
        // 好评数
        Integer goodCommentNum = commentNumMap.get("good");
        // 好评率
        Integer praiseRate = 0;
        if (allCommentNum == 0 || allCommentNum.intValue() == goodCommentNum.intValue()) {
            praiseRate = 100;
        } else {
            Double result = Double.parseDouble(goodCommentNum.toString()) / Double.parseDouble(allCommentNum.toString());
            BigDecimal bigdecimalPraise = new BigDecimal(result * 100).setScale(0, BigDecimal.ROUND_HALF_UP);
            praiseRate = bigdecimalPraise.intValue();
        }
        doctorVo.setPraiseRate(praiseRate + "%");

        if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            if (departmentVO != null) {
                // 设置患者科室
                doctorVo.setDepartment(departmentVO.getName());
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    // 设置患者科室
                    doctorVo.setDepartment(department.getName());
                }
            }
        } else {
            doctorVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }

        // 医院名称
        doctorVo.setDepartmentId(doctor.getDepartmentId());
        doctorVo.setHospitalId(doctor.getHospitalId());
        String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());
        if (StringUtils.isEmpty(hpName)) {
            doctorVo.setHospital(doctor.getHospitalName() == null ? "" : doctor.getHospitalName());
        } else {
            doctorVo.setHospital(hpName);
        }

        // 在线状态 默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
        doctorVo.setStatus(1);

        // 线上线下问诊时间
        doctorVo.setOutlineTime(this.getDoctorConsults(doctorId));


        // 门诊地址
        if (doctor.getHospitalId() != null) {
            Hospital hospital = this.doctorDao.getDoctorHospital(doctor.getHospitalId());
            doctorVo.setOutlineOn(hospital == null || hospital.getAddress() == null ? "" : hospital.getAddress());
        } else {
            doctorVo.setOutlineOn("");
        }

        // 获取医生开通服务
        DrServiceItems drServiceItem = this.drServiceItemService.getDoctorChargeItems(doctor.getId());

        if (drServiceItem != null && drServiceItem.validateOpenItem(DrChargeConfig.TYPE_VIDEO)) {
            // 视频咨询获取
            DoctorCharge doctorCharge = this.doctorChargeDao.getCharge(doctor.getId(), DrChargeConfig.TYPE_VIDEO);
            Integer videoCost = (doctorCharge.getCharge() != null) ? doctorCharge.getCharge() : Integer.valueOf(0);
            Long chargePeriod = (doctorCharge.getChargePeriod() != null) ? doctorCharge.getChargePeriod() : Long.valueOf(0);
            // 转化成分钟
            Integer videoLength = chargePeriod.intValue() / (1000 * 60);
            // 设置视频咨询费用
            doctorVo.setVideoCost(videoCost);
            // 设置视频咨询收费时长
            doctorVo.setVideoLength(videoLength);
            // 已开通视频咨询
            doctorVo.setIsOpenVideo(1);
        } else {
            // 未开通视频咨询
            doctorVo.setIsOpenVideo(0);
        }
        Boolean aBoolean = cooperationHospitalRemoteUtils.checkIsCooperationHospital(doctorVo.getHospitalId(), doctorVo.getDepartmentId());
        log.info("是否开启合作医院:doctorVo{},aBoolean{}", doctorVo, aBoolean);
        if (aBoolean) {
            Result<Boolean> booleanResult = cooperationHospitalRemoteApi.checkIsStartReserve(Long.valueOf(doctorVo.getHospitalId()), Long.valueOf(doctorVo.getDepartmentId()));
            log.info("是否开启预约挂号:doctorVo{},booleanResult{}", doctorVo, booleanResult);
            doctorVo.setRegisterFlag(booleanResult.getData() ? 0 : 1);
        }

        Map<Long, List<DoctorCooperationInfoResponse>> cooperationInfoMap = doctorFeignClientPlus.getCooperationInfoByDoctorIds(new DoctorCooperationInfoRequest(Collections.singletonList(doctorId), new ArrayList<>()));
        doctorVo.setCooperationInfoResponses(cooperationInfoMap.get(doctorId));


        //锦旗开关  满意度评价开关  key: pennant  evaluation
        ResponseVO<Map<String, Integer>> response = doctorFeignClient.getEvaluationAndPennantSwitchStatus(doctor.getUcUserId());
        log.info("getEvaluationAndPennantSwitchStatus ucDoctorId={},response={}"
                , doctor.getUcUserId(), response);
        AssertUtils.notTrue(response.getCode() != 0, "查询模块开关失败");
        Map<String, Integer> data = response.getData().get(0);
        doctorVo.setPennantFlag(data.get("pennant"));
        doctorVo.setEvaluationFlag(data.get("evaluation"));
        // 查询医生问诊咨询的引导文案信息
        String doctorConsultGuideContent = doctorFeignClientPlus.queryDoctorConsultGuideContent(null, doctorUserId);
        doctorVo.setConsultGuideContent(doctorConsultGuideContent);
        return doctorVo;
    }

    @Override
    public String getQRCode(Long doctorId, Integer agencyId) {
        //更新缓存key
        String ptSpreadCodeKey = "patient:qrcode" + "pt_code_" + agencyId + "_" + doctorId;
        Object cachePtUrl = RedisUtil.valueOps().getString(ptSpreadCodeKey);
        if (cachePtUrl != null) {
            LOGGER.info("从缓存中将患者二维码返回" + cachePtUrl);
            return WeChatApiUtil.WECHAT_SHOW_QRCODE_URL + cachePtUrl;
        }
        PaQrCodeEnum qrCodeEnum = PaQrCodeEnum.getByValue(PaQrCodeEnum.INVITE.getValue());
        QrCodeResult result = WeChatApiUtil.getQrCodeStrV2(accessTokenService.accessTokenSaaS(agencyId), qrCodeEnum.getActionName(),
                new CodeActionInfo.Scene(qrCodeEnum.getValue() + doctorId.toString() + "-" + UcUserSourceEnum.WECHAT_PATIENT_DOCTOR_CODE.getValue()));
        log.info("微信获取二维码返回结果：{}", result);
        String ticket = result.getTicket();
        String url = WeChatApiUtil.WECHAT_SHOW_QRCODE_URL + ticket;
        if (url != null) {
            RedisUtil.valueOps().setString(ptSpreadCodeKey, ticket, 24 * 60 * 60);
        }
        return url;
    }

    @Override
    public PageVO<DoctorVO> findDoctors(String keyword, Integer departmentId, Integer cityId, Long patientId, int page, int num)
            throws BusinessException {
        if (patientId != null) {
            Patient patient = this.patientDao.get(patientId);
            // 患者不存在
            if (patient == null) {
                LOGGER.error("findDoctors Error ; patient not exist: patientId {}, keyword {}, departmentId {}, cityId {}", patientId, keyword,
                        departmentId, cityId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            // 患者账号被禁用
            if (patient.getAccountStatus() != 0) {
                LOGGER.error("findDoctors Error ; patient account status wrong : patientId {}, keyword {}, departmentId {}, cityId {}", patientId,
                        keyword, departmentId, cityId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
            }
        }
        PageVO<DoctorVO> pageVo = new PageVO<>();
        Page<Object[]> results = this.doctorDao.findDoctors(keyword, departmentId, cityId, page, num);
        List<DoctorVO> voResults = new ArrayList<>();
        pageVo = CustomizedPageConvertor.buildPageVOWithCustom(results.getPageNo(), results.getPageSize(), voResults, (int) results.getTotalCount());
        for (Object[] objects : results.getResult()) {
            DoctorVO vo = new DoctorVO();
            Long doctorId = ((BigInteger) objects[0]).longValue();
            vo.setDoctorId(doctorId);
            vo.setName(objects[1] == null ? "" : objects[1].toString());
            // 查询医生限制为：已认证医生.头像正常设置.
            vo.setPhoto(ImgUtil.getDoctorPhoto(objects[2] == null ? "" : objects[2].toString()));
            vo.setTitle(objects[3] == null ? "" : TitleUtil.getTitle(Integer.valueOf(objects[3].toString())));
            // 与当前用户关系
            boolean personal = this.patientDao.existPersonalRelation(patientId, doctorId);
            boolean attend = this.patientDao.existAttendRelation(patientId, doctorId);
            if (personal) {
                vo.setRelation(PatientConstant.RELATIONN_TYPE_PERSONAL);
            } else if (attend) {
                vo.setRelation(PatientConstant.RELATIONN_TYPE_ATTEND);
            } else {
                vo.setRelation(PatientConstant.RELATIONN_TYPE_NULL);
            }

            vo.setPraiseNum(objects[8] == null ? 0 : Integer.parseInt(objects[8].toString()));
            // 科室
            if (objects[4] != null && (Integer) objects[4] != 0) {// 存在科室，且非自定义
                // 医生有科室，先从缓存查询科室信息
                DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis((Integer) objects[4]);
                if (departmentVO != null) {
                    // 设置患者科室
                    vo.setDepartment(departmentVO.getName());
                } else {
                    // 缓存中没有则去读库查询
                    Department department = this.departmentDao.get((Integer) objects[4]);
                    if (department != null) {
                        // 设置患者科室
                        vo.setDepartment(department.getName());
                    }
                }
            } else {
                vo.setDepartment(objects[10].toString() == null ? "" : objects[10].toString());
            }

            // 医院名称
            Object hid = objects[5];
            if (hid == null || (Integer) hid == 0) {
                vo.setHospital(objects[6] == null ? "" : objects[6].toString());
            } else {
                String hpName = this.doctorDao.getHospitalName(Integer.valueOf(objects[5].toString()));
                vo.setHospital(hpName == null ? "" : hpName);
            }

            // 在线状态，默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
            vo.setStatus(1);
            // if (validateDoctorOnline(doctorId)) {
            // vo.setStatus(1);
            // } else {
            // vo.setStatus(0);
            // }
            // 医生认证状态
            vo.setAuthStatus(objects[9] == null ? null : Integer.valueOf(objects[9].toString()));
            vo.setExpertise(objects[7] == null ? "" : objects[7].toString());
            voResults.add(vo);
        }
        return pageVo;
    }

    @Override
    public DoctorVO getSimpleDoctor(Long doctorId) throws Exception {
        Doctor doctor = this.doctorDao.get(doctorId);
        if (doctor == null || doctor.getAccountStatus() != 0) {
            LOGGER.error("getSimpleDoctor Error ; doctor account status wrong : doctorId {}", doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        DoctorVO simple = new DoctorVO();
        simple.setDoctorId(doctor.getId());
        simple.setName(doctor.getName() == null ? "" : doctor.getName());
        simple.setPhotoOnState(doctor.getHeadUrl(), doctor.getStatus());
        simple.setAuthStatus(doctor.getStatus());
        simple.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        if ((doctor.getHospitalId() != null) && (0 != doctor.getHospitalId())) {
            simple.setHospital(this.doctorDao.getHospitalName(doctor.getHospitalId()));
        } else {
            simple.setHospital(doctor.getHospitalName());
        }
        return simple;
    }

    @Override
    public DoctorVO getCommentInfoToDoctor(ConsultSession consultSession, Long patientId) throws BusinessException {

        // 密钥校验
        Patient patient = this.patientDao.get(patientId);
        // 患者不存在
        if (patient == null) {
            LOGGER.error("getCommentInfoToDoctor Error ; patient account status wrong : patientId {}, consultSessionId {}", patientId,
                    consultSession.getId());
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 患者账号被禁用
        if (patient.getAccountStatus() != 0) {
            LOGGER.error("getCommentInfoToDoctor Error ; patient account status wrong : patientId {}, consultSessionId {}", patientId,
                    consultSession.getId());
            throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
        }
        // 获取医生id
        Long doctorId = consultSession.getDoctorId();
        Doctor doctor = this.doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.error("getCommentInfoToDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        if (doctor.getAccountStatus() != 0) {
            LOGGER.error("getCommentInfoToDoctor Error ; doctor account status wrong : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_IS_DISABLE);
        }
        DoctorVO doctorVo = new DoctorVO();
        doctorVo.setDoctorId(doctorId);
        doctorVo.setName(doctor.getName());
        doctorVo.setAuthStatus(doctor.getStatus());
        // 认证过的医生显示
        doctorVo.setPhoto(doctor.getHeadUrl());
        doctorVo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        // 设置医院名称
        if ((doctor.getHospitalId() != null) && (0 != doctor.getHospitalId())) {
            doctorVo.setHospital(this.doctorDao.getHospitalName(doctor.getHospitalId()));
        } else {
            doctorVo.setHospital(doctor.getHospitalName());
        }
        // 医生所在科室
        if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            if (departmentVO != null) {
                // 设置患者科室
                doctorVo.setDepartment(departmentVO.getName());
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    // 设置患者科室
                    doctorVo.setDepartment(department.getName());
                }
            }
        } else {
            doctorVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }
        // 获得所有的打赏物品
        List<RewardProp> rewardPropList = this.rewardPropDao.getAllRewardProp();
        List<RewardPropVO> rewardPropVOList = new ArrayList<>();

        for (RewardProp rewardProp : rewardPropList) {
            RewardPropVO rewardPropVo = new RewardPropVO();
            BeanUtils.copyProperties(rewardProp, rewardPropVo);
            rewardPropVo.setImgUrl(rewardProp.getImgUrl() != null ? ImgUtil.getRewardImgDomain(rewardProp.getImgUrl()) : "");
            rewardPropVo.setRewardId(rewardProp.getId());
            // 1是免费道具id
            if (1L == rewardProp.getId()) {
                boolean haveFree = this.haveFreeReward(patientId, 1L);
                if (haveFree) {
                    rewardPropVo.setFreeNum(1);
                } else {
                    rewardPropVo.setFreeNum(0);
                }
            } else {
                rewardPropVo.setFreeNum(0);
            }
            rewardPropVOList.add(rewardPropVo);
        }
        doctorVo.setRewardPropList(rewardPropVOList);
        // 设置星级描述
        doctorVo.setStarsDesc(PatientConstant.STARS_DESC);

        Long consultSessionId = consultSession.getId();

        // 取消支付返回之前填写的评价信息
        /*DrConsultComment consultComment = this.drConsultCommentDao.getCommentByConsult(consultSession.getPatientId(), doctorId, consultSessionId);
        if (consultComment != null) {
            if (PatientConstant.COMMENT_INVALID_STATUS != consultComment.getStatus()) {
                doctorVo.setCommentStatus(PatientConstant.COMMENT_PENDING_AUDIT_STAUTS);
            } else {
                doctorVo.setCommentStatus(consultComment.getStatus());
            }
            doctorVo.setStarLevel(consultComment.getStarLevel());
            doctorVo.setCommentContent(consultComment.getCommentContent());

            // 判断是否状态是否已经是2
            if (PatientConstant.COMMENT_PENDING_AUDIT_STAUTS != doctorVo.getCommentStatus()) {

                try {
                    // 并且查询redis中，是否已经包含订单，如果已经包含该订单，那么就开始查询订单，如果返回ture，那么就开始设置commentStatus为PatientConstant.COMMENT_PENDING_AUDIT_STAUTS
                    boolean orderStatus = this.checkOrderStatus(consultComment.getId(), consultSessionId);
                    if (orderStatus) {
                        doctorVo.setCommentStatus(PatientConstant.COMMENT_PENDING_AUDIT_STAUTS);// 不允许用户在次点击支付
                    }
                } catch (Exception e) {
                    LOGGER.warn(e.getMessage());
                }
            }
        } else {
            doctorVo.setCommentStatus(0);
        }*/
        doctorVo.setCommentStatus(0);
        return doctorVo;
    }

    /**
     * <P>功能描述 : 校验回话是否威富通支付,如果查询威富通已经支付，那么就返回true，并且更新pay_info信息，给医生积分，如果没有支付，那么返回false </P>
     * <P>Method Name : checkOrderStatus </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-10 15:30:35</P>
     *
     * @param drConsultCommentId the dr consult comment id
     * @param sessionId          会话ID
     * @return the boolean
     * @since DBYZ-5134
     */
    private boolean checkOrderStatus(long drConsultCommentId, long sessionId) throws Exception {

        // 根据dr_consult_comment 的ID获取打赏信息表 dr_reward
        Reward reward = this.rewardDao.getRewardByCommentAndConsultSession(drConsultCommentId, sessionId);

        // 在根据打赏信息表获取 支付信息表 pay_info
        PayInfo payInfo = this.payInfoDao.findByRewardId(reward.getId());

        if (payInfo == null) {
            return false;
        }

        // 查询redis中是否包含此订单
        Object redisOrderSn = RedisUtil.valueOps().getObject(PayInfo.ORDER_SN_WFT + payInfo.getOrderSn());
        if (redisOrderSn == null) {
            return false;
        }

        // 根据pay_info表中的订单号查询威富通订单信息是否支付成功
        Integer thirdPayType = payInfo.getThirdPayType();
        if (PayInfo.PAY_TYPE_WX_PUB_NO == thirdPayType) {// 如果是威富通支付

            // 通过威富通后台查询支付状态
            String orderSn = payInfo.getOrderSn();
            Integer orderStatus = OrderUtils.query(orderSn);

            // 更新查询信息
            this.payInfoService.updateQueryStatus(orderSn, orderStatus);

            // 如果支付成功，那么设置commentStatus为PatientConstant.COMMENT_PENDING_AUDIT_STAUTS 这样页面就跳转了
            if (PayStatus.PAY_SUCCESS.getValue() == orderStatus) {

                return true;

            }

        }

        return false;

    }

    /**
     * 获取医生粉丝数
     *
     * @param doctorId
     * @return
     * @throws Exception DoctorVo <返回值描述>
     * @History 2015年6月26日 下午7:54:50 by Amber
     */
    @Override
    public int getDoctorFansNum(Long doctorId) throws Exception {
        return this.doctorDao.getFansNum(doctorId);
    }

    private void setImGroupId(Long ucPatientId, List<DoctorVO> doctorVOList) {
        if (Objects.isNull(ucPatientId) || CollectionUtils.isEmpty(doctorVOList)) {
            return;
        }
        List<Long> ucDoctorIds = doctorVOList.stream().map(DoctorVO::getDoctorUserId).collect(Collectors.toList());
        List<BatchGroupIdsDTO> list = new ArrayList<>();
        ucDoctorIds.forEach(doctorId -> {
            BatchGroupIdsDTO batchGroupIdsDTO = new BatchGroupIdsDTO();
            batchGroupIdsDTO.setUcPatientId(ucPatientId);
            batchGroupIdsDTO.setUcDoctorId(doctorId);
            list.add(batchGroupIdsDTO);
        });
        List<PatientDoctorGroupIdDTO> patientDoctorGroupIdDTOS = imServicePlus.batchGroupIds(list);
        Map<Long, PatientDoctorGroupIdDTO> doctorGroupIdDTOMap = patientDoctorGroupIdDTOS.stream().collect(Collectors.toMap(PatientDoctorGroupIdDTO::getUcDoctorId, Function.identity(), (k1, k2) -> k1));
        doctorVOList.forEach(doctorVO -> {
            PatientDoctorGroupIdDTO patientDoctorGroupIdDTO = doctorGroupIdDTOMap.get(doctorVO.getDoctorUserId());
            if (patientDoctorGroupIdDTO != null) {
                doctorVO.setDoctorPatientGroupId(patientDoctorGroupIdDTO.getGroupId());
                doctorVO.setAssistantPatientGroupId(patientDoctorGroupIdDTO.getPrivateGroupId());
                doctorVO.setGroupId(patientDoctorGroupIdDTO.getGroupId());
            }
        });
    }

    /**
     * 获取医生门诊时间
     *
     * @param doctorId 医生id
     * @return String <返回值描述>
     * @History 2015年6月28日 下午9:51:24 by Amber
     */
    private List<String> getDoctorConsults(Long doctorId) {
        List<String> consults = new ArrayList<>();
        if (doctorId == null || doctorId < 0) {
            return consults;
        }

        List<DrConsult> consultList = this.doctorDao.getDoctorConsults(doctorId);
        for (DrConsult consult : consultList) {
            // 周几
            String weekNum = PatientConstant.WEEKS.get(consult.getWeekIndex());
            boolean have = false;
            // 上午
            if (consult.getAm() == 1) {
                weekNum += " " + PatientConstant.AM;
                have = true;
            }
            // 下午
            if (consult.getPm() == 1) {
                weekNum += " " + PatientConstant.PM;
                have = true;
            }
            // 晚上
            if (consult.getNight() == 1) {
                weekNum += " " + PatientConstant.NIGHT;
                have = true;
            }
            if (have) {
                consults.add(weekNum);
            }
        }
        return consults;
    }

    /**
     * 获取医生在线状态
     *
     * @param doctorId 医生id
     * @return boolean <返回值描述>
     * @History 2015年6月29日 下午3:45:26 by Amber
     */
    @Override
    public boolean validateDoctorOnline(Long doctorId) {
        try {
            // 读取医生大白云诊在线问诊时间
            List<DrBayConsult> bayConsults = this.doctorDao.getDoctorBayConsults(doctorId);
            // 获取当天为周几
            int todayWeek = DateUtil.getWeekNum(new Date());
            // 查找医生周todayWeek的出诊时间设置信息
            for (DrBayConsult bayConsult : bayConsults) {
                if (bayConsult.getWeekIndex() == todayWeek) {// 匹配当天问诊时间
                    // 获取当天线上问诊时间字符串，“;”分隔
                    String times = bayConsult.getWork();
                    // 未编辑当天问诊时间，返回不在线。
                    if (StringUtils.isEmpty(times)) {
                        return false;
                    }

                    String[] timeList = times.split(";");
                    // 查看当前时间是否在线
                    for (String tmp : timeList) {
                        // 问诊时间段 例：8:00-15:00
                        // 当前时间分值 例:12:00
                        String now = DateUtil.formatDate(new Date(), DateUtil.TIME_MIN_FORMAT);
                        // 问诊时间段开始时间,例:8:00
                        String start = tmp.substring(0, tmp.indexOf("-"));
                        // 问诊时间段结束时,例:15:00
                        String end = tmp.substring(tmp.indexOf("-") + 1);
                        // 当前时间大于等于问诊时间段开始时间&&当前时间小于等于问诊时间段结束时间则为在线状态
                        if ((start.equals(now) || DateUtil.checkDayBeforeDayByStr(start, now, DateUtil.TIME_MIN_FORMAT))
                                && (now.equals(end) || DateUtil.checkDayBeforeDayByStr(now, end, DateUtil.TIME_MIN_FORMAT))) {
                            return true;
                        }
                    }

                }
            }
        } catch (Exception e) {
            LOGGER.error("validateDoctorOnline ERROR ;", e);
        }

        return false;
    }

    @Override
    public String getDoctorName(Long doctorId) {
        if (doctorId == null) {
            return "";
        }
        Doctor doctor = this.doctorDao.get(doctorId);

        return doctor == null ? "" : doctor.getName();
    }

    @Override
    public PageVO<DoctorVO> getDoctors(String keyword, Integer departmentId, Integer cityId, Long patientId, int page, int num)
            throws BusinessException,
            UnsupportedEncodingException {
        if (patientId != null) {
            Patient patient = this.patientDao.get(patientId);
            // 患者不存在
            if (patient == null) {
                LOGGER.error("getDoctors Error ; patient not exist : patientId {}, keyword {}, departmentId {}, cityId {}", patientId, keyword,
                        departmentId, cityId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            // 患者账号被禁用
            if (patient.getAccountStatus() != 0) {
                LOGGER.error("getDoctors Error ; patient account status wrong : patientId {}, keyword {}, departmentId {}, cityId {}", patientId,
                        keyword, departmentId, cityId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
            }
        }
        PageVO<DoctorVO> pageVO = new PageVO<>();
        // 配置文件获取搜索服务地址
        String searchUrl = ConfigKeyUtil.getString(ConfigKeyUtil.DOCTOR_SEARCH_URL);
        if (searchUrl == null) {
            LOGGER.error("search doctor error baseUrl is null!");
            return pageVO;
        }
        // 参数处理
        // 拼接关键字
        if (StringUtils.isNotBlank(keyword)) {
            searchUrl += "keyword=" + URLEncoder.encode(keyword, "utf-8") + "&";
        } else {
            searchUrl += "keyword=&";
        }
        // 拼接科室
        if (departmentId != null) {
            searchUrl += "departmentId=" + departmentId + "&";
        } else {
            searchUrl += "departmentId=0&";
        }
        // 拼接城市id
        if (cityId != null) {
            searchUrl += "parentCityId=" + cityId + "&";
        } else {
            searchUrl += "parentCityId=0&";
        }

        searchUrl += "page=" + page + "&num=" + num;
        // 远程调用
        //String result = HttpRequestUtils.doGet(searchUrl);
        String result = RpcHttpUtils.syncCallGet(searchUrl).getData();
        try {
            // 返回结果转换
            ResponseObject<PageVO<DoctorSearchVO>> response = JacksonMapper.toObj(result,
                    new TypeReference<ResponseObject<PageVO<DoctorSearchVO>>>() {
                    });
            // 获取当前页结果集
            List<PageVO<DoctorSearchVO>> data = response.getData();
            if (data != null) {
                // 处理分页结果集
                PageVO<DoctorSearchVO> pageObject = data.get(0);
                // 分页信息转换
                // 结果集处理
                List<DoctorSearchVO> pageResult = pageObject.getResult();
                List<DoctorVO> doctorVos = new ArrayList<>();
                for (DoctorSearchVO dsv : pageResult) {
                    // 医生信息VO
                    DoctorVO doctorVo = new DoctorVO();
                    doctorVo.setDoctorId(dsv.getId());
                    // 科室
                    doctorVo.setDepartment(dsv.getDepartmentName());
                    // 职称
                    doctorVo.setTitle(dsv.getTitle());
                    // 医院
                    doctorVo.setHospital(dsv.getHospitalName());
                    // 好评
                    doctorVo.setPraiseNum(dsv.getPraiseCount());
                    // 名称
                    doctorVo.setName(dsv.getName());
                    // 头像地址 ( 按条件查询医生，必为已认证医生，头像正常处理 )
                    // TODO 搜索服务是否默认查询已认证医生
                    doctorVo.setPhoto(ImgUtil.getDoctorPhoto(dsv.getHeadUrl()));
                    // 专长
                    doctorVo.setExpertise(dsv.getExpertise());
                    // 与当前用户关系 TODO:优化，缓存医患关系
                    boolean personal = this.patientDao.existPersonalRelation(patientId, dsv.getId());
                    boolean attend = this.patientDao.existAttendRelation(patientId, dsv.getId());
                    if (personal) {
                        doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_PERSONAL);
                    } else if (attend) {
                        doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_ATTEND);
                    } else {
                        doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_NULL);
                    }
                    // 在线状态，默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
                    doctorVo.setStatus(1);
                    // if (validateDoctorOnline(dsv.getId())) {
                    // doctorVo.setStatus(1);
                    // } else {
                    // doctorVo.setStatus(0);
                    // }

                    // 加入结果页集合
                    doctorVos.add(doctorVo);
                }
                pageVO = CustomizedPageConvertor.buildPageVOWithCustom(pageObject.getPageNo(), pageObject.getPageSize(), doctorVos,
                        pageObject.getTotalCount(), pageObject.getOrder());
            }
        } catch (Exception e) {
            LOGGER.error("search doctor error ! keyword :{},departmentId :{},cityId :{},patientId :{},page :{},num :{}", keyword, departmentId,
                    cityId, patientId, page, num, e);
        }
        // 处理返回
        return pageVO;
    }

    @Override
    public DoctorVO getNewPersonalDoctor(Long patientId) {
        Doctor doctor = this.doctorDao.getNewPersonalDoctor(patientId);
        if (doctor == null) {
            // 若患者目前未扫码关注过医生
            DoctorVO emptyVO = new DoctorVO();
            emptyVO.setHospital("");
            emptyVO.setHospitalId(0);
            emptyVO.setDepartment("");
            emptyVO.setDepartmentId(0);
            emptyVO.setName("");
            emptyVO.setDoctorId(0L);
            emptyVO.setBindTime(0L);

            return emptyVO;
        }
        DoctorVO newPersonal = this.buildNewPersonalDoctor(doctor);
        // 患者关注医生时间（患者微信端：创建病例默认时间 使用 ）
        Date bindDate = new Date();
        if (this.patientDao.existPersonalRelation(patientId, doctor.getId())) {
            bindDate = this.patientPersonDoctorDao.get(new PatientPersonDoctorPK(patientId, doctor.getId())).getCreateAt();
        }
        newPersonal.setBindTime(bindDate.getTime());
        return newPersonal;
    }

    /**
     * 构建最新私人医生信息 PatientDoctorService.buildNewPersonalDoctor()<BR> <P>Author :
     * Amber </P> <P>Date : 2015年9月11日 </P>
     *
     * @param doctor
     * @return
     */
    private DoctorVO buildNewPersonalDoctor(Doctor doctor) {
        DoctorVO newPersonal = new DoctorVO();
        newPersonal.setDoctorId(doctor.getId());
        newPersonal.setName(doctor.getName());
        // 缓存获取医生科室信息
        // 未认证医生无科室等数据处理,医生手动输入科室departmentId为0
        if (null != doctor.getDepartmentId() && 0 != doctor.getDepartmentId()) {// 存在科室，且非自定义
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            newPersonal.setDepartmentId(doctor.getDepartmentId());
            if (departmentVO != null) {// 获取科室名
                newPersonal.setDepartment(departmentVO.getName());
            } else {// 缓存没有科室信息，数据库读取
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                newPersonal.setDepartment(department.getName());
            }
        } else {
            newPersonal.setDepartmentId(0);
            newPersonal.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }
        // 获取医生医院信息
        if (null != doctor.getHospitalId()) {
            String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());
            newPersonal.setHospitalId(doctor.getHospitalId());
            if (StringUtils.isEmpty(hpName)) {
                newPersonal.setHospital(doctor.getHospitalName());
            } else {
                newPersonal.setHospital(hpName);
                newPersonal.setHospital(hpName);
            }
        } else {
            newPersonal.setHospitalId(0);
            newPersonal.setHospital("");
        }
        return newPersonal;
    }

    @Override
    public boolean getPersonalRelation(Long patientId, Long doctorId) {
        return this.patientDao.existPersonalRelation(patientId, doctorId);
    }

    private PersonalRelation findPersonalDoctor(Doctor doctor, Patient patient) {
        // 处理返回，医生信息
        DoctorVO doctorVo = new DoctorVO();
        doctorVo.setDoctorId(doctor.getId());
        doctorVo.setName(doctor.getName() == null ? "" : doctor.getName());
        doctorVo.setPhotoOnState(doctor.getHeadUrl(), doctor.getStatus());
        doctorVo.setAuthStatus(doctor.getStatus());
        // 图文咨询收费设置
        DoctorCharge doctorCharge = this.doctorChargeService.getDoctorChargeInfo(doctor.getId(), DrChargeConfig.TYPE_MESSAGE);
        // 如果开启图文咨询
        if (doctorCharge != null) {
            doctorVo.setConsultCost(doctorCharge.getCharge());
        }

        // 处理返回，患者信息
        PatientVO patientVo = new PatientVO();
        patientVo.setPatientId(patient.getId());
        // 患者完善过资料时返回真是姓名
        patientVo.setNickName(StringUtils.isNotEmpty(patient.getName()) ? patient.getName()
                : (StringUtils.isEmpty(patient.getNickName()) ? "互联网医院患者" : patient.getNickName()));
        patientVo.setCanTalk(patient.cantalk());

        // 处理返回，关联信息
        PersonalRelation personalRelation = new PersonalRelation();
        personalRelation.setDoctor(doctorVo);
        personalRelation.setPatient(patientVo);

        // 本时间与实际关联时间可能有误差，不影响页面显示
        personalRelation.setCreateAt(new Date());
        return personalRelation;
    }

    @Override
    public PersonalRelation addDoctorToNewPatient(Patient patient, Long doctorId) throws Exception {
        // 患者验空
        if (patient == null) {
            LOGGER.error("new patient bind doctor,patient not exist!");
            throw new BusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        // 医生账户
        Doctor doctor = this.doctorDao.get(doctorId);
        // 绑定
        PersonalRelation personalRelation = this.addPersonalDoctor(patient, doctor, PatientConstant.PERSONAL_SOURCE_WEIXIN);
        // 设置首推
        patient.setRecomDoctor(doctorId);
        return personalRelation;
    }

    /**
     * 根据患者id查询关注医生列表
     *
     * @param patientId
     * @param page
     * @param num
     * @return
     * @throws Exception
     * @Author linhf
     * @Date 2016年4月21日
     * @see com.naiterui.ehp.bs.patient.service.IPatientDoctorService#getPrivateDoctorList(java.lang.Long,
     * int, int)
     * @since 1.0.0
     */
    @Override
    public PageVO<DoctorVO> getPrivateDoctorList(Long patientId, int page, int num) {
        // 根据患者id查询患者的所有私人医生列表ids
        Integer accountStatus = 0;// 账户状态0:正常，1:禁用
        PageVO<DoctorVO> doctorList = this.getMyPrivateDoctor(patientId, page, num, accountStatus);
        return doctorList;
    }

    /**
     * 获取患者与某医生最近的一条聊天信息 PatientDoctorService.getFirstMesageByPD()
     *
     * @param patientId
     * @param doctorId
     * @return
     * @Author Amber
     * @Date 2015年12月3日
     * @since 1.0.0
     */
    private MessageVO getFirstMesageByPD(Long patientId, Long doctorId) {
        if (patientId == null || doctorId == null) {
            return null;
        }
        List<Message> messages = this.messageDao.queryFirstMessages(patientId, doctorId);
        if (messages.size() > 0) {
            Message message = messages.get(0);
            MessageVO messageVO = new MessageVO();
            messageVO.setType(message.getType());
            messageVO.setTime(message.getSendTime());
            if (message.getType() == PatientConstant.MESSAGE_TYPE_TEXT) {
                // 文本消息或超链接设置消息内容
                messageVO.setContent(message.getContent().toString());
            } else if (message.getType() == PatientConstant.MESSAGE_TYPE_HYPERLINK) {
                Object content = message.getContent();
                if (content instanceof LinkedHashMap) {
                    messageVO.setContent(((LinkedHashMap) content).get("orgin").toString());
                }
            } else {
                messageVO.setContent(JSON.serialize(message.getContent()));
            }
            // 查询消息对应的会话
            ConsultSession consultSession = this.consultSessionDao.getLastConsultByPatientAndDoctor(patientId, doctorId);
            if (consultSession != null) {
                // 返回会话id
                messageVO.setConsultSessionId(consultSession.getSessionId());
                // 返回会话开始时间
                messageVO.setStartTime(consultSession.getStartTime().getTime());
                // 返回会话结束时间
                if (consultSession.getEndTime() != null) {
                    messageVO.setEndTime(consultSession.getEndTime().getTime());
                }

            }
            return messageVO;
        }
        return null;
    }

    @Override
    public DoctorVO getDoctorByDoctorId(Long doctorId) {
        if (doctorId == null) {
            return null;
        }

        Doctor doctor = this.doctorDao.get(doctorId);
        DoctorVO doctorVo = new DoctorVO();
        // 医生姓名
        doctorVo.setName(doctor.getName());
        doctorVo.setAuthStatus(doctor.getStatus());
        // 认证过的医生显示
        doctorVo.setPhoto(doctor.getHeadUrl());
        doctorVo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        // 医院名称
        if ((doctor.getHospitalId() != null) && (0 != doctor.getHospitalId())) {
            doctorVo.setHospital(this.doctorDao.getHospitalName(doctor.getHospitalId()));
        } else {
            // 医院名称
            doctorVo.setHospital(doctor.getHospitalName());
        }
        // 医生所在科室
        if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            if (departmentVO != null) {
                // 设置患者科室
                doctorVo.setDepartment(departmentVO.getName());
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    // 设置患者科室
                    doctorVo.setDepartment(department.getName());
                }
            }
        } else {
            doctorVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }
        return doctorVo;
    }

    @Override
    public Map<String, Object> saveCommentAndPraise(ConsultSession consultSession, Integer starLevel, String commentContent, String rewardType,
                                                    Long extId, Integer origin) throws Exception {
        // 返回患者id,会话id
        Map<String, Object> result = new HashMap<>();
        result.put("patientId", consultSession.getPatientId());
        result.put("consultSessionId", consultSession.getId());

        Long commentId = null;
        starLevel = starLevel == null ? PatientConstant.STARS_LEVEL_5 : starLevel;

        // 获取会话已存在评价
        DrConsultComment consultComment = null;
                /*this.drConsultCommentDao.getCommentByConsult(consultSession.getPatientId(), consultSession.getDoctorId(),
                consultSession.getId());*/
        // 没有评价
        /*if (consultComment == null) {
            // 处理评价
            commentId = this.drConsultCommentService.addComment(consultSession, starLevel, commentContent, rewardType);
            LOGGER.info("new comment save success consultSessionId {},patientId {},doctorId {}", consultSession.getId(),
                    consultSession.getPatientId(), consultSession.getDoctorId());
        } else {
            commentId = consultComment.getId();
            // 如果第一次有打赏，取消支付，第二次没有打赏信息则需要更改评论状态为待审核
            RewardVO rewardVo = this.rewardService.getRewardByCommentAndConsultSession(commentId, consultSession.getId());
            if (rewardVo != null && (null == rewardType || "".equals(rewardType))) {
                consultComment.setStatus(PatientConstant.COMMENT_PENDING_AUDIT_STAUTS);
            }
            // 取消支付后，重新保存下评价信息
            consultComment.setStarLevel(starLevel);
            consultComment.setCommentContent(commentContent);
            consultComment.setRemark(PatientConstant.STARS_DESC.get(starLevel - 1));
            //this.drConsultCommentDao.saveOrUpdate(consultComment);
            LOGGER.info("comment save success consultSessionId {},patientId {},doctorId {}", consultSession.getId(), consultSession.getPatientId(),
                    consultSession.getDoctorId());
            if (rewardVo != null && (null == rewardType || "".equals(rewardType))) {
                // 更新问诊评价状态
                consultSession.setCommnetStatus(ConsultSession.HAVE_COMMENT);
                this.consultSessionDao.saveOrUpdateConsultSession(consultSession);
            }
        }*/
        // 处理打赏信息
        if (null != rewardType && !"".equals(rewardType) && commentId != null) {
            Reward rewardInfo = this.rewardDao.getRewardByCommentAndConsultSession(commentId, consultSession.getId());
            Long rewardId = null;
            if (rewardInfo == null) {
                // 保存打赏信息
                Reward reward = new Reward();
                reward.setDoctorId(consultSession.getDoctorId());
                reward.setPatientId(consultSession.getPatientId());
                reward.setRewardInfo(rewardType);
                reward.setCommentId(commentId);
                reward.setCreateAt(new Date());
                reward.setStatus(PatientConstant.REWARD_INVALID_STATUS);
                reward.setConsultSessionId(consultSession.getId());
                rewardId = (Long) this.rewardDao.save(reward);
                LOGGER.info("new reward save success consultSessionId {},patientId {},doctorId {}", consultSession.getId(),
                        consultSession.getPatientId(), consultSession.getDoctorId());
            } else {
                rewardId = rewardInfo.getId();
                // 取消支付后，重新保存打赏道具信息
                rewardInfo.setRewardInfo(rewardType);
                rewardInfo.setCreateAt(new Date());
                this.rewardDao.saveOrUpdate(rewardInfo);
                LOGGER.info("reward save success  consultSessionId {},patientId {},doctorId {}", consultSession.getId(),
                        consultSession.getPatientId(), consultSession.getDoctorId());
            }
            LOGGER.info("product order start patientId{},rewardId{},extId{}", consultSession.getPatientId(), rewardId, extId);
            PayInfo payInfo = this.payInfoService.savePayInfo(consultSession.getPatientId(), PayInfo.PAY_USER_TYPE_PT, rewardId,
                    PayInfo.PAY_SOURCE_REWARD, extId, origin);
            LOGGER.info("product order end success patientId{},rewardId{},extId{}", consultSession.getPatientId(), rewardId, extId);
            // 0表示打赏只有免费道具
            if (payInfo != null) {
                String orderSn = payInfo.getOrderSn();
                RedisUtil.valueOps().set(PayInfo.ORDER_SN_WFT + orderSn, orderSn, 120);
                result.put("price", payInfo.getActualPrice());
                result.put("orderNo", orderSn);
                result.put("sign", this.payInfoService.getOrderSign(consultSession.getPatientId(), PayInfo.PAY_USER_TYPE_PT, orderSn));
            }
        }
        // 异步调用，图文咨询接口 对差评进行处理
        if (starLevel < 3) {
            this.asyncNegativeComment(consultSession.getSessionId());
        }
        return result;
    }

    // 异步调用，图文咨询接口 对差评进行处理
    private void asyncNegativeComment(String sessionId) {
        ThreadPoolUtil.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    PatientDoctorServiceImpl.this.remoter.getNegativeComment(sessionId);
                } catch (BusinessException e) {
                    LOGGER.error("调用线上诊室差评接口异常", e);
                }
            }
        });
    }

    @Override
    public boolean haveFreeReward(Long patientId, Long rewardId) throws PatientBusinessException {
        boolean haveFree = false;
        // 获取打赏历史（用户可能多次取消支付，所以有可能存在多个失败订单对应的记录）
        List<PayInfoItem> payInfoItemList = this.payInfoItemDao.getPayInfoItemByPatientAndReward(patientId, rewardId);
        if (payInfoItemList != null && payInfoItemList.size() > 0) {
            boolean flag = true;
            for (PayInfoItem item : payInfoItemList) {
                Long orderId = item.getOrderId();
                PayInfo payInfo = this.payInfoDao.get(orderId);
                // 如果有支付成功或者待支付状态的订单则不能享有免费机会
                if (PayInfo.PAY_STATUS_SUCCESS == payInfo.getStatus() || PayInfo.PAY_STATUS_PRE == payInfo.getStatus()) {
                    flag = false;
                }
            }
            if (flag) {
                haveFree = true;
            }
        } else {
            haveFree = true;
        }
        return haveFree;
    }

    @Override
    public DoctorVO getDoctorDetailFromIm(Long doctorId, Long patientId, Integer clientType) throws BusinessException {
        // 密钥验证
        Doctor doctor = this.doctorDao.get(doctorId);
        // 医生不存在
        if (doctor == null) {
            LOGGER.error("getDoctorDetail Error ; doctor not exist : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        DoctorVO doctorVo = new DoctorVO();

        if (patientId != null) {
            Patient patient = this.patientDao.get(patientId);
            // 患者不存在
            if (patient == null) {
                LOGGER.error("getDoctorDetail Error ; patient not exist : patientId {}, doctorId {}", patientId, doctorId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
            }
            // 患者账号被禁用
            if (patient.getAccountStatus() != 0) {
                LOGGER.error("getDoctorDetail Error ; patient account status wrong : patientId {}, doctorId {}", patientId, doctorId);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_ACCOUNT_ERROR);
            }

        }

        // 基础信息
        doctorVo.setDoctorId(doctor.getId());
        doctorVo.setName(doctor.getName() == null ? "" : doctor.getName());
        doctorVo.setAuthStatus(doctor.getStatus());
        doctorVo.setPhotoOnState(doctor.getHeadUrl(), doctor.getStatus());
        doctorVo.setTitle(doctor.getTitleId() == null ? "" : TitleUtil.getTitle(doctor.getTitleId()));
        doctorVo.setExpertise(doctor.getExpertise() == null ? "" : doctor.getExpertise());
        doctorVo.setIntroduction(doctor.getIntroduction() == null ? "" : doctor.getIntroduction());
        doctorVo.setAccountStatus(doctor.getAccountStatus());
        // 获取医生患者数
        Integer paitentNum = this.doctorDao.getPatientNum(doctorId);
        doctorVo.setPatientNum(paitentNum);

        // 获取医生好评数,总评价数计算好评率
        Map<String, Integer> commentNumMap = this.doctorDao.getDoctorCommentNum(doctorId);
        // 总评价数
        Integer allCommentNum = commentNumMap.get("all");
        // 好评数
        Integer goodCommentNum = commentNumMap.get("good");
        // 好评率
        Integer praiseRate = 0;
        if (allCommentNum == 0 || (allCommentNum.intValue() == goodCommentNum.intValue())) {
            praiseRate = 100;
        } else {
            Double result = Double.parseDouble(goodCommentNum.toString()) / Double.parseDouble(allCommentNum.toString());
            BigDecimal bigdecimalPraise = new BigDecimal(result * 100).setScale(0, BigDecimal.ROUND_HALF_UP);
            praiseRate = bigdecimalPraise.intValue();
        }
        doctorVo.setPraiseRate(praiseRate + "%");

        // 是否已关注 绑定也算关注
        boolean attended = this.patientDao.existAttendRelation(patientId, doctorId);
        boolean personal = this.patientDao.existPersonalRelation(patientId, doctorId);
        if (personal) {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_PERSONAL);
        } else if (attended) {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_ATTEND);
        } else {
            doctorVo.setRelation(PatientConstant.RELATIONN_TYPE_NULL);
        }
        // 科室
        if (doctor.getDepartmentId() != null && doctor.getDepartmentId() != 0) {// 存在科室，且非自定义
            // 医生有科室，先从缓存查询科室信息
            DepartmentVO departmentVO = BaseParamCacheUtil.getDepartmentFromRedis(doctor.getDepartmentId());
            if (departmentVO != null) {
                // 设置患者科室
                doctorVo.setDepartment(departmentVO.getName());
            } else {
                // 缓存中没有则去读库查询
                Department department = this.departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    // 设置患者科室
                    doctorVo.setDepartment(department.getName());
                }
            }
        } else {
            doctorVo.setDepartment(doctor.getCustomDepartment() == null ? "" : doctor.getCustomDepartment());
        }

        // 医院名称
        String hpName = this.doctorDao.getHospitalName(doctor.getHospitalId());
        if (StringUtils.isEmpty(hpName)) {
            doctorVo.setHospital(doctor.getHospitalName() == null ? "" : doctor.getHospitalName());
        } else {
            doctorVo.setHospital(hpName);
        }

        // 在线状态 默认都为在线状态 V1.4 @2015-11-16 by zhoupeipei
        doctorVo.setStatus(1);

        // 线上线下问诊时间
        doctorVo.setOutlineTime(this.getDoctorConsults(doctorId));
        // 大白云诊时间
        // doctorVo.setOnlineTimes(getDoctorBayConsults(doctorId));

        // 门诊地址
        if (doctor.getHospitalId() != null) {
            Hospital hospital = this.doctorDao.getDoctorHospital(doctor.getHospitalId());
            doctorVo.setOutlineOn(hospital == null || hospital.getAddress() == null ? "" : hospital.getAddress());
        } else {
            doctorVo.setOutlineOn("");
        }

        // 图文咨询费用
        doctorVo.setConsultCost(0);

        // 获取医生开通服务
        DrServiceItems drServiceItem = this.drServiceItemService.getDoctorChargeItems(doctor.getId());

        if (drServiceItem != null && drServiceItem.validateOpenItem(DrChargeConfig.TYPE_VIDEO)) {
            // 视频咨询获取
            DoctorCharge doctorCharge = this.doctorChargeDao.getCharge(doctor.getId(), DrChargeConfig.TYPE_VIDEO);
            Integer videoCost = (doctorCharge.getCharge() != null) ? doctorCharge.getCharge() : Integer.valueOf(0);
            Long chargePeriod = (doctorCharge.getChargePeriod() != null) ? doctorCharge.getChargePeriod() : Long.valueOf(0);
            // 转化成分钟
            Integer videoLength = chargePeriod.intValue() / (1000 * 60);
            // 设置视频咨询费用
            doctorVo.setVideoCost(videoCost);
            // 设置视频咨询收费时长
            doctorVo.setVideoLength(videoLength);
            // 已开通视频咨询
            doctorVo.setIsOpenVideo(1);
        } else {
            // 未开通视频咨询
            doctorVo.setIsOpenVideo(0);
        }

        // 设置医生打赏信息
        PageVO<RewardVO> pageVoResult = this.rewardService.getRewardListByDoctorId(doctorId, 1, 2);
        doctorVo.setTotleReward(pageVoResult.getTotalCount());

        // 微信端返回打赏列表，app端不返回打赏列表
        if (clientType == 2) {
            // 设置打赏列表
            doctorVo.setRewardList(pageVoResult.getResult());
        }
        return doctorVo;
    }

    @Override
    @Transactional
    public Long getFirstDoctorByPatient(Long patientId) {
        // 按照创建时间升序查找私人医生
        List<PatientPersonDoctor> ppdList = this.patientPersonDoctorDao.getPersonPatientBindDoctor(patientId);
        Long doctorId = null;
        if (ppdList != null && ppdList.size() > 0) {
            for (PatientPersonDoctor ppd : ppdList) {
                Doctor doctor = this.doctorDao.get(ppd.getPersonPK().getDoctorId());
                // 医生状态为正常
                if ((doctor != null) && (doctor.getAccountStatus() == 0)) {
                    doctorId = doctor.getId();
                    break;
                }
            }
        }
        return doctorId;
    }

    @Override
    public List<DoctorVO> getMyDoctorList(Long patientId, Long doctorId) throws BusinessException {
        // 验证患者是否存在
        Patient patient = this.patientDao.get(patientId);

        PatientValidation.accountStatusValidate(patient, String.format("getMyDoctors Error ; patient not exist : patientId %s", patientId));

        this.patientService.isAllDoctorsDisable(patientId);

        List<DoctorVO> doctorList = this.doctorDao.getMyDoctorList(patientId, 0);

        // 获取医生信息
        this.getDoctorDetailInfo(patientId, doctorList, doctorId);

        return doctorList;
    }

    @Override
    public void saveCheckedDoctor(Long patientId, Long doctorId) throws PatientBusinessException {
        // 校验医患关系-正常
        List<PatientPersonDoctor> patientPersonDoctorList = this.patientPersonDoctorDao
                .getPatientDoctorRelation(doctorId, patientId, PatientPersonDoctor.RELATION_FLAG_NORMALITY);
        //
        if (CollectionUtils.isEmpty(patientPersonDoctorList)) {
            LOGGER.error("记录需求清单患者选中的医生 ; 医患关系不存在 : patientId {}, doctorId {}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR);
        }

        // 保存选择的医生id到redis
        RedisUtil.hashOps().hset(PatientConstant.REDIS_KEY_PATIENT_DRUG_CHECKED_DOCTOR_ID, patientId.toString(), doctorId.toString());
    }

    @Override
    public DoctorCheckVO getRecomAndPersonalDoctorInfo(Long patientId) throws PatientBusinessException {
        Patient patient = this.patientDao.get(patientId);
        PatientValidation.accountStatusValidate(patient, String.format("getMyDoctors Error ; patient not exist : patientId %s", patientId));
        DoctorCheckVO doctorCheckVO = new DoctorCheckVO();
        // 判断上级医生
        Long recomDoctor = patient.getRecomDoctor();
        if (recomDoctor == null) {
            doctorCheckVO.setHasRecom(false);
        } else {
            doctorCheckVO.setHasRecom(true);
        }

        // 判断私人医生
        List<PatientPersonDoctor> ppdList = this.patientPersonDoctorDao.getPersonPatientBindDoctor(patientId);
        if (CollectionUtils.isEmpty(ppdList)) {
            doctorCheckVO.setHasPersonal(false);
        } else {
            // 如果所有的私人医生均已屏蔽，则无私人医生
            Set<Long> deleteDoctorIds = new HashSet<Long>();
            for (PatientPersonDoctor patientPersonDoctor : ppdList) {
                if (patientPersonDoctor.getRelationFlag() != null
                        && patientPersonDoctor.getRelationFlag().intValue() == PatientConstant.PERSONAL_DOCTOR_RELATION_FLAG_DELETE) {
                    deleteDoctorIds.add(patientPersonDoctor.getPersonPK().getDoctorId());
                }
            }
            if (deleteDoctorIds.size() == ppdList.size()) {
                doctorCheckVO.setHasPersonal(false);
            } else {
                doctorCheckVO.setHasPersonal(true);
            }
        }
        return doctorCheckVO;
    }

    @Override
    public RevisitDoctorBO getRevisitDoctor(Long patientId, Long doctorId) {
        DoctorVO doctorVO = this.getDoctorByDoctorId(doctorId);
        Integer messageCharge = drMessageConsultChargeDao.getChargeById(doctorId, patientId);
        return RevisitDoctorBO
                .builder()
                .consultPrice(messageCharge)
                .department(doctorVO.getDepartment())
                .doctorName(doctorVO.getName())
                .headUrl(doctorVO.getPhoto())
                .hospital(doctorVO.getHospital())
                .status(doctorVO.getAuthStatus())
                .title(doctorVO.getTitle())
                .build();
    }

    @Override
    public void startChat(Long patientId, Long doctorId) {

        Patient patient = patientDao.get(patientId);
        Doctor doctor = doctorDao.get(doctorId);
        this.startChat(patient, doctor, true);
    }

    @Override
    public void startChat(Patient patient, Doctor doctor, boolean needAuth) {
        if (doctor == null || patient == null) {
            return;
        }
        Long patientId = patient.getId();
        Long doctorId = doctor.getId();
        RedisUtil.hashOps().hset(CommonConstant.CONSULT_PATIENT_AIM, patientId.toString(), doctorId.toString());
        RedisUtil.hashOps().hset(CommonConstant.CONSULT_PATIENT_AIM_NAME, patientId.toString(), doctor.getName());

        if (!needAuth) {
            //若无需认证等客服消息提示，忽略校验及相关推送
            return;
        }

        if (Patient.REAL_STATUS_SUCCESS != patient.getStatus()) {
            //患者未认证：客服消息——>您还未完善个人信息，点击完善(个人信息认证链接)
//            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "感谢您信任并使用施强健康，线上问诊需实名认证，否则无法咨询医生，感谢您的配合。\n----------\n" +
//                    webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
//                            PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(), "点击完成认证"));
//            return;
        }

        //医患从未产生过病历，需要等待医生首次填写病历
        /*boolean existMedicalCache = RedisUtil.hashOps().hexist(CommonConstant.CONSULT_MEDICAL_RECORD_EXIST, patientId + "_" + doctorId);
        if (!existMedicalCache) {
            //根据卫健委相关规定，需要医生为您补充线下就诊病历后，方可针对相同诊断进行线上复诊，请耐心等待XX医生完善您的病历信息。
            customMsgApiService.sendSystemMsg(patient.getOpenId(), "根据卫健委相关规定，需要医生为您补充线下就诊病历后，才能针对相同诊断进行线上复诊，请耐心等待" + doctor.getName() + "医生完善您的病历信息。");
            return;
        }*/

        //免责协议(当前会话是否给医生推送过病历) FIXME 会话判断
//        if (RedisUtil.keyOps().existsKey(CommonConstant.CONSULT_DISCLAIMER_SWITCH) && !RedisUtil.hashOps().hexist(CommonConstant.CONSULT_DISCLAIMER_ACTIVE, patientId + "_" + doctorId)) {
//            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(),
//                    String.format(ConfigKeyUtil.getString("wachat.sysmsg.disclaimer"), doctor.getName(),
//                            webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
//                                    PatientJumperEnum.PATIENT_MEDICAL_RECORD_LIST.encodeWxParamStr(doctorId.toString()), "点击选择病历或填写病情描述")));
//            return;
//        }
        //判断聊天通道是否已禁言
        String consultAllowedKey = "consult_allowed_" + doctorId + "_" + patientId;
        if (RedisUtil.keyOps().existsKey(consultAllowedKey)) {
            Map<String, Object> map = null;
            try {
                map = consultSessionService.checkMessageConsultStatus(patientId, doctorId);
            } catch (BusinessException e) {
                e.printStackTrace();
            }
            Integer flag = (Integer) map.get("flag");
            Integer consultCost = (Integer) map.get("consultCost");
            if (flag != 1 && consultCost != 0) {
                //提醒微信患者进行支付
                messageSendService.sendPatientNeedPayMsg(patientId, doctorId, doctor.getName(), consultCost);
                return;
            }
            return;
        }
        customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "您与" + doctor.getName() + "医生的咨询已开始。请描述您的症状和问题吧~");
    }

    @Override
    public void agreeDisclaimer(Long patientId, Long doctorId, Integer type, String recordId, Boolean agree) throws BusinessException {

        Patient patient = patientDao.get(patientId);
        Doctor doctor = doctorDao.get(doctorId);
        if (patient == null || doctor == null) {
            return;
        }
        if (agree) {
            // 记录类型, 1:病历,2:病情描述，常量抽离
            String content = emrFeginClient.getDiseaseContent(doctorId, patientId, type, recordId);
            Integer msgType;
            switch (type) {
                case 1:
                    msgType = PatientMsgSendParamBO.MsgType.MEDICALRECORD;
                    break;
                case 2:
                    msgType = PatientMsgSendParamBO.MsgType.PATIENTDISEASE;
                    break;
                default:
                    //TODO 非法病历类型异常
                    throw new BusinessException(ExceptionCodes.HTTP_ERR);
            }

            //切换该医生为当前咨询你医生
            RedisUtil.hashOps().hset(CommonConstant.CONSULT_PATIENT_AIM, patientId.toString(), doctorId.toString());
            RedisUtil.hashOps().hset(CommonConstant.CONSULT_PATIENT_AIM_NAME, patientId.toString(), doctor.getName());

            RedisUtil.hashOps().hset(CommonConstant.CONSULT_DISCLAIMER_ACTIVE, patientId + "_" + doctorId, Boolean.TRUE.toString());

            EventUtil.publishEvent(new WxMsgEvent(patient.getOpenId(), content, recordId, msgType));
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "您的病情已发送给医生，请耐心等待医生回复，也可以继续补充问题描述~");
        }
    }

    @Override
    public PatientAssistantVO assistantAuthorizeInfo(Long doctorId, Long patientId) throws PatientBusinessException {
        Patient patient = patientDao.getPatient(patientId);
        // 客服电话
        if (patient == null || patient.getAccountStatus() != 0) {
            // 客服消息——>很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "很抱歉，您的账户已被禁止使用。如需了解详情，如有疑问，请拨打0571-29601197电话咨询，我们将竭诚为您服务");
            throw new PatientBusinessException(ExceptionCodes.IDCARD_INFO_PROHIBIT);
        }
        //微信上患者id
        String openId = patient.getOpenId();
        if (Patient.REAL_STATUS_SUCCESS != patient.getStatus()) {
            //患者未认证：客服消息——>您还未完善个人信息，点击完善(个人信息认证链接)
//            customMsgApiService.sendSystemMsg(patient.getAgencyId(), openId, "感谢您信任并使用施强健康，线上问诊需实名认证，否则无法咨询医生，感谢您的配合。\n----------\n" +
//                    webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
//                            PatientJumperEnum.PATIENT_AUTH.encodeWxParamStr(), "点击完成认证"));
//            throw new PatientBusinessException(ExceptionCodes.IDCARD_INFO_CERTIFICATION);
        }

        //获取医生和患者此时的绑定关系
        PatientAssistantVO patientAssistantRelation = patientDoctorMapper.getPatientAssistantRelation(doctorId, patientId, PatientPersonDoctor.RELATION_FLAG_NORMALITY);
        if (patientAssistantRelation == null) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR);
        }

        return patientAssistantRelation;
    }

    @Override
    public void updatePatientAssistantStatus(PatientAssistantVO patientAssistantVO) throws PatientBusinessException {
        Long doctorId = patientAssistantVO.getDoctorId();
        Long patientId = patientAssistantVO.getPatientId();
        //获取医生和患者此时的绑定关系
        List<PatientPersonDoctor> patientDoctorRelation = patientPersonDoctorDao.getPatientDoctorRelation(doctorId, patientId, PatientPersonDoctor.RELATION_FLAG_NORMALITY);
        if (CollectionUtils.isEmpty(patientDoctorRelation)) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR);
        }
        //1授权，0未授权
        int statusInt = patientAssistantVO.getIsAuthorize() ? 1 : 0;
        PatientPersonDoctor patientPersonDoctor = patientDoctorRelation.get(0);
        if (statusInt != patientPersonDoctor.getAuthorizeStatus()) {
            patientPersonDoctor.setAuthorizeStatus(statusInt);
            //缓存患者授权医助状态，为了避免有过多的key,所以存为hash结构
            RedisUtil.hashOps().hset("authorize_pt_" + doctorId, String.valueOf(patientId), String.valueOf(patientAssistantVO.getIsAuthorize()));
            patientPersonDoctorDao.update(patientPersonDoctor);
            ThreadPoolUtil.execute(() -> imFeginClient.modifyMessageToAssistant(doctorId, patientId, patientAssistantVO.getIsAuthorize(), HeaderConstant.HEADER_ORIGIN_PATIENT_APP));
        }
    }

    @Override
    public Boolean isPatientAuthorizedAssistant(Long doctorId, Long patientId) {
        //缓存患者授权医助状态，为了避免有过多的key,所以存为hash结构
        String isAssistantAuthorizedStr = RedisUtil.hashOps().hget("authorize_pt_" + doctorId, String.valueOf(patientId));
        if (StringUtils.isNotEmpty(isAssistantAuthorizedStr)) {
            return Boolean.valueOf(isAssistantAuthorizedStr);
        }
        Boolean isAuthorized = false;

        //获取医生和患者此时的绑定关系中包含授权
        List<PatientPersonDoctor> patientDoctorRelation = patientPersonDoctorDao.getPatientDoctorRelation(doctorId, patientId, PatientPersonDoctor.RELATION_FLAG_NORMALITY);
        if (CollectionUtils.isNotEmpty(patientDoctorRelation)) {
            isAuthorized = patientDoctorRelation.get(0).getAuthorizeStatus() == 1;
        }
        RedisUtil.hashOps().hset("authorize_pt_" + doctorId, String.valueOf(patientId), String.valueOf(isAuthorized));
        return isAuthorized;
    }

    @Override
    public Boolean invitePatientAuthorizeAssistant(Long doctorId, Long patientId) {
        Boolean patientAuthorizedAssistant = isPatientAuthorizedAssistant(doctorId, patientId);
        if (patientAuthorizedAssistant) {
            return false;
        }
        Patient patient = patientDao.getPatient(patientId);
        Doctor doctor = doctorDao.get(doctorId);
        if (patient == null || doctor == null) {
            LOGGER.error("invitePatientAuthorizeAssistant，医生或患者未找到：doctorId:{},patientId:{}", doctorId, patientId);
            return false;
        }
        String openId = patient.getOpenId();
        //是否激活客服消息
        Boolean onActive = PatientCacheUtil.isOnActive(openId);

        String patientName = patient.getName();
        if (StringUtils.isEmpty(patientName)) {
            patientName = patient.getNickName();
        }
        if (patientName == null) {
            patientName = "未知";
        }
        String hospitalName = "未知";
        if (doctor.getHospitalId() != null) {
            Hospital hospital = hospitalDao.get(doctor.getHospitalId());
            hospitalName = hospital != null ? hospital.getName() : "未知";
        }
        if (onActive) {
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), "为了提供更好的服务，施强健康为您免费提供医生健康管家的全程关怀服务。健康管家会持续关注您的诊疗情况，协助医生为您解答日常问题");
        } else {
            String msgView = "为了提供更好的服务，施强健康为您免费提供医生健康管家的全程关怀服务。健康管家会持续关注您的诊疗情况，协助医生为您解答日常问题";
            // 非客服消息激活状态，模板消息——>推送
            OutlineMsg outlineMsg = OutlineMsg.builder().doctorName(doctor.getName()).hospitalName(hospitalName).patientName(patientName).consultMsg(msgView).build();
            outlineMsg.setOpenId(openId);
            outlineMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.CHAT_HISTORY.encodeWxParamStr(doctorId.toString())));
            templateNoticeService.notice(patient.getAgencyId(), outlineMsg);
        }
        if (onActive) {
            String content = "请问是否允许" + doctor.getName() + "医生健康管家参与到您的诊疗过程中，请点击以下链接同意：\n" +
                    webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(), ConfigUtil.getString("wechat.redirect.common.url"),
                            PatientJumperEnum.PATIENT_HEALTH_STEWARD.encodeWxParamStr(String.valueOf(doctorId + "_" + patientId)), "健康管家");
            customMsgApiService.sendSystemMsg(patient.getAgencyId(), patient.getOpenId(), content);
        } else {
            String msgView = "【授权健康管家】";
            // 非客服消息激活状态，模板消息——>推送
            OutlineMsg outlineMsg = OutlineMsg.builder().doctorName(doctor.getName()).hospitalName(hospitalName).patientName(patientName).consultMsg(msgView).build();
            outlineMsg.setOpenId(openId);
            outlineMsg.setTargetPage(webAuthorizeApiServiceImpl.getWebAuthorizeUrlSilent(patient.getAgencyId(),
                    ConfigUtil.getString("wechat.redirect.common.url"),
                    PatientJumperEnum.PATIENT_HEALTH_STEWARD.encodeWxParamStr(String.valueOf(doctorId + "_" + patientId))));
            templateNoticeService.notice(patient.getAgencyId(), outlineMsg);
        }

        return true;
    }

    @Override
    public CreateGroupVO getPrivateChatGroupInfo(Long ucDoctorId) {
        Long ucPatientId = UserUtil.getUserId();
        Doctor doctor = doctorDao.getDoctorUserCenter(ucDoctorId);
        if (null == doctor) {
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        //获取医生和患者此时的绑定关系
        List<PatientPersonDoctor> patientPersonDoctors = patientPersonDoctorDao.patientDoctorRelation(ucDoctorId, ucPatientId, 0);
        if (CollectionUtils.isEmpty(patientPersonDoctors)) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR);
        }
        Long patientId = 0L;
        Patient patient = null;
        if (patientPersonDoctors.size() > 1) {
            patientId = PatientUtil.getLatestPatient(ucPatientId).getPatientId();
        } else {
            patientId = patientPersonDoctors.get(0).getPersonPK().getPatientId();
        }
        patient = patientService.getPatient(patientId);
        if (patientId == 0L || null == patient) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_NOT_EXIST);
        }
        CreateGroupVO vo = new CreateGroupVO();
        CommonResponse<PrivateGroupVO> response = imServiceApi.getPrivateGroup(ucPatientId, ucDoctorId);
        if (response.isSuccess() && null != response.getData()) {
            vo.setGroupId(response.getData().getGroupId());
            vo.setOwner(String.valueOf(ucPatientId));
            vo.setPatientId(String.valueOf(patient.getId()));
        } else {
            //新建群聊-空群，发消息时拉进BD或发工单医助
            CreatePrivateGroupDTO createPrivateGroupDTO = new CreatePrivateGroupDTO();
            createPrivateGroupDTO.setDoctorId(ucDoctorId);
            createPrivateGroupDTO.setDoctorName(doctor.getName());
            createPrivateGroupDTO.setOwner(ucPatientId);
            String patientName = patient.getName() != null ? patient.getName() : (patient.getNickName() != null ? patient.getNickName() : "患者" + patient.getUcUserId());
            String groupName = patientName + "-" + doctor.getName();
            String description = patientName + "-" + doctor.getName() + "医生的私聊群";
            createPrivateGroupDTO.setGroupName(groupName);
            createPrivateGroupDTO.setDescription(description);
            GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
            groupMemberDTO.setIdentityType(UserTypeEnum.PATIENT.getValue());
            groupMemberDTO.setUserId(ucPatientId);
            groupMemberDTO.setUsername(patientName);
            groupMemberDTO.setHeadUrl(patient.getHeadUrl());
            groupMemberDTO.setOldUserId(patient.getId());
            groupMemberDTO.setGroupRole(3);
            createPrivateGroupDTO.setOwnerInfo(groupMemberDTO);
            createPrivateGroupDTO.setCreateTime(DateUtil.getCurrentDate());
            createPrivateGroupDTO.setGroupMembers(impGroupHandler.addGrouMemberBD(new ArrayList<>(), doctor.getId()));
            CommonResponse<CreatPrivateGroupVO> groupResponse = imServiceApi.createPrivateGroup(createPrivateGroupDTO);
            if (groupResponse.isSuccess()) {
                CreatPrivateGroupVO groupVO = groupResponse.getData();
                vo.setGroupId(groupVO.getGroupId());
                vo.setOwner(groupVO.getOwner());
                vo.setPatientId(String.valueOf(patient.getId()));
            }
        }
        return vo;
    }

    @Override
    public CreateGroupVO getGroupIdByGroupTypeAndUcDoctorId(Integer groupType, Long ucDoctorId, Long ucPatientId) {
        // 参数校验
        if (ucDoctorId == null || ucPatientId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生ID或患者ID不能为空");
        }
        if (groupType == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "群组类型不能为空");
        }
        // 查询医生信息
        Doctor doctor = doctorDao.getDoctorUserCenter(ucDoctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST, "医生不存在，ucDoctorId=" + ucDoctorId);
        }
        // 查询医生与患者的绑定关系（0 可能表示有效状态，建议定义常量）
        List<PatientPersonDoctor> relations = patientPersonDoctorDao.patientDoctorRelation(ucDoctorId, ucPatientId, 0);
        if (CollectionUtils.isEmpty(relations)) {
            throw new BusinessException(ExceptionCodes.PATIENT_DOCTOR_RELATION_ERROR,
                    "患者与医生无有效绑定关系，ucDoctorId=" + ucDoctorId + ", ucPatientId=" + ucPatientId);
        }
        CreateGroupVO vo = new CreateGroupVO();
        // 根据群组类型获取 groupId
        if (ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(groupType)) {
            CommonResponse<PrivateGroupVO> response = imServiceApi.getPrivateGroup(ucPatientId, ucDoctorId);
            PrivateGroupVO data = response.getData();
            if (data == null || StrUtil.isEmpty(data.getGroupId())) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未找到患者私有群组");
            }
            vo.setGroupId(data.getGroupId());
            return vo;
        }

        if (ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(groupType)) {
            CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
            String groupId = response.getData();
            if (StrUtil.isEmpty(groupId)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未找到医患群组");
            }
            vo.setGroupId(groupId);
            return vo;
        }
        throw new BusinessException(ExceptionCodes.PARAM_ERROR, "不支持的群组类型: " + groupType);
    }


    @Override
    public CommonResponse<Boolean> pushEfficacyEvaluation(EfficacyEvaluationDTO dto) {
        Long ucUserId = UserUtil.getUserId();
        dto.setCommitUserId(ucUserId);
        Patient patient = patientDao.getPatientByUcUserId(ucUserId);
        dto.setCommitAccountType(UserUtil.getRole());
        dto.setCommitUserName(StringUtils.isNotEmpty(patient.getName()) ? patient.getName() :
                (StringUtils.isNotEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + ucUserId));
        return assistantFeignClient.submitEfficacyEvaluation(dto);
    }

    @Override
    public CommonResponse<Boolean> pushEfficacyEvaluationNew(EfficacyEvaluationNewDTO dto) {
        Long ucUserId = UserUtil.getUserId();
        dto.setCommitUserId(ucUserId);
        Patient patient = patientDao.getPatientByUcUserId(ucUserId);
        dto.setCommitAccountType(UserUtil.getRole());
        dto.setCommitUserName(StringUtils.isNotEmpty(patient.getName()) ? patient.getName() :
                (StringUtils.isNotEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + ucUserId));
        return assistantFeignClient.submitEfficacyEvaluationNew(dto);
    }

    @Override
    public CommonResponse<Boolean> pushSatisfactionEvaluation(SatisfactionEvaluationDTO dto) {
        return assistantFeignClient.submitSatisfactionEvaluation(dto);
    }

    /**
     * 校验合作医院是否开启 预约挂号
     *
     * @param listResult
     * @param list
     */
    private void checkCooper(Result<List<CheckStartReserveBO>> listResult, List<DoctorVO> list) {
        if (listResult.isSuccess()) {
            //获取数据源
            List<CheckStartReserveBO> reserveBOS = listResult.getData();
            if (CollectionUtils.isNotEmpty(reserveBOS)) {
                //双重for 循环
                for (CheckStartReserveBO reserveBO : reserveBOS) {
                    for (DoctorVO doctorVO : list) {
                        //处理测试环境为空的老数据
                        if (doctorVO.getHospitalId() == null || doctorVO.getDepartmentId() == null) {
                            continue;
                        }
                        //匹配 医院和科室id  必须转换类型Long 保持一致
                        Long hospitalId = Long.valueOf(doctorVO.getHospitalId());
                        Long departmentId = Long.valueOf(doctorVO.getDepartmentId());
                        if (reserveBO.getHospitalId().equals(hospitalId) && reserveBO.getDepartmentId().equals(departmentId)) {
                            log.info("匹配 医院和科室id:{} {}", doctorVO.getHospitalId(), doctorVO.getDepartmentId());
                            //是合作医院
                            if (reserveBO.getCooperativeFlag() != null && reserveBO.getCooperativeFlag()) {
                                log.info("是合作医院");
                                //获取预约挂号开关  不为空且为true
                                doctorVO.setRegisterFlag(reserveBO.getStartReserve() != null && reserveBO.getStartReserve() ? 0 : 1);
                                log.info("doctorVO 预约挂号开关:{}", doctorVO.getRegisterFlag());
                            }
                        }
                    }
                }
            }

        } else {
            log.error("调用远程合作医院接口失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DrTeamInfoVO doctorTeamMemberInfo(Long ucPatientId, Long teamId, int page, int num) throws PatientBusinessException {
        DrTeamInfoVO drTeamInfoVO = patientPoolService.getDoctorTeamInfoByTeamIdAndUcPatientId(teamId, ucPatientId);
        //团队内所有医生id(包括团长)
        List<Long> ucDoctorIds = patientPoolService.getDoctorTeamMemberUcId(teamId);
        //过滤屏蔽医生
        if (CollectionUtils.isNotEmpty(blockedUcDoctorIds)) {
            ucDoctorIds = ucDoctorIds.stream()
                    .filter(ucDoctorId -> !blockedUcDoctorIds.contains(ucDoctorId))
                    .collect(Collectors.toList());
        }
        Long ucTeamLeaderId = drTeamInfoVO.getUcTeamLeaderId();

        //根据用户中心查询关注的医生
        Page<DoctorVO> doctorPage = doctorDao.getDoctorsByUcDoctorId(ucDoctorIds, page, num);
        List<DoctorVO> results = doctorPage.getResult();

        //获取医生信息
        this.getDoctorDetailInfo(ucPatientId, results, null);

        List<Integer> hospitalIds = results.stream().map(DoctorVO::getHospitalId).collect(Collectors.toList());
        Map<Integer, List<CureServicePackVO>> data;
        if (!CollectionUtils.isEmpty(hospitalIds)) {
            List<Integer> serviceOnHospital = patientDoctorMapper.getServiceOnHospital(hospitalIds);
            log.info("get hospitalIds, before:{}, after:{}", hospitalIds, serviceOnHospital);
            if (!CollectionUtils.isEmpty(serviceOnHospital)) {
                data = cureFeignClient.checkServiceOnBatch(serviceOnHospital, ucPatientId).getData();
            } else {
                data = new HashMap<>();
            }
        } else {
            data = new HashMap<>();
        }

        //医患关系map
        Map<Long, Boolean> releationMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(ucDoctorIds)) {
            releationMap = patientDao.existPersonalByDoctorIds(ucPatientId, ucDoctorIds);
        }
        for (DoctorVO doctorVO : results) {
            doctorVO.setCureServicePackVOS(data.get(doctorVO.getHospitalId()));
            if (ObjectUtil.equals(doctorVO.getDoctorUserId(), ucTeamLeaderId)) {
                doctorVO.setIsTeamLeader(1);
            }
            doctorVO.setAttended(releationMap.get(doctorVO.getDoctorUserId()));
        }

        //获取医生群组id
        List<BatchGroupIdsDTO> paramList = new ArrayList();
        results.forEach(doctorVO -> {
            BatchGroupIdsDTO batchGroupIdsDTO = new BatchGroupIdsDTO();
            batchGroupIdsDTO.setUcPatientId(ucPatientId);
            batchGroupIdsDTO.setUcDoctorId(doctorVO.getDoctorUserId());
            paramList.add(batchGroupIdsDTO);
        });
        log.info("调用im获取医生群组id：{}", paramList);
        CommonResponse<List<GroupIdsVO>> response = imServiceApi.batchGetGroupIds(paramList);
        log.info("调用im获取医生群组id code：{}, msg:{}", response.getCode(), response.getMsg());
        List<GroupIdsVO> groupIdsVOS = response.getData();
        if (!CollectionUtils.isEmpty(groupIdsVOS)) {
            Map<Long, GroupIdsVO> collect = groupIdsVOS.stream().collect(Collectors.toMap(GroupIdsVO::getUcDoctorId, Function.identity()));
            results.forEach(doctorVO -> {
                GroupIdsVO groupIdsVO = collect.get(doctorVO.getDoctorUserId());
                if (groupIdsVO != null) {
                    doctorVO.setGroupId(groupIdsVO.getGroupId());
                }
            });
        }

        //从问诊服务获取问诊状态和问诊诊费
        List<Long> doctorUserIds = results.stream().map(DoctorVO::getDoctorUserId).collect(Collectors.toList());
        CommonResponse<List<PatientDoctorConsultInfoVO>> result = cureFeignClient.getConsultInfoByDoctorAndPatient(ucPatientId, doctorUserIds);
        log.info("调用 crue 获取问诊状态: code:{}, msg:{}", result.getCode(), result.getMsg());
        if (!result.isSuccess()) {
            log.error("调用 crue 获取问诊状态和诊费是失败，返回参数：[{}]", result);
        }
        List<PatientDoctorConsultInfoVO> resultData = result.getData();
        Map<Long, PatientDoctorConsultInfoVO> map = Optional.ofNullable(resultData).orElse(new ArrayList<>())
                .stream().collect(Collectors.toMap(PatientDoctorConsultInfoVO::getDoctorId, Function.identity()));

        List<DoctorVO> finalResult = results.stream().map(doctorVO -> {
            PatientDoctorConsultInfoVO patientDoctorConsultInfoVO = map.get(doctorVO.getDoctorUserId());
            if (patientDoctorConsultInfoVO != null) {
                doctorVO.setConsultStatus(patientDoctorConsultInfoVO.getConsulting() ? DoctorVO.FREE_CONSULT : DoctorVO.NO_CONSULT);
                doctorVO.setConsultCost(patientDoctorConsultInfoVO.getCharge());
            }
            return doctorVO;
        }).collect(Collectors.toList());

        //远程校验是否合作医院及 开启预约挂号开关
        List<HospitalIdInfoRequest> hospitalIdInfoRequests = new ArrayList<>(finalResult.size());
        for (DoctorVO doctorVO : finalResult) {
            if (doctorVO.getDepartmentId() == null || doctorVO.getHospitalId() == null) {
                continue;
            }
            HospitalIdInfoRequest hospitalIdInfoRequest = new HospitalIdInfoRequest();
            hospitalIdInfoRequest.setHospitalId(Long.valueOf(doctorVO.getHospitalId()));
            hospitalIdInfoRequest.setDepartmentId(Long.valueOf(doctorVO.getDepartmentId()));
            hospitalIdInfoRequests.add(hospitalIdInfoRequest);
        }
        log.info("开始调用远程接口调用:{}", finalResult);
        Result<List<CheckStartReserveBO>> listResult = cooperationHospitalRemoteApi.listCheckStartReserve(hospitalIdInfoRequests);
        log.info("校验远程接口调用结果:{}", listResult);
        checkCooper(listResult, finalResult);

        // 查询医生电话咨询配置是否开启,ucPatient默认查询为0L的，status默认查询为开启的。
        List<DoctorConsultationFeeConfigVo> configs = cureFeignClientPlus.getDoctorPhoneConfiguration(new HashSet<>(ucDoctorIds), null, null);
        Map<Long, List<DoctorConsultationFeeConfigVo>> configMap = configs.stream().collect(Collectors.groupingBy(DoctorConsultationFeeConfigVo::getUcDoctorId));
        finalResult.forEach(doctorVO -> {
            doctorVO.setIsOpenPhone(CollectionUtil.isEmpty(configMap.get(doctorVO.getDoctorUserId())) ? 0 : 1);
        });

        drTeamInfoVO.setDoctorPage(CustomizedPageConvertor.pageConvert(doctorPage, finalResult));
        drTeamInfoVO.setPatientSpearCodeUrl(generateQrcode(doctorFeignClientPlus.getTeamSpreadCode(drTeamInfoVO.getId(), drTeamInfoVO.getTeamLeaderId())));
        return drTeamInfoVO;
    }

    @Override
    public PatientTeamVO bindTeamOtherDoctor(Long teamId, Long ucPatientId, Long ucDoctorId) {
        log.info("患者是否绑定团队内其他医生,teamId:{},ucPatientId:{},ucDoctorId:{}", teamId, ucPatientId, ucDoctorId);
        List<Long> ucDoctorIds = patientPersonDoctorDao.getPatientBindDoctorUcUserId(ucPatientId);
        PatientTeamVO patientTeamVO = PatientTeamVO.builder().bindTeamOtherDoctor(Boolean.FALSE).build();
        List<Long> doctorTeamMemberUcId = patientPoolService.getDoctorTeamMemberUcId(teamId);
        if (CollectionUtils.isEmpty(ucDoctorIds) || ucDoctorIds.stream().noneMatch(doctorTeamMemberUcId::contains)) {
            return patientTeamVO;
        }
        if (!ucDoctorIds.contains(ucDoctorId) && doctorTeamMemberUcId.contains(ucDoctorId)) {
            patientTeamVO.setBindTeamOtherDoctor(Boolean.TRUE);
        }
        return patientTeamVO;
    }

    @Override
    public TeamDoctorConsultVO teamDoctorConsultCheck(Long ucPatientId, Long ucDoctorId) {
        log.info("患者发起问诊校验,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
        Map<Long, TeamDoctorConsultDTO> consultConfig = consultHandler.getConsultConfig();
        TeamDoctorConsultDTO teamDoctorConsultDTO = consultConfig.get(ucDoctorId);

        // 默认的返回对象
        TeamDoctorConsultVO vo = TeamDoctorConsultVO.builder().whetherConsult(Boolean.TRUE).ucDoctorId(ucDoctorId).build();

        if (ObjectUtil.isNull(teamDoctorConsultDTO)) {
            log.info("患者发起问诊校验，该医生未加入限号名单配置,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            return vo;
        }

        // 查询患者是否在医生团队的患者池中
        Wrapper<DrTeamPatientPool> wrapper = Wrappers.<DrTeamPatientPool>lambdaQuery()
                .eq(DrTeamPatientPool::getUcPatientId, ucPatientId)
                .eq(DrTeamPatientPool::getTeamId, teamDoctorConsultDTO.getTeamId())
                .in(DrTeamPatientPool::getDelFlag, DelFlagEnum.NO.getValue());
        try {
            int count = patientPoolService.count(wrapper);
            if (count <= 0) {
                log.info("患者发起问诊校验，未加入该医生团队,ucPatientId:{},teamId:{}", ucPatientId, teamDoctorConsultDTO.getTeamId());
                return vo;
            }
            String key = RedisKeyGenerator.genTeamDoctorConsultCountKey(teamDoctorConsultDTO.getTeamId(), ucDoctorId);
            String consultCount = RedisUtil.valueOps().getString(key);
            if (ObjectUtil.isNotEmpty(consultCount)) {
                vo.setWhetherConsult(Integer.valueOf(consultCount) > 0);
            } else {
                vo.setWhetherConsult(teamDoctorConsultDTO.getConsultCount() > 0);
            }
            vo.setTeamId(teamDoctorConsultDTO.getTeamId());
        } catch (Exception e) {
            log.error("患者问诊医生团队校验异常，e:{}", e);
        }
        return vo;
    }

    @Override
    public void teamDoctorConsultCount(Long ucPatientId, Long ucDoctorId) {
        // 获取当前时间
        LocalTime currentTime = LocalTime.now();
        // 设定目标时间为当天的23:59:59
        LocalTime targetTime = LocalTime.of(23, 59, 59);
        try {
           Map<Long, TeamDoctorConsultDTO> consultConfig = consultHandler.getConsultConfig();
           TeamDoctorConsultDTO teamDoctorConsultDTO = consultConfig.get(ucDoctorId);
           if (ObjectUtil.isNull(teamDoctorConsultDTO)) {
               return;
           }
            // 查询患者是否在医生团队的患者池中
            int count = patientPoolService.count(Wrappers.<DrTeamPatientPool>lambdaQuery()
                    .eq(DrTeamPatientPool::getUcPatientId, ucPatientId)
                    .eq(DrTeamPatientPool::getTeamId, teamDoctorConsultDTO.getTeamId())
                    .in(DrTeamPatientPool::getDelFlag, DelFlagEnum.NO.getValue()));
            if (count <= 0) {
                return;
            }
           String key = RedisKeyGenerator.genTeamDoctorConsultCountKey(teamDoctorConsultDTO.getTeamId(), ucDoctorId);
           if(RedisUtil.keyOps().existsKey(key)){
               Long remainingCount = RedisUtil.keyOps().decr(key);
               log.info("团队医生被团队患者问诊,剩余问诊次数count:{}", remainingCount);
           } else {
               log.info("团队医生首次被团队患者问诊，加入缓存,count:{}", teamDoctorConsultDTO.getConsultCount() - 1);
               RedisUtil.valueOps().setString(key, String.valueOf(teamDoctorConsultDTO.getConsultCount() - 1), (int)Duration.between(currentTime, targetTime).getSeconds());
           }
       } catch (Exception e){
           log.error("患者向团队医生发起问诊error,e:{}",e);
       }
    }

    @Override
    public Integer getDoctorAuthorizeStatusById(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            LOGGER.error("医生未找到：doctorId:{}", doctorId);
            return 0;
        } else {
            return doctor.getAuthorizeStatus();
        }
    }

    @Override
    public CommonResponse<Boolean> pushEfficacyFeedback(EfficacyFeedbackDTO dto) {
        dto.setFlowFeedbackResultStatus(dto.getFlowResultStatus());
        if (FlowFeedbackResultEnum.FLOW_RESULT_DURING_MEDICATION.getCode().equals(dto.getFlowFeedbackResultStatus())) {
            Ensure.that(dto.getMedicationEndDate()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        }
        Long ucUserId = UserUtil.getUserId();
        dto.setCommitUserId(ucUserId);
        Patient patient = patientDao.getPatientByUcUserId(ucUserId);
        dto.setCommitAccountType(UserUtil.getRole());
        dto.setCommitUserName(StringUtils.isNotEmpty(patient.getName()) ? patient.getName() :
                (StringUtils.isNotEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + ucUserId));
        return assistantFeignClient.pushEfficacyFeedback(dto);
    }

    @Override
    public PageVO<DoctorVO> getMyDoctorDropDown(Long patientUserId, MyDoctorDTO myDoctorDTO) {
        //根据用户中心查询关注的医生
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<PatientPoolVO> page2 = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(myDoctorDTO.getPage(), myDoctorDTO.getNum());
        IPage<DoctorVO> myDoctorPage = patientDoctorMapper.getMyDoctorByUcPatientId(page2, patientUserId, myDoctorDTO.getUcDoctorIds());
        Page<DoctorVO> doctorPage = Page.buildPage((int) myDoctorPage.getCurrent(), (int) myDoctorPage.getSize(), myDoctorPage.getRecords(), myDoctorPage.getTotal());
        List<DoctorVO> results = doctorPage.getResult();

        if (CollectionUtils.isEmpty(results)) {
            return CustomizedPageConvertor.pageConvert(doctorPage, results);
        }

        // 查询医生信息
        List<Long> ucDoctorIds = doctorPage.getResult().stream().map(DoctorVO::getDoctorUserId).collect(Collectors.toList());
        Page<DoctorVO> doctorsByUcDoctorId = doctorDao.getDoctorsByUcDoctorId(ucDoctorIds, 1, doctorPage.getPageSize());
        Map<Long, DoctorVO> doctorVOInfoMap = doctorsByUcDoctorId.getResult().stream().collect(Collectors.toMap(DoctorVO::getDoctorUserId, Function.identity(), (k1, k2) -> k1));

        // 相关医院集合 key：医院id；value：医院
        Set<Integer> hospitalIdSet = doctorsByUcDoctorId.getResult().stream().map(DoctorVO::getHospitalId).collect(Collectors.toSet());
        Map<Integer, Hospital> hospitalMap = this.hospitalDao.getHospitalMap(hospitalIdSet);

        String departmentIdSet = doctorsByUcDoctorId.getResult().stream().map(DoctorVO::getDepartmentId).map(String::valueOf).collect(Collectors.joining(","));
        List<Department> departmentList = this.departmentDao.getDepartmentList(departmentIdSet);
        Map<Integer, Department> departmentMap = departmentList.stream().collect(Collectors.toMap(Department::getId, Function.identity(), (k1, k2) -> k1));

        results.forEach(i -> {
            if (Objects.nonNull(doctorVOInfoMap.get(i.getDoctorUserId()))) {
                BeanUtils.copyProperties(doctorVOInfoMap.get(i.getDoctorUserId()), i);
            }
            if (Objects.nonNull(i.getHospitalId()) && Objects.nonNull(hospitalMap.get(i.getHospitalId()))) {
                i.setHospital(hospitalMap.get(i.getHospitalId()).getName());
            }
            if (Objects.nonNull(i.getDepartmentId()) && Objects.nonNull(departmentMap.get(i.getDepartmentId()))) {
                i.setDepartment(departmentMap.get(i.getDepartmentId()).getName());
            }
            if (StrUtil.isNotEmpty(i.getCommonConfigItem())) {
                DoctorCommonConfigItemDto doctorCommonConfigItemDto = com.alibaba.fastjson.JSON.parseObject(i.getCommonConfigItem(), DoctorCommonConfigItemDto.class);
                i.setHospitalDisplayType(Optional.ofNullable(doctorCommonConfigItemDto).map(DoctorCommonConfigItemDto::getHospitalDisplayType).orElse(null));
            }
            i.setAgencyName(AgencyTypeEnum.getDescriptionByValue(i.getAgencyId()));
            // 医生头像地址会重复，重新设置值
            i.setPhoto(i.getPhotoStr());
        });
        return CustomizedPageConvertor.pageConvert(doctorPage, results);
    }

    @Override
    public RecommendDoctorResponse getMenopauseDoctorList(QueryDoctorRequest param) {
        log.info("推荐医生列表获取入参key：{} projectCode:{}",param.getKey(),param.getProjectCode());
        Long ucPatientId = UserUtil.getUserId();
        RecommendDoctorResponse vo = new RecommendDoctorResponse();

        //展示导诊群入口
        Boolean showGuideGroupEntrance = patientDoctorMapper.getPatientBindDoctorCount(ucPatientId) == 0;
        vo.setShowGuideGroupEntrance(showGuideGroupEntrance);
        if (BooleanUtil.isTrue(showGuideGroupEntrance)) {
            PatientGroupChatIdDTO patientGroupChatIdDTO = imServicePlus.getPatientGroupChatIdByGroupType(ucPatientId, null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            vo.setGuideGroupId(ObjectUtil.isNotNull(patientGroupChatIdDTO) ? patientGroupChatIdDTO.getGuideConsultGroupId() : StrUtil.EMPTY);
        }
        param.setRecommendType(2);

        JSONObject root = com.alibaba.fastjson.JSON.parseObject(menopauseDoctorNew);
        // 没有 Code，就默认用 ACT_GNQ（或其它默认值）
        String code = StringUtils.isNotBlank(param.getProjectCode()) ? param.getProjectCode() : DEFAULT_CODE;
        JSONObject codeObject = root.getJSONObject(code);
        if (codeObject == null) {
            vo.setDoctorPage(new PageResult<>());
            return vo;
        }

        // 没有 key，就默认用 DEFAULT_KEY
        String key = StringUtils.isNotBlank(param.getKey()) ? param.getKey() : DEFAULT_KEY;
        String jsonArray = codeObject.getString(key);
        if (StringUtils.isBlank(jsonArray)) {
            jsonArray = codeObject.getString(DEFAULT_KEY);
        }
        List<MenopauseDoctorDTO> menopauseDoctorDTOS = JSONArray.parseArray(jsonArray, MenopauseDoctorDTO.class);

        if (CollUtil.isEmpty(menopauseDoctorDTOS)) {
            vo.setDoctorPage(new PageResult<>());
            return vo;
        }
        // 设置配置的医生id和医生团队id
        List<Long> doctorIds = menopauseDoctorDTOS.stream().filter(i -> AccountTypeEnum.DOCTOR.getValue().equals(i.getUserType())).map(MenopauseDoctorDTO::getUcUserId).collect(Collectors.toList());
        List<Long> doctorTeamIds = menopauseDoctorDTOS.stream().filter(i -> AccountTypeEnum.DOCTOR_TEAM.getValue().equals(i.getUserType())).map(MenopauseDoctorDTO::getUcUserId).collect(Collectors.toList());
        param.setUcDoctorIds(doctorIds);
        param.setDoctorTeamIds(doctorTeamIds);
        // 查询医生
        List<DoctorDetailVO> results = patientDoctorMapper.getMenopauseDoctorList(param);
        if (CollUtil.isEmpty(results)) {
            vo.setDoctorPage(new PageResult<>());
            return vo;
        }

        // 对结果排序
        List<DoctorDetailVO> doctorVOS = this.resultSorting(results, menopauseDoctorDTOS);
        if (CollUtil.isNotEmpty(doctorIds)) {
            setDoctorInfo(doctorIds, doctorVOS);
        }
        setDoctorTeamInfo(doctorVOS);

        List<DoctorDetailVO> collect = doctorVOS.stream().skip((long) (param.getPageNo() - 1) * param.getPageSize()).limit(param.getPageSize()).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            collect.forEach(r -> r.setProjectCode(code));
        }
        PageResult<DoctorDetailVO> result = new PageResult<>(collect, doctorVOS.size(), param.getPageSize(), param.getPageNo());
        vo.setDoctorPage(result);
        return vo;
    }

    @Override
    public RecommendDoctorResponse getScaleResultDoctorList(QueryDoctorRequest param) {
        //是否需要判断地区
        if (Objects.nonNull(param.getProjectCode()) && needCityFrom.contains(param.getProjectCode())) {
            ActivityRecordPageRequest request = new ActivityRecordPageRequest();
            request.setProjectCode(ActivityEnum.CLIMACTERIC.getCode());
            request.setUserType(AccountTypeEnum.PATIENT.getValue());
            request.setUcUserId(UserUtil.getUserId());
            Long cityIdFromScaleResult = userFeignClientPlus.getCityIdFromScaleResult(request);
            if (Objects.nonNull(cityIdFromScaleResult)) {
                param.setKey(String.valueOf(cityIdFromScaleResult));
            }
        }

        return this.getMenopauseDoctorList(param);
    }

    private List<DoctorDetailVO> resultSorting(List<DoctorDetailVO> results,List<MenopauseDoctorDTO> menopauseDoctorDTOS) {
        // 按照配置顺序进行排序
        Map<String, DoctorDetailVO> doctorMap = new HashMap<>();
        for (DoctorDetailVO doctorVO : results) {
            // 使用 doctorUserId 或 doctorTeamId 作为 key
            String idKey = String.valueOf(AccountTypeEnum.DOCTOR.getValue().equals(doctorVO.getType()) ? doctorVO.getDoctorUserId() : doctorVO.getDoctorTeamId());
            doctorMap.put(idKey, doctorVO);
        }

        List<DoctorDetailVO> doctorVOS = new ArrayList<>();
        for (MenopauseDoctorDTO doctorTeam : menopauseDoctorDTOS) {
            String idKey = String.valueOf(doctorTeam.getUcUserId());
            // 优先使用 doctorUserId 进行匹配，若没有，则使用 doctorTeamId
            DoctorDetailVO matchedDoctor = doctorMap.get(idKey);
            if (matchedDoctor != null && Objects.equals(doctorTeam.getUserType(), matchedDoctor.getType())) {
                doctorVOS.add(matchedDoctor);
            }
        }
        return doctorVOS;
    }

    private void setDoctorTeamInfo(List<DoctorDetailVO> doctorVOS) {
        List<Long> ucDoctorIds = doctorVOS.stream()
                .filter(i -> AccountTypeEnum.DOCTOR_TEAM.getValue().equals(i.getType()))
                .map(DoctorDetailVO::getDoctorUserId)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(ucDoctorIds)){
            return;
        }
        List<com.drstrong.health.user.vo.doctor.DoctorVO> vos = doctorFeignClientPlus.selectByUcUserIdsPost(ucDoctorIds);
        Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorVOInfoMap = vos.stream().collect(Collectors.toMap(com.drstrong.health.user.vo.doctor.DoctorVO::getUcUserId, Function.identity(), (k1, k2) -> k1));
        doctorVOS.forEach(i -> {
            if (AccountTypeEnum.DOCTOR_TEAM.getValue().equals(i.getType())){
                com.drstrong.health.user.vo.doctor.DoctorVO doctorVO = doctorVOInfoMap.get(i.getDoctorUserId());
                if (Objects.nonNull(doctorVO)) {
                    i.setDoctorId(doctorVO.getId());
                    i.setDoctorUserId(doctorVO.getUcUserId());
                    i.setAgencyId(doctorVO.getAgencyId());
                }
            }
        });
    }

    private void setDoctorInfo(List<Long> ucDoctorIds, List<DoctorDetailVO> results) {
        Page<DoctorVO> doctorsByUcDoctorId = doctorDao.getDoctorsByUcDoctorId(ucDoctorIds, 1, ucDoctorIds.size());
        Map<Long, DoctorVO> doctorVOInfoMap = doctorsByUcDoctorId.getResult().stream().collect(Collectors.toMap(DoctorVO::getDoctorUserId, Function.identity(), (k1, k2) -> k1));

        // 相关医院集合 key：医院id；value：医院
        Set<Integer> hospitalIdSet = doctorsByUcDoctorId.getResult().stream().map(DoctorVO::getHospitalId).collect(Collectors.toSet());
        Map<Integer, Hospital> hospitalMap = this.hospitalDao.getHospitalMap(hospitalIdSet);

        String departmentIdSet = doctorsByUcDoctorId.getResult().stream().map(DoctorVO::getDepartmentId).map(String::valueOf).collect(Collectors.joining(","));
        List<Department> departmentList = this.departmentDao.getDepartmentList(departmentIdSet);
        Map<Integer, Department> departmentMap = departmentList.stream().collect(Collectors.toMap(Department::getId, Function.identity(), (k1, k2) -> k1));

        results.forEach(i -> {
            if (AccountTypeEnum.DOCTOR.getValue().equals(i.getType())){
                if (Objects.nonNull(doctorVOInfoMap.get(i.getDoctorUserId()))) {
                    BeanUtils.copyProperties(doctorVOInfoMap.get(i.getDoctorUserId()), i);
                }
                if (Objects.nonNull(i.getHospitalId()) && Objects.nonNull(hospitalMap.get(i.getHospitalId()))) {
                    i.setHospital(hospitalMap.get(i.getHospitalId()).getName());
                }
                if (Objects.nonNull(i.getDepartmentId()) && Objects.nonNull(departmentMap.get(i.getDepartmentId()))) {
                    i.setDepartment(departmentMap.get(i.getDepartmentId()).getName());
                }
                i.setType(AccountTypeEnum.DOCTOR.getValue());
                i.setPhoto(ImgUtil.getDoctorPhoto(i.getPhotoStr()));
            }
        });
    }

    @Override
    public RecommendDoctorVO getRecommendDoctorList(QueryDoctorParam param) {

        Long ucPatientId = UserUtil.getUserId();
        RecommendDoctorVO vo = new RecommendDoctorVO();

        //展示导诊群入口
        Boolean showGuideGroupEntrance = patientDoctorMapper.getPatientBindDoctorCount(ucPatientId) == 0;
        vo.setShowGuideGroupEntrance(showGuideGroupEntrance);
        if (BooleanUtil.isTrue(showGuideGroupEntrance)) {
            PatientGroupChatIdDTO patientGroupChatIdDTO = imServicePlus.getPatientGroupChatIdByGroupType(ucPatientId, null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            vo.setGuideGroupId(ObjectUtil.isNotNull(patientGroupChatIdDTO) ? patientGroupChatIdDTO.getGuideConsultGroupId() : StrUtil.EMPTY);
        }
        param.setRecommendType(2);

        //配置的推荐医生
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DoctorVO> recommendDoctorPage = patientDoctorMapper.getRecommendDoctor(param, new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(param.getPage(), param.getNum()));
        List<DoctorVO> results = recommendDoctorPage.getRecords();
        if (CollUtil.isEmpty(results)) {
            vo.setDoctorPage(new PageVO<>());
            return vo;
        }

        //获取医生信息
        this.getDoctorDetailInfo(ucPatientId, results, null);
        List<Long> ucDoctorIds = results.stream().map(DoctorVO::getDoctorUserId).collect(Collectors.toList());
        List<Integer> hospitalIds = results.stream().map(DoctorVO::getHospitalId).collect(Collectors.toList());
        Map<Integer, List<CureServicePackVO>> data;
        if (!CollectionUtils.isEmpty(hospitalIds)) {
            List<Integer> serviceOnHospital = patientDoctorMapper.getServiceOnHospital(hospitalIds);
            log.info("get hospitalIds, before:{}, after:{}", hospitalIds, serviceOnHospital);
            if (!CollectionUtils.isEmpty(serviceOnHospital)) {
                data = cureFeignClient.checkServiceOnBatch(serviceOnHospital, ucPatientId).getData();
            } else {
                data = MapUtil.newHashMap();
            }
        } else {
            data = MapUtil.newHashMap();
        }

        //医患关系map
        Map<Long, Boolean> releationMap = Optional.of(ucDoctorIds).filter(CollectionUtils::isNotEmpty)
                .map(ids -> patientDao.existPersonalByDoctorIds(ucPatientId, ids)).orElse(Collections.emptyMap());

        //获取医生群组id
        List<BatchGroupIdsDTO> paramList = new ArrayList();
        results.forEach(doctorVO -> {
            BatchGroupIdsDTO batchGroupIdsDTO = new BatchGroupIdsDTO();
            batchGroupIdsDTO.setUcPatientId(ucPatientId);
            batchGroupIdsDTO.setUcDoctorId(doctorVO.getDoctorUserId());
            paramList.add(batchGroupIdsDTO);
        });
        log.info("调用im获取医生群组id：{}", paramList);
        CommonResponse<List<GroupIdsVO>> response = imServiceApi.batchGetGroupIds(paramList);
        log.info("调用im获取医生群组id code：{}, msg:{}", response.getCode(), response.getMsg());
        List<GroupIdsVO> groupIdsVOS = response.getData();
        if (!CollectionUtils.isEmpty(groupIdsVOS)) {
            Map<Long, GroupIdsVO> collect = groupIdsVOS.stream().collect(Collectors.toMap(GroupIdsVO::getUcDoctorId, Function.identity()));
            results.forEach(doctorVO -> {
                GroupIdsVO groupIdsVO = collect.get(doctorVO.getDoctorUserId());
                if (groupIdsVO != null) {
                    doctorVO.setGroupId(groupIdsVO.getGroupId());
                }
            });
        }

        //从问诊服务获取问诊状态和问诊诊费
        CommonResponse<List<PatientDoctorConsultInfoVO>> result = cureFeignClient.getConsultInfoByDoctorAndPatient(ucPatientId, ucDoctorIds);
        List<PatientDoctorConsultInfoVO> resultData = result.getData();
        Map<Long, PatientDoctorConsultInfoVO> map = Optional.ofNullable(resultData).orElse(new ArrayList<>())
                .stream().collect(Collectors.toMap(PatientDoctorConsultInfoVO::getDoctorId, Function.identity()));

        List<DoctorVO> finalResult = results.stream().map(doctorVO -> {
            doctorVO.setCureServicePackVOS(data.get(doctorVO.getHospitalId()));
            doctorVO.setAttended(releationMap.get(doctorVO.getDoctorUserId()));
            PatientDoctorConsultInfoVO patientDoctorConsultInfoVO = map.get(doctorVO.getDoctorUserId());
            if (patientDoctorConsultInfoVO != null) {
                doctorVO.setConsultStatus(patientDoctorConsultInfoVO.getConsulting() ? DoctorVO.FREE_CONSULT : DoctorVO.NO_CONSULT);
                doctorVO.setConsultCost(patientDoctorConsultInfoVO.getCharge());
            }
            return doctorVO;
        }).collect(Collectors.toList());

        //远程校验是否合作医院及 开启预约挂号开关
        List<HospitalIdInfoRequest> hospitalIdInfoRequests = finalResult.stream()
                .filter(doctorVO -> doctorVO.getDepartmentId() != null && doctorVO.getHospitalId() != null)
                .map(doctorVO -> {
                    HospitalIdInfoRequest request = new HospitalIdInfoRequest();
                    request.setHospitalId(Long.valueOf(doctorVO.getHospitalId()));
                    request.setDepartmentId(Long.valueOf(doctorVO.getDepartmentId()));
                    return request;
                }).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(hospitalIdInfoRequests)) {
            Result<List<CheckStartReserveBO>> listResult = cooperationHospitalRemoteApi.listCheckStartReserve(hospitalIdInfoRequests);
            checkCooper(listResult, finalResult);
        }

        vo.setDoctorPage(PageVO.newBuilder()
                .totalCount((int) recommendDoctorPage.getTotal())
                .pageSize((int) recommendDoctorPage.getSize())
                .pageNo((int) recommendDoctorPage.getCurrent())
                .result(finalResult).build());
        return vo;
    }

    public String generateQrcode(String url) {
        try {
            QrConfig qrConfig = QrConfig.create();
            qrConfig.setBackColor(Color.white);
            qrConfig.setForeColor(Color.BLACK);
            return QrCodeUtil.generateAsBase64(url, qrConfig, "png");
        } catch (Exception e) {
            log.error("团队二维码解析异常，e:{},url:{}", e, url);
        }
        return StringUtils.EMPTY;
    }
}