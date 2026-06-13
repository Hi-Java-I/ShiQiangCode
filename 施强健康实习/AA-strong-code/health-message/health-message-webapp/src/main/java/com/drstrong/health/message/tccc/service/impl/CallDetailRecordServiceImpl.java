package com.drstrong.health.message.tccc.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.*;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.cure.PhoneConsultCallBackDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.CallAiChatSummaryCreateMqMsg;
import com.drstrong.health.common.mq.CallRecordMqMsg;
import com.drstrong.health.common.mq.CommonInvalidEventMqMsg;
import com.drstrong.health.common.response.patient.PrePatientResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.ChatSummaryInfoVO;
import com.drstrong.health.message.constants.CopywriterConstant;
import com.drstrong.health.message.fegin.IAssistantFeignClient;
import com.drstrong.health.message.fegin.IUserFeignClient;
import com.drstrong.health.message.fegin.IWorkOrderCenterClient;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.model.request.LatestCallersRequest;
import com.drstrong.health.message.model.request.TcccInspectionRequest;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.model.response.StatusVO;
import com.drstrong.health.message.mq.enums.SystemAlarmTypeEnum;
import com.drstrong.health.message.remote.CureConsultFeignPlus;
import com.drstrong.health.message.remote.PrePatientFeignPlus;
import com.drstrong.health.message.remote.UserRemotePlus;
import com.drstrong.health.message.service.ISendService;
import com.drstrong.health.message.service.handle.MqMessageHandler;
import com.drstrong.health.message.tccc.client.ITcccClient;
import com.drstrong.health.message.tccc.config.TencentCloudProperties;
import com.drstrong.health.message.tccc.constant.Constants;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.entity.CallDetailRecordAudio;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.enums.BusinessTypeEnum;
import com.drstrong.health.message.tccc.enums.CdrEndStatusEnum;
import com.drstrong.health.message.tccc.mapper.CallDetailRecordMapper;
import com.drstrong.health.message.tccc.request.*;
import com.drstrong.health.message.tccc.response.*;
import com.drstrong.health.message.tccc.service.ICallDetailRecordAudioService;
import com.drstrong.health.message.tccc.service.ICallDetailRecordService;
import com.drstrong.health.message.tccc.service.ILogService;
import com.drstrong.health.message.tccc.service.ITcccSeatService;
import com.drstrong.health.message.tccc.service.strategy.AccountFactory;
import com.drstrong.health.message.tccc.util.SkillGroupUtil;
import com.drstrong.health.message.tccc.util.TcccUtil;
import com.drstrong.health.message.util.DateUtils;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.sleuth.utils.TraceUtil;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.mq.ThirdPartyMappingMqMsg;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <p>
 * 通话记录 服务实现类
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
@Service
@Slf4j
public class CallDetailRecordServiceImpl extends ServiceImpl<CallDetailRecordMapper, CallDetailRecord> implements ICallDetailRecordService {

    @Resource(name = "constructionAlarmEnterpriseWechatSendServiceImpl")
    private ISendService constructionAlarmEnterpriseWechatSendServiceImpl;

    @Autowired
    private CallDetailRecordMapper callDetailRecordMapper;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private AccountFactory accountFactory;

    @Autowired
    private TencentCloudProperties tencentCloudProperties;

    @Autowired
    private ILogService logService;

    @Autowired
    private ITcccClient tcccClient;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private ITcccSeatService tcccSeatService;

    @Autowired
    private UserRemotePlus userRemotePlus;

    @Autowired
    private IAssistantFeignClient assistantFeignClient;

    @Value("${rocketmq.third.party.mapping.topic}")
    private String thirdPartyMappingTopic;

    @Resource
    private SkillGroupUtil skillGroupUtil;

    @Value("${doctor.assistant.send.event.topic:topId_work_order_event}")
    private String doctorAssistantTopic;

    @Value("${common.invalid.event.tag:tagId_common_invalid_even}")
    private String commonInvalidEventTag;

    @Value("${message.send.call.ai.chat.summary.topic:topId_call_ai_summery}")
    private String callAiChatSummaryTopic;

    @Value("${message.send.call.ai.chat.summary.delay.times:10}")
    private Integer callAiChatSummaryDelayTimes;

    @Autowired
    RedisTemplate<String, String> redisTemplate;

    @Resource
    private IUserFeignClient iUserFeignClient;

    @Resource
    private IWorkOrderCenterClient iWorkOrderCenterClient;

    @Autowired
    private RedisUtils redisUtils;

    @Resource
    private ICallDetailRecordAudioService recordAudioService;

    @Value("${message.call.record.topic}")
    private String callRecordTopic;

    @Value("${message.call.record.tag}")
    private String callRecordTag;

    @Resource
    private CureConsultFeignPlus cureConsultFeignPlus;

    @Resource
    private ImServiceApi imServiceApi;
    
    @Resource
    private PrePatientFeignPlus prePatientFeignPlus;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveOrUpdateCallDetailRecord(CallDetailRecord callDetailRecord) {
        boolean saveOrUpdate = this.saveOrUpdate(callDetailRecord);

        //服务日志记录
        try {
            CallDetailRecord callRecord = this.baseMapper.selectById(callDetailRecord.getId());
            logService.pushCallRecordLog(callRecord);
            sendCommonInvalidEvent(callRecord);
            sendCallRecordMQ(callRecord);

            if (BusinessTypeEnum.PHONE_CONSULTATION.getValue().equals(callRecord.getBusinessType())
                    && StrUtil.isNotEmpty(callRecord.getBusinessInfo())
                    && CollUtil.isNotEmpty(JSON.parseArray(callRecord.getBusinessInfo()))) {
                List<Long> cureConsultId = JSON.parseArray(callRecord.getBusinessInfo(), Long.class);
                cureConsultFeignPlus.phoneConsultCallback(new PhoneConsultCallBackDTO()
                        .setCureConsultId(cureConsultId.get(0))
                        .setCdrId(callRecord.getId())
                        .setCallDuration(callRecord.getTcccDuration()));
            }
        } catch (Exception e) {
            log.info("保存或更新通话日志失败：{}", callDetailRecord, e);
        }
        return saveOrUpdate;
    }

    @Override
    public void sendAiChatSummaryForCall(CallAiChatSummaryCreateMqMsg msg) {
        log.info("生成通话小结mq发放：{}", msg);
        if (Objects.isNull(msg.getPrePatientId()) && Objects.isNull(msg.getUcPatientId())) {
            log.info("非患者不生成生成通话小结:{}", msg);
            return;
        }
        Long userId = UserUtil.getUserId();
        msg.setBelongUserId(userId);
        mqMessageHandler.sendSelfDefineDelayMsg(callAiChatSummaryTopic, null, callAiChatSummaryDelayTimes, msg);
    }

    @Override
    public Map<String, Date> getLastActiveTime(List<Long> patientIds) {
        List<CallDetailRecord> callDetailRecords = callDetailRecordMapper.getLastActiveTime(patientIds);
        return callDetailRecords.stream().collect(Collectors.toMap(item -> item.getCalleeId() + "@" + item.getCalleeType(), CallDetailRecord::getCreatedAt,  (x, y) -> x));
    }

    private void sendCallRecordMQ(CallDetailRecord callDetailRecord) {
        if (!CdrEndStatusEnum.OK.getCode().equals(callDetailRecord.getTcccEndStatus())) {
            return;
        }
        CallRecordMqMsg callRecordMqMsg = CallRecordMqMsg.builder()
                .cdrId(callDetailRecord.getId())
                .callerType(callDetailRecord.getCallerType())
                .callerUcUserId(callDetailRecord.getCallerUcUserId())
                .calleeType(callDetailRecord.getCalleeType())
                .calleeUcUserId(callDetailRecord.getCalleeUcUserId())
                .duration(callDetailRecord.getTcccDuration())
                .businessType(callDetailRecord.getBusinessType())
                .businessInfo(callDetailRecord.getBusinessInfo())
                .build();
        mqMessageHandler.sendMsgR(callRecordTopic, callRecordTag, callRecordMqMsg);
        log.info("send callRecordMQ success,callRecordMqMsg:{}", JSON.toJSONString(callRecordMqMsg));
    }

    /**
     * 公共失效事件
     */
    public void sendCommonInvalidEvent(CallDetailRecord callDetailRecord) {
        try {
            log.info("公共失效事件 :{}", JSONObject.toJSONString(callDetailRecord));
            if (callDetailRecord == null ||
                    !AccountTypeEnum.PATIENT.getValue().equals(callDetailRecord.getCalleeType()) ||
                    callDetailRecord.getCalleeUcUserId() == null ||
                    !CdrEndStatusEnum.OK.getCode().equals(callDetailRecord.getTcccEndStatus())
                    || !AccountTypeEnum.ASSISTANT.getValue().equals(callDetailRecord.getCallerType())
            ) {
                return;
            }
            String key = RedisKeyGenerator.genTcccommonWorkOrderPool(callDetailRecord.getCalleeUcUserId());
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                if (doSendCommonInvalidEvent(callDetailRecord.getCalleeUcUserId())) {
                    redisTemplate.delete(key);
                }
            } else {
                // TODO 后期去掉次日志优化性能
                log.info("缓存不存在公共失效事件工单,callDetailRecord:{}", callDetailRecord);
            }
        } catch (Exception e) {
            log.error("公共失效事件 发送失败 e:{}", e.getMessage());
        }
    }

    /**
     * 公共失效事件
     */
    public Boolean doSendCommonInvalidEvent(Long ucPatientId) {
        log.info("BD电话，公共失效事件,ucPatientId:{}", ucPatientId);
        CommonInvalidEventMqMsg reminderInvalidEventMqMsg = CommonInvalidEventMqMsg.builder()
                .ucPatientId(ucPatientId)
                .invalidType(CommonInvalidEventMqMsg.INVALID_TYPE_TCCC)
                .build();
        return mqMessageHandler.sendMsgR(doctorAssistantTopic, commonInvalidEventTag, reminderInvalidEventMqMsg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<CdrSaveVO> saveBeforeCall(CdrSaveRequest cdrSaveRequest) {
        // 构建cdr实体
        CallDetailRecord callDetailRecord = buildCallDetailRecordWithCdrSaveRequest(cdrSaveRequest);
        // 取出构建CallDetailRecord时，查询到的患者手机号
        String userPhone = callDetailRecord.getTcccCallee();

        // 保存cdr
        callDetailRecord.setTcccCallee("");
        this.save(callDetailRecord);

        //获取技能组id
        String skillGroupId = skillGroupUtil.getSkillGroupIdByCallerTypeAndCalleeType(callDetailRecord.getCallerType(), callDetailRecord.getCalleeType());

        // 组装path，返回客户端需要的结果
        CdrSaveVO cdrSaveVO = getCdrSaveVO(callDetailRecord.getId(), userPhone, callDetailRecord.getCalleeName(), callDetailRecord.getCallerErpId(), skillGroupId);

        // 发送mq处理蓝绿发布回调问题
        mqMessageHandler.sendMsg(thirdPartyMappingTopic, null, getThirdPartyMappingMqMsg(callDetailRecord.getId()));

        return Result.success(cdrSaveVO);
    }


    @Override
    public Result<SkillGroupVO> recordSaveBeforeCall(CallRecordSaveRequest callRecordSaveRequest) {
        CallDetailRecord callDetailRecord = new CallDetailRecord();

        // 构建主叫方信息
        buildCdrCallerInfo(callDetailRecord);

        if (Objects.nonNull(callRecordSaveRequest.getCalleeType()) && callRecordSaveRequest.getCalleeType() == 0) {
            //处理未知号码逻辑 号码已统一
            callRecordSaveRequest.setCalleeType(1);
        }

        // 构建被叫方信息
        UserDTO userDTO = buildCdrCalleeInfo(callDetailRecord, callRecordSaveRequest.getCalleeUcUserId(), callRecordSaveRequest.getCalleeType(), callRecordSaveRequest.getPhone());

        // 构建医生信息
        if (callRecordSaveRequest.getDoctorId() != null && callRecordSaveRequest.getDoctorId() > 0) {
            buildCdrDoctorInfo(callDetailRecord, callRecordSaveRequest.getDoctorId());
        }

        // 保存工单信息
        callDetailRecord.setBusinessType(Objects.equals(callRecordSaveRequest.getBusinessType(), BusinessTypeEnum.NOT.getValue()) ? BusinessTypeEnum.NOT.getValue()
                : Objects.equals(callRecordSaveRequest.getBusinessType(), BusinessTypeEnum.PHONE_CONSULTATION.getValue()) ? BusinessTypeEnum.PHONE_CONSULTATION.getValue()
                : BusinessTypeEnum.WORK_ORDER.getValue());
        callDetailRecord.setBusinessInfo(JSONUtil.toJsonStr(callRecordSaveRequest.getWorkOrderIds()));
        this.save(callDetailRecord);

        //获取对应技能组ID
        String skillGroupId = skillGroupUtil.getSkillGroupIdByCallerTypeAndCalleeType(UserUtil.getRole(),AccountTypeEnum.PRE_PATIENT.getValue().equals(callRecordSaveRequest.getCalleeType()) ? AccountTypeEnum.PATIENT.getValue() : callRecordSaveRequest.getCalleeType());
        log.info("cdrId:{} , 主叫方:{} , 被叫方:{} , 技能组ID:{}", callDetailRecord.getId(), callDetailRecord.getCallerName(), callDetailRecord.getCalleeName(), skillGroupId);

        // 发送mq处理蓝绿发布回调问题
        mqMessageHandler.sendMsg(thirdPartyMappingTopic, null, getThirdPartyMappingMqMsg(callDetailRecord.getId()));

        return Result.success(new SkillGroupVO(skillGroupId, userDTO.getPhone(), callDetailRecord.getId(), userDTO.getHeadUrl()));
    }


    @Override
    public Result<PageResult<CdrVO>> pageCdr(CdrQueryRequest cdrQueryRequest) {
        Integer pageNo = cdrQueryRequest.getPageNo();
        Integer pageSize = cdrQueryRequest.getPageSize();
        handleTimeParams(cdrQueryRequest);
        IPage<CdrVO> cdrVOIPage = callDetailRecordMapper.pageCdr(new Page<>(pageNo, pageSize), cdrQueryRequest);
        List<CdrVO> records = cdrVOIPage.getRecords();
        records.forEach(cdrVO -> cdrVO.setEndStatusDesc(CdrEndStatusEnum.getDescByCode(cdrVO.getEndStatus())));
        return Result.success(new PageResult<>(records, (int) cdrVOIPage.getTotal(), pageSize, pageNo));
    }

    @Override
    public Result pageQueryCdr(CallRecordQueryRequest callRecordQueryRequest, String userIds) {
        Integer pageNo = callRecordQueryRequest.getPageNo();
        Integer pageSize = callRecordQueryRequest.getPageSize();
        handleTime(callRecordQueryRequest);

        if (Objects.nonNull(callRecordQueryRequest.getUcPatientId())){
            PatientVO patientVO = userRemotePlus.selectPatientByUcUserId(callRecordQueryRequest.getUcPatientId());
            if (Objects.nonNull(patientVO)&&Objects.nonNull(patientVO.getPhone())){
                callRecordQueryRequest.setPhone(patientVO.getPhone());
            }
        }

        if (Objects.nonNull(callRecordQueryRequest.getPrePatientId())){
            PrePatientResponse prePatientById = prePatientFeignPlus.getPrePatientById(callRecordQueryRequest.getPrePatientId());
            if (Objects.nonNull(prePatientById)&&Objects.nonNull(prePatientById.getPhone())){
                callRecordQueryRequest.setPhone(prePatientById.getPhone());
            }
        }

        IPage<CdrQueryVO> cdrResponse = new Page<>();
        if (callRecordQueryRequest.getQueryType() == null) {
            //特殊权限账号 查询所有通话记录  1.3权限放开
            //Long ucUserId = StrUtil.isNotEmpty(userIds) && !userIds.contains(UserUtil.getUserId().toString()) ? UserUtil.getUserId() : null;
            Long ucUserId=null;
            if (callRecordQueryRequest.getDoctorAssistantName() != null && callRecordQueryRequest.getDoctorAssistantName().size() == 1 && "-1".equals(callRecordQueryRequest.getDoctorAssistantName().get(0))) {
                callRecordQueryRequest.setDoctorAssistantName(this.queryUser(AccountTypeEnum.DOCTOR_ASSISTANT.getValue()));
            }

            if (callRecordQueryRequest.getAssistantName() != null && callRecordQueryRequest.getAssistantName().size() == 1 && "-1".equals(callRecordQueryRequest.getAssistantName().get(0))) {
                callRecordQueryRequest.setAssistantName(this.queryUser(AccountTypeEnum.ASSISTANT.getValue()));
            }
            log.info("pageQueryCdr 入参:{}", callRecordQueryRequest);
            cdrResponse = callDetailRecordMapper.pageQueryCdr(new Page<>(pageNo, pageSize), callRecordQueryRequest, ucUserId);

        } else {
            //查询已一对医患关系所产生的工单记录  //患者私聊工单   //查询复诊提醒工单
            boolean status =  dealCurrentWorkOrder(callRecordQueryRequest);
            if (!status){
                return Result.success(new PageResult());
            }
            //根据一对医患关系维度查询 以及 当前工单(健管) 维度查询
            //如果医生id不为空,需要查询医生绑定的bdId
            getDoctorBandingBd(callRecordQueryRequest);
            cdrResponse = callDetailRecordMapper.pageQuery(new Page<>(pageNo, pageSize), callRecordQueryRequest);
        }

        List<CdrQueryVO> records = cdrResponse.getRecords();

        //查询当前页工单信息
        if (CollectionUtil.isNotEmpty(records)){
            Map<Long, Integer> map =  queryWorkOrderBatch(records);
            //处理人姓名
            Map<Long, String> userMap =queryDealUser(records);
            //处理工单高亮以及工单类型赋值
            records.forEach(cdrVO->cdrVO.setRelatedTickets(this.dealCurrentWorkOrder(cdrVO,callRecordQueryRequest.getWorkOrderId(),map,userMap)));
        }
        records.forEach(cdrVO -> cdrVO.setEndStatusDesc(CdrEndStatusEnum.getDescByCode(cdrVO.getEndStatus())));

        buildReadWriteSummaryCheck(records);
        return Result.success(new PageResult<>(records, (int) cdrResponse.getTotal(), pageSize, pageNo));
    }

    private void buildReadWriteSummaryCheck(List<CdrQueryVO> records) {
        //是否有查询、编辑权限
        List<Long> callIdList = new ArrayList<>();
        for (CdrQueryVO vo : records) {
            if (Objects.equals(vo.getCalleeType(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                    && Objects.equals(vo.getEndStatus(), CdrEndStatusEnum.OK.getCode())) {
                callIdList.add(vo.getCdrId());
            }
        }
        if (CollectionUtils.isEmpty(callIdList)) {
            return;
        }

        CommonResponse<List<ChatSummaryInfoVO>> callChatAiSummaryByCallList = imServiceApi.getCallChatAiSummaryByCallList(callIdList);
        if (Objects.isNull(callChatAiSummaryByCallList) || CollectionUtils.isEmpty(callChatAiSummaryByCallList.getData())) {
            return;
        }
        Map<Long, ChatSummaryInfoVO> summaryMap = callChatAiSummaryByCallList.getData().stream().filter(item -> item.getCdrId() != null).collect(Collectors.toMap(ChatSummaryInfoVO::getCdrId, Function.identity(), (a, b) -> a));
        Long currentUserId = UserUtil.getUserId();
        for (CdrQueryVO vo : records) {
            ChatSummaryInfoVO summaryInfo = summaryMap.get(vo.getCdrId());
            if (summaryInfo == null) {
                continue;
            }
            log.info("构建可读可写信息：{}",summaryInfo);
            vo.setChatSummaryId(summaryInfo.getChatSummaryId());
            // 有小结+已完成 → 可读
            if (Objects.equals(summaryInfo.getTypeStatus(),YesNoEnum.YES.getValue())){
                vo.setReadSummaryCheck(1);
            }
            // 小结归属人是当前用户 → 可写
            if (Objects.equals(summaryInfo.getCallBelongUcUserId(), currentUserId)) {
                vo.setWriteSummaryCheck(1);
                vo.setReadSummaryCheck(1);
            }
        }
    }

    private boolean dealCurrentWorkOrder(CallRecordQueryRequest callRecordQueryRequest) {
        Long workOrderId = callRecordQueryRequest.getWorkOrderId();
        callRecordQueryRequest.setWorkOrderId(null);
        if (callRecordQueryRequest.getIsCurrentWorkOrder()&&Objects.nonNull(workOrderId)){
            //如果是当前工单 且包含当前工单
            WorkOrderInfoResp workOrder = iWorkOrderCenterClient.getById(workOrderId);
            if (Objects.nonNull(workOrder)){
                // 需要筛选时间段范围
                //进一步判断是否是待分配且首次处理时间是默认值的数据 直接返回空集合
                LocalDateTime dealTime = workOrder.getDealTime();
                LocalDateTime defaultTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
                if (Objects.equals(workOrder.getState(),1) && dealTime.isEqual(defaultTime)){
                    return false;
                }
                this.dealDateScope(callRecordQueryRequest,workOrder);
            }
            callRecordQueryRequest.setWorkOrderId(workOrderId);
        }
        return true;
    }

    private Map<Long, String> queryDealUser(List<CdrQueryVO> records) {
        List<Long> proIds = records.stream().map(CdrQueryVO::getProcessingBy).distinct().collect(Collectors.toList());
        Result<List<SimpleUcUserVO>> userResult = iUserFeignClient.getUcUserInfoByIds(proIds);
        Map<Long, String> userMap = new HashMap<>();
        if (Objects.equals(userResult.getCode(),"0")){
            List<SimpleUcUserVO> data = userResult.getData();
            userMap = data.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, SimpleUcUserVO::getRealName));
        }
        return userMap;
    }


    private void getDoctorBandingBd(CallRecordQueryRequest callRecordQueryRequest) {
        Long ucBdId = null;
        if (Objects.nonNull(callRecordQueryRequest.getUcDoctorId())){
            try {
                Result<List<BsUserInfoVO>> result = iUserFeignClient.selectBDByDoctorIds(Arrays.asList(callRecordQueryRequest.getUcDoctorId()));
                if (Objects.equals("0",result.getCode())&&CollectionUtil.isNotEmpty(result.getData())){
                    ucBdId = result.getData().get(0).getUcUserId();
                }
            }catch (Exception e){
                log.error("调用health-user#selectBDByDoctorIds接口异常 message={}",e.getMessage());
            }
        }
        callRecordQueryRequest.setUcBdId(ucBdId);
    }

    private Map<Long, Integer>  queryWorkOrderBatch(List<CdrQueryVO> records) {
        List<Long> allOrderIds = new ArrayList<>();
        records.stream().forEach(item->{
            if (StringUtils.isNotEmpty(item.getBusinessInfo())){
                List<Long> orderIds = JSON.parseArray(item.getBusinessInfo(), Long.class);
                allOrderIds.addAll(orderIds);
            }
        });
        List<Long> queryData = allOrderIds.stream().filter(Objects::nonNull).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(queryData)){
            log.info("虚拟电话查询工单列表,入参工单id集合为空集合 data={}",queryData);
            return null;
        }
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = iWorkOrderCenterClient.getByIds(queryData);
        if (CollectionUtil.isEmpty(workOrderInfoRespDtos)){
            log.info("虚拟电话查询工单列表调用工单接口查询结果为空 入参={}",queryData);
            return null;
        }
        return workOrderInfoRespDtos.stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, WorkOrderInfoRespDto::getBusinessType));
    }

    private void dealDateScope(CallRecordQueryRequest request, WorkOrderInfoResp workOrder){
        HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
        LocalDateTime dealTime=Objects.nonNull(healthExtraInfo.getFirstDealTime())?healthExtraInfo.getFirstDealTime():workOrder.getDealTime();
        Date startDate = DateUtils.parseLocalDateTimeToDate(dealTime);
        //查询全部 starttime和endtime 均为null所以以工单时间为准
        if (Objects.isNull(request.getStartQueryTime())|| request.getStartQueryTime().getTime()<startDate.getTime()){
            //页面传入开始时间比工单开始时间小 取工单时间
            request.setStartQueryTime(startDate);
        }
        if (Objects.equals(workOrder.getState(),200)){
            //工单完成
            Date completeDate = DateUtils.parseLocalDateTimeToDate(workOrder.getCompleteTime());
            if (Objects.isNull(request.getEndQueryTime())||request.getEndQueryTime().getTime()>completeDate.getTime()){
                //页面传入结束时间比工单开始时间大 取工单时间
                request.setEndQueryTime(completeDate);
            }
        }else {
            //未完成 取到当前时间
            request.setEndQueryTime(new Date());
        }

    }

    private List<CdrQueryVO.CurrentWorkOrder> dealCurrentWorkOrder (CdrQueryVO vo,Long workOrderId, Map<Long, Integer> map,Map<Long, String> userMap){
        List<Long> orderIds = vo.getWorkOrderIds();
        List<CdrQueryVO.CurrentWorkOrder> result = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(orderIds)){
            result  = orderIds.stream().map(item -> {
                CdrQueryVO.CurrentWorkOrder workOrder = new CdrQueryVO.CurrentWorkOrder();
                workOrder.setWorkOrderId(item);
                if (Objects.equals(item, workOrderId)) {
                    workOrder.setCurrentStatus(true);
                }
                if (Objects.nonNull(map)&&Objects.nonNull(map.get(item))){
                    workOrder.setBusinessType(map.get(item));
                }
                return workOrder;
            }).collect(Collectors.toList());
        }
        if (Objects.isNull(userMap)||Objects.isNull(userMap.get(vo.getProcessingBy()))){
            vo.setProcessingName("--");
        }else {
            vo.setProcessingName("健管-"+userMap.get(vo.getProcessingBy()));
        }
        return result;
    }

    @Override
    public Result<List<CdrVO>> listCdr(CdrQueryRequest cdrQueryRequest) {
        //不分页
        Integer pageNo = -1;
        Integer pageSize = -1;
        handleTimeParams(cdrQueryRequest);
        IPage<CdrVO> cdrVOIPage = callDetailRecordMapper.pageCdr(new Page<>(pageNo, pageSize), cdrQueryRequest);
        List<CdrVO> records = cdrVOIPage.getRecords();
        records.forEach(cdrVO -> cdrVO.setEndStatusDesc(CdrEndStatusEnum.getDescByCode(cdrVO.getEndStatus())));
        return Result.success(records);
    }

    @Override
    public Result<TotalCallDurationVO> statisticsAssistantTotalCallDuration() {
        Long userId = UserUtil.getUserId();
        TotalCallDurationVO totalCallDurationVO = new TotalCallDurationVO();
        Date now = new Date();
        DateTime thisMonthBeginTime = DateUtil.beginOfMonth(now);
        totalCallDurationVO.setTotalSeconds(callDetailRecordMapper.statisticsCallerTotalCallDurationWithTime(userId, thisMonthBeginTime, now));
        return Result.success(totalCallDurationVO);
    }

    @Override
    public Result<PageResult<CdrGroupVO>> groupStatisticsAssistantByMonth(PageRequest pageRequest) {
        Long userId = UserUtil.getUserId();
        Integer pageNo = pageRequest.getPageNo();
        Integer pageSize = pageRequest.getPageSize();
        IPage<CdrVO> cdrVOIPage = callDetailRecordMapper.pageCallerCdr(new Page<>(pageNo, pageSize), userId);
        List<CdrVO> records = cdrVOIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Result.success(new PageResult<>(Lists.newArrayList(), (int) cdrVOIPage.getTotal(), pageSize, pageNo));
        }
        // 填充患者头像信和结束状态描述
        fillPatientHeadUrlInfoAndEndStatusDesc(records);
        // 按日期分组
        Map<String, List<CdrVO>> yearMonthCdrMap = records.stream()
                .collect(Collectors.groupingBy(cdrVO -> DateUtil.format(cdrVO.getStartTime(), "yyyy年MM月")));
        List<CdrGroupVO> cdrGroupVOList = yearMonthCdrMap.keySet().stream()
                .map(yearMonthStr -> {
                    CdrGroupVO cdrGroupVO = new CdrGroupVO();
                    cdrGroupVO.setDateString(yearMonthStr);
                    cdrGroupVO.setCdrList(yearMonthCdrMap.get(yearMonthStr));
                    cdrGroupVO.setTotalSeconds(getThisMonthCallDuration(yearMonthStr));
                    return cdrGroupVO;
                }).sorted(Comparator.comparing(CdrGroupVO::getDateString).reversed()).collect(Collectors.toList());
        return Result.success(new PageResult<>(cdrGroupVOList, (int) cdrVOIPage.getTotal(), pageSize, pageNo));
    }

    /**
     * 获取指定月份通话时长
     *
     * @param yearMonthStr 年月str
     * @return {@link Long}
     */
    public Long getThisMonthCallDuration(String yearMonthStr) {
        DateTime date = DateUtil.parse(yearMonthStr + "01日");
        // 获取指定月的第一天
        DateTime yearMonthStartTime = DateUtil.beginOfMonth(date);
        // 获取指定月的最后一天
        DateTime yearMonthEndTime = DateUtil.endOfMonth(date);
        return callDetailRecordMapper.statisticsCallerTotalCallDurationWithTime(UserUtil.getUserId(), yearMonthStartTime, yearMonthEndTime);
    }

    private ThirdPartyMappingMqMsg getThirdPartyMappingMqMsg(Long cdrId) {
        ThirdPartyMappingMqMsg msg = new ThirdPartyMappingMqMsg();
        msg.setBusinessId(cdrId.toString());
        msg.setCallbackType(RouteConstant.CALLBACK_TYPE_TCCC_CDR);
        msg.setEnv(TraceUtil.getCurrentEnv());
        msg.setTargetEnv(TraceUtil.getTargetEnv());
        return msg;
    }

    private void fillPatientHeadUrlInfoAndEndStatusDesc(List<CdrVO> records) {
        List<Long> patientIds = records.stream().map(CdrVO::getCalleeId).collect(Collectors.toList());
        Result<List<PatientVO>> listResult = patientFacade.selectByPatientIds(patientIds);
        if (listResult == null || !listResult.isSuccess()) {
            return;
        }
        List<PatientVO> patientVOS = listResult.getData();
        if (CollectionUtils.isEmpty(patientVOS)) {
            return;
        }
        Map<Long, String> patientHeadUrlMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getId, PatientVO::getHeadUrl, (v1, v2) -> v1));
        records.forEach(cdrVO -> {
            cdrVO.setCalleeUrl(patientHeadUrlMap.get(cdrVO.getCalleeId()));
            cdrVO.setEndStatusDesc(CdrEndStatusEnum.getDescByCode(cdrVO.getEndStatus()));
        });
    }

    private void handleTime(CallRecordQueryRequest request) {

        Date startTime = request.getStartQueryTime();
        Date endTime = request.getEndQueryTime();

        if (request.getStartQueryTime() != null) {
            request.setStartQueryTime(DateUtil.beginOfDay(startTime));
        }
        if (request.getEndQueryTime() != null) {
            request.setEndQueryTime(DateUtil.endOfDay(endTime));
        }

        Integer queryType = request.getQueryType();
        if (Objects.equals(1, queryType)) {
            // 近7天
            request.setStartQueryTime(DateUtil.offsetWeek(DateUtil.date(), -1));
            request.setEndQueryTime(DateUtil.date());
        }
        if (Objects.equals(2, queryType)) {
            // 近1月
            request.setStartQueryTime(DateUtil.offsetMonth(DateUtil.date(), -1));
            request.setEndQueryTime(DateUtil.date());
        }
    }

    private void handleTimeParams(CdrQueryRequest request) {
        String beginTimeSuffix = " 00:00:00";
        String endTimeSuffix = " 23:59:59";
        if (StringUtils.isNotEmpty(request.getStartQueryBeginTime())) {
            request.setStartQueryBeginTime(request.getStartQueryBeginTime() + beginTimeSuffix);
            request.setStartQueryEndTime(request.getStartQueryEndTime() + endTimeSuffix);
        }
        if (StringUtils.isNotEmpty(request.getEndQueryBeginTime())) {
            request.setEndQueryBeginTime(request.getEndQueryBeginTime() + beginTimeSuffix);
            request.setEndQueryEndTime(request.getEndQueryEndTime() + endTimeSuffix);
        }

        Integer queryType = request.getQueryType();
        if (Objects.equals(1, queryType)) {
            // 近7天
            Date now = new Date();
            DateTime beginDate = DateUtil.offset(now, DateField.DAY_OF_YEAR, -7);
            request.setStartQueryBeginTime(DateUtil.format(beginDate, DatePattern.NORM_DATETIME_PATTERN));
            request.setStartQueryEndTime(DateUtil.format(now, DatePattern.NORM_DATETIME_PATTERN));
        }
        if (Objects.equals(2, queryType)) {
            // 近1月
            Date now = new Date();
            DateTime beginDate = DateUtil.offset(now, DateField.DAY_OF_YEAR, -30);
            request.setStartQueryBeginTime(DateUtil.format(beginDate, DatePattern.NORM_DATETIME_PATTERN));
            request.setStartQueryEndTime(DateUtil.format(now, DatePattern.NORM_DATETIME_PATTERN));
        }
    }

    private CallDetailRecord buildCallDetailRecordWithCdrSaveRequest(CdrSaveRequest cdrSaveRequest) {
        CallDetailRecord callDetailRecord = new CallDetailRecord();

        // 构建主叫方信息，也就是销售bd
        buildCdrCallerInfo(callDetailRecord);

        if (StrUtil.isNotBlank(cdrSaveRequest.getPhone())) {
            String patientPhone = buildCdrCalleeInfoNoPatientId(callDetailRecord, cdrSaveRequest.getPhone());
            callDetailRecord.setTcccCallee(patientPhone);

            // 构建医生信息
            buildCdrDoctorInfo(callDetailRecord, cdrSaveRequest.getDoctorId());
        } else {
            if (cdrSaveRequest.getPatientId() != 0) {
                // 构建被叫方信息，也就是患者
                String patientPhone = buildCdrCalleeInfo(callDetailRecord, cdrSaveRequest.getPatientId());
                // 使用tcccCallee字段临时接收患者手机号，后续返回需要用到，不过保存前需要清除此字段信息
                callDetailRecord.setTcccCallee(patientPhone);

                // 构建医生信息
                buildCdrDoctorInfo(callDetailRecord, cdrSaveRequest.getDoctorId());
            } else {
                buildCdrCalleeDoctorInfo(callDetailRecord, cdrSaveRequest.getDoctorId());
            }
        }


        return callDetailRecord;
    }

    private void buildCdrDoctorInfo(CallDetailRecord callDetailRecord, Long doctorId) {
        callDetailRecord.setDoctorId(doctorId);

        Result<DoctorVO> doctorVOResult = doctorFacade.selectById(doctorId);
        if (doctorVOResult == null || !doctorVOResult.isSuccess()) {
            throw new BusinessException("获取医生信息失败");
        }
        DoctorVO doctorVO = doctorVOResult.getData();
        if (doctorVO == null) {
            throw new BusinessException("获取医生信息为空");
        }
        callDetailRecord.setUcDoctorId(doctorVO.getUcUserId());
        callDetailRecord.setDoctorName(doctorVO.getName());
    }

    private void buildCdrCalleeDoctorInfo(CallDetailRecord callDetailRecord, Long doctorId) {

        Result<DoctorVO> doctorVOResult = doctorFacade.selectById(doctorId);
        if (doctorVOResult == null || !doctorVOResult.isSuccess()) {
            throw new BusinessException("获取医生信息失败");
        }
        DoctorVO doctorVO = doctorVOResult.getData();
        if (doctorVO == null) {
            throw new BusinessException("获取医生信息为空");
        }

        callDetailRecord.setCalleeType(AccountTypeEnum.DOCTOR.getValue());
        callDetailRecord.setCalleeId(doctorVO.getId());

        callDetailRecord.setCalleeUcUserId(doctorVO.getUcUserId());
        // 医生无erpId
        callDetailRecord.setCalleeErpId("");
        callDetailRecord.setCalleeName(doctorVO.getName());

        callDetailRecord.setDoctorId(doctorId);

        callDetailRecord.setUcDoctorId(doctorVO.getUcUserId());
        callDetailRecord.setDoctorName(doctorVO.getName());
        callDetailRecord.setTcccCallee(doctorVO.getPhone());
    }

    private String buildCdrCalleeInfoNoPatientId(CallDetailRecord callDetailRecord,String phone) {
        callDetailRecord.setCalleeType(AccountTypeEnum.PATIENT.getValue());
        callDetailRecord.setCalleeId(0L);

        if (StringUtils.isEmpty(phone)) {
            throw new BusinessException("该患者未登记有效手机号，暂时无法拨打");
        }
        callDetailRecord.setCalleeUcUserId(0L);
        // 患者无erpId
        callDetailRecord.setCalleeErpId("");
        callDetailRecord.setCalleeName("");
        return phone;
    }

    private String buildCdrCalleeInfo(CallDetailRecord callDetailRecord, Long patientId) {
        callDetailRecord.setCalleeType(AccountTypeEnum.PATIENT.getValue());
        callDetailRecord.setCalleeId(patientId);

        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        if (patientVOResult == null || !patientVOResult.isSuccess()) {
            throw new BusinessException("获取患者信息失败");
        }
        PatientVO patientVO = patientVOResult.getData();
        if (patientVO == null) {
            throw new BusinessException("获取患者信息为空");
        }
        String phone = patientVO.getPhone();
        if (StringUtils.isEmpty(phone)) {
            throw new BusinessException("该患者未登记有效手机号，暂时无法拨打");
        }
        callDetailRecord.setCalleeUcUserId(patientVO.getUcUserId());
        // 患者无erpId
        callDetailRecord.setCalleeErpId("");
        callDetailRecord.setCalleeName(StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
        return phone;
    }

    private UserDTO buildCdrCalleeInfo(CallDetailRecord callDetailRecord, Long calleeUcUserId, Integer calleeType, String phone) {
        callDetailRecord.setCalleeType(calleeType);
        callDetailRecord.setCalleeUcUserId(calleeUcUserId);
        if (Objects.equals(calleeType, AccountTypeEnum.PATIENT.getValue()) ||  Objects.equals(calleeType, AccountTypeEnum.PRE_PATIENT.getValue())){
            //临时塞入前端传入号码
            callDetailRecord.setTcccCallee(phone);
        }

        return accountFactory.getUserStrategy(calleeType).buildCalleeUserInfo(calleeUcUserId, callDetailRecord);

    }

    private void buildCdrCallerInfo(CallDetailRecord callDetailRecord) {
        Long userId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        callDetailRecord.setCallerType(role);
        callDetailRecord.setCallerUcUserId(userId);

        accountFactory.getUserStrategy(role).buildCallerUserInfo(userId, callDetailRecord);

    }

    /**
     * 获取客户端唤起小程序的路径
     * 参考文档：https://cloud.tencent.com/document/product/679/72013
     *
     * @param cdrId        通话记录id：用于回调时更加cdrId更新数据
     * @param patientPhone 患者手机号：用于呼叫患者
     * @param patientName  患者姓名：拨打打电话时，可替代号码显示
     * @param erpId        销售bd的erpId：用于拼接email，也就是bd在tccc的账号信息
     * @return {@link CdrSaveVO}
     */
    private CdrSaveVO getCdrSaveVO(Long cdrId, String patientPhone, String patientName, String erpId, String skillGroupId) {
        CdrSaveVO cdrSaveVO = new CdrSaveVO();
        String email = TcccUtil.getEmailByUserRoleAndErpId(UserUtil.getRole(), erpId);
        // 登录腾讯云呼叫中心获取token
        String token = tcccClient.getSeatLoginToken(email);
        String path = String.format(Constants.CLIENT_OPEN_MINI_PROGRAM_PATH_FORMAT,
                tencentCloudProperties.getSdkAppId(), token, email, patientPhone, patientName, cdrId, skillGroupId);
        cdrSaveVO.setPath(path);
        return cdrSaveVO;
    }

    @Override
    public List<CdrVO> findListByUcCallerIdAndUcCalleeId(Long ucUserFirst, Long ucUserSecond, LocalDateTime timeFrom, LocalDateTime timeTO, Long chatTime) {
        return callDetailRecordMapper.findListByUcCallerIdAndUcCalleeId(ucUserFirst,ucUserSecond,timeFrom,timeTO,chatTime );
    }

    @Override
    public List<CdrVO> findListByUcCallerIdAndUcCalleeIdOneWay(TcccTimeRequest request) {
        return callDetailRecordMapper.findListByUcCallerIdAndUcCalleeIdOneWay(request);
    }

    @Override
    public CdrVO findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(Long ucUserFirst, Long ucUserSecond, Long chatTime) {
        return callDetailRecordMapper.findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(ucUserFirst, ucUserSecond, chatTime);
    }

    @Override
    public List<Long> getWorkOrderList(String phone) {
        Ensure.that(phone).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        //手机号处理 去掉头信息
        phone = phone.substring(4);
        //通过手机获取呼叫人信息
        Long userId = UserUtil.getUserId();
        LambdaQueryWrapper<CallDetailRecord> query = Wrappers.<CallDetailRecord>lambdaQuery()
                .eq(CallDetailRecord::getCallerUcUserId, userId)
                .eq(CallDetailRecord::getCallerType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                .eq(CallDetailRecord::getCalleeUcUserId, getUcUserIdByPhone(phone))
                .eq(CallDetailRecord::getDeleteFlag, YesNoEnum.NO.getValue())
                .orderByDesc(CallDetailRecord::getCreatedAt)
                .last("limit 1");
        CallDetailRecord callDetailRecord = callDetailRecordMapper.selectOne(query);

        return callDetailRecord == null ? new ArrayList<>() : JSONUtil.toList(callDetailRecord.getBusinessInfo(), Long.class);
    }

    @Override
    public List<SimpleCdrVO> getCdrList(Long ucPatientId, Long prePatientId, Long ucDoctorId, Long ucAssistantId) {
        List<CallDetailRecord> list = new ArrayList<>();
        List<CallDetailRecord> cdrList = callDetailRecordMapper.getCdrList(UserUtil.getUserId(), ucPatientId, prePatientId, ucDoctorId, ucAssistantId);

        List<CallDetailRecord> callDetailRecordList = cdrList.stream().filter(o -> AccountTypeEnum.isPatient(o.getCalleeType()) && AccountTypeEnum.isDoctorAssistant(o.getCallerType())).collect(Collectors.toList());

        if (CollectionUtil.isNotEmpty(callDetailRecordList)){
            list.add(callDetailRecordList.get(0));
        }

        list.addAll(cdrList);

        String format = "%s %s-%s拨出 %s-%s %s";

        return list.stream().map(o -> {
            String cdrInfo = String.format(format,
                    DateUtil.formatDateTime(o.getTcccStartTime()),
                    AccountTypeEnum.getByValue(o.getCallerType()).getDescription(),
                    o.getCallerName(),
                    AccountTypeEnum.getByValue(o.getCalleeType()).getDescription(),
                    o.getCalleeName(),
                    CdrEndStatusEnum.getDescByCode(o.getTcccEndStatus()));
            return new SimpleCdrVO(o.getId(), cdrInfo);
        }).collect(Collectors.toList());
    }

    @Override
    public CrdCallerVo getSummaryCdr(Long cdrId) {
        CrdCallerVo crdCallerVo = new CrdCallerVo();
        CallDetailRecord callDetailRecord = callDetailRecordMapper.selectById(cdrId);
        if (callDetailRecord == null) {
            return crdCallerVo;
        }
        String roleName = AccountTypeEnum.isAssistant(callDetailRecord.getCallerType()) ? AccountTypeEnum.DOCTOR_ASSISTANT.getDescription() : AccountTypeEnum.getByValue(callDetailRecord.getCallerType()).getDescription();
        crdCallerVo.setCallerName(roleName + "-" + callDetailRecord.getCallerName());
        crdCallerVo.setTcccStartTime(DateUtil.formatDateTime(callDetailRecord.getTcccStartTime()));
        return crdCallerVo;
    }

    @Override
    public List<String> queryUser(Integer accountType) {

        List<String> callerNameList = callDetailRecordMapper.selectNameByCallerType(accountType);

        List<String> calleeNameList = callDetailRecordMapper.selectNameByCalleeType(accountType);

        callerNameList.addAll(calleeNameList);
        return callerNameList.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public StatusVO processed(Integer cdrId) {
        String key = String.format(Constants.REGISTER_TCCC_REDIS_KEY, cdrId);
        if (!redisUtils.setIfAbsent(key, "1", 3)){
            return new StatusVO("40001","当前记录正在处理，请稍后再试");
        }
        Ensure.that(cdrId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        CallDetailRecord record = callDetailRecordMapper.selectById(cdrId);
        if (Objects.equals(record.getProcessingFlag(),1)){
            //该数据已处理 封装提示信息
            String msg = getTips(record);
            return new StatusVO("40001",msg);
        }
        callDetailRecordMapper.processedByPhone(record.getTcccCaller(),UserUtil.getUserId());
        return new StatusVO("200","success");
    }

    private String getTips(CallDetailRecord record) {
        Long dealBy = record.getProcessingBy();
        Result<List<SimpleUcUserVO>> remoteResult = iUserFeignClient.getUcUserInfoByIds(Arrays.asList(dealBy));
        if (Objects.equals(remoteResult.getCode(),"0")||CollectionUtil.isEmpty(remoteResult.getData())){
            log.error("调用用户中心iUserFeignClient#getUcUserInfoByIds失败 message={}",remoteResult.getMsg());
        }
        Map<Long, String> userMap = remoteResult.getData().stream().collect(Collectors.toMap(SimpleUcUserVO::getId, SimpleUcUserVO::getRealName));
        String callerType = AccountTypeEnum.getByValue(record.getCallerType()).getDescription();
        if (Objects.equals(callerType,AccountTypeEnum.DOCTOR_ASSISTANT.getDescription())){
            callerType="健管";
        }
        String msg = String.format(CopywriterConstant.BACK_CALL_MSG, userMap.get(dealBy),callerType, record.getCallerName());
        return msg;
    }

    @Override
    public Integer unProcessedCount(String userIds) {
        //工作台1.3权限放开
        return callDetailRecordMapper.unProcessedCount(UserUtil.getUserId());
    }

    @Override
    public CallerInfoVO getCalleeInfo(String phone) {
        CallDetailRecord callDetailRecord = baseMapper.selectOne(Wrappers.<CallDetailRecord>lambdaQuery()
                .eq(CallDetailRecord::getTcccCallee, phone)
                .eq(CallDetailRecord::getDeleteFlag, YesNoEnum.NO.getValue())
                .ne(CallDetailRecord::getCalleeType, AccountTypeEnum.PRE_PATIENT.getValue())
                .orderByDesc(CallDetailRecord::getCreatedAt)
                .last("limit 1"));
        return callDetailRecord!= null
                ? new CallerInfoVO(callDetailRecord.getCalleeId(), callDetailRecord.getCalleeUcUserId(),callDetailRecord.getCalleeType(), callDetailRecord.getCalleeName(), null)
                :  new CallerInfoVO(0L,0L,0, "未知来电", null) ;
    }

    private Long getUcUserIdByPhone(String phone) {
        //目前只有BD
        //优先查询坐席电话
        TcccSeat tcccSeat = tcccSeatService.getInfoByPhone(phone, AccountTypeEnum.ASSISTANT.getValue());
        if (tcccSeat == null) {
            BsUserInfoVO bsUserInfoVO = userRemotePlus.selectByPhone(phone);
            return bsUserInfoVO.getUcUserId();
        }
        return tcccSeat.getSeatUcUserId();
    }

    @Override
    public List<CdrExportVO> dataList(CdrDataExportRequest cdrDataExportRequest) {
        List<CdrExportVO> cdrExportVOS = new ArrayList<>();

        cdrDataExportRequest.setStartTime(cdrDataExportRequest.getStartTime() + " 00:00:00");
        cdrDataExportRequest.setEndTime(cdrDataExportRequest.getEndTime()+ " 23:59:59");

        if (AccountTypeEnum.isAssistant(cdrDataExportRequest.getAccountType())) {
            List<UserInfoVo> userInfoVos = assistantFeignClient.getAllStaffInfoByDptList(cdrDataExportRequest.getDptIds());
            List<String> erpIds = userInfoVos.stream().map(UserInfoVo::getStaffSn).collect(Collectors.toList());
            cdrExportVOS = callDetailRecordMapper.selectDataList(cdrDataExportRequest, erpIds);
            Map<String, UserInfoVo> UserInfoMap = userInfoVos.stream().collect(Collectors.toMap(UserInfoVo::getStaffSn, x -> x, (x, y) -> x));
            for (CdrExportVO cdrExportVO : cdrExportVOS) {
                UserInfoVo userInfoVo = UserInfoMap.get(cdrExportVO.getErpId());
                if (userInfoVo != null) {
                    cdrExportVO.setJobName(userInfoVo.getJobName());
                    cdrExportVO.setMajorAreaName(userInfoVo.getMajorAreaName());
                    cdrExportVO.setBranchOfficeName(userInfoVo.getBranchOfficeName());
                    cdrExportVO.setDptName(userInfoVo.getDptName());
                }
            }
        } else {
            cdrExportVOS = callDetailRecordMapper.selectDataList(cdrDataExportRequest, null);
            for (CdrExportVO cdrExportVO : cdrExportVOS) {
                cdrExportVO.setJobName(AccountTypeEnum.DOCTOR_ASSISTANT.getDescription());
            }
        }
        return cdrExportVOS;
    }

    @Override
    public Map<Long, List<CdrVO>> batchGetLatestCallerCdr(LatestCallersRequest request) {
        List<CdrVO> cdrVOList = callDetailRecordMapper.batchGetLatestCallerCdr(request);
        if (CollectionUtils.isEmpty(cdrVOList)) {
            return Collections.emptyMap();
        }

        // 开始分组
        Map<Long, List<CdrVO>> map = new HashMap<>();
        for (CdrVO cdrVO : cdrVOList) {
            // 主叫类型匹配
            if (request.getAccountType().equals(cdrVO.getCallerType()) && request.getUcUserIds().contains(cdrVO.getCallerUcUserId())) {
                map.computeIfAbsent(cdrVO.getCallerUcUserId(), k -> new ArrayList<>()).add(cdrVO);
                continue;
            }
            // 被呼叫类型匹配
            if (request.getAccountType().equals(cdrVO.getCalleeType()) && request.getUcUserIds().contains(cdrVO.getCalleeUcUserId())) {
                map.computeIfAbsent(cdrVO.getCalleeUcUserId(), k -> new ArrayList<>()).add(cdrVO);
            }
        }
        return map;
    }

    @Override
    public Result<Void> updateCdrMatters(CdrMattersSaveRequest cdrMattersSaveRequest) {
        Ensure.that(cdrMattersSaveRequest.getCdrId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        CallDetailRecord callDetailRecord = new CallDetailRecord();
        callDetailRecord.setId(cdrMattersSaveRequest.getCdrId());
        callDetailRecord.setServiceMatters(cdrMattersSaveRequest.getServiceMatters());
        callDetailRecord.setMattersRemark(cdrMattersSaveRequest.getMattersRemark());
        callDetailRecord.setServiceFlag(1);
        callDetailRecordMapper.updateById(callDetailRecord);
        return Result.success();
    }

    @Override
    public List<CallDetailRecordVO> findListByBusinessInfoAndUcUserId(TcccInspectionRequest request) {
        List<CallDetailRecordVO> callDetailRecordVOList = new ArrayList<>();
        if (Objects.isNull(request) ||
                (Objects.isNull(request.getBusinessId()) ||
                        Objects.isNull(request.getCallerType()) ||
                        Objects.isNull(request.getCalleeType()) ||
                        StrUtil.isEmpty(request.getCallerUcUserId()) ||
                        StrUtil.isEmpty(request.getCalleeUcUserId()) ||
                        Objects.isNull(request.getStartTime()) ||
                        Objects.isNull(request.getEndTime()))) {
            // 对所有参数做校验，必传，防止出现全表查询的问题
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        LambdaQueryWrapper<CallDetailRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Objects.nonNull(request.getCallerType()), CallDetailRecord::getCallerType, request.getCallerType());
        wrapper.eq(StrUtil.isNotBlank(request.getCallerUcUserId()), CallDetailRecord::getCallerUcUserId, request.getCallerUcUserId());
        wrapper.eq(Objects.nonNull(request.getCalleeType()), CallDetailRecord::getCalleeType, request.getCalleeType());
        wrapper.eq(StrUtil.isNotBlank(request.getCalleeUcUserId()), CallDetailRecord::getCalleeUcUserId, request.getCalleeUcUserId());
        wrapper.gt(Objects.nonNull(request.getStartTime()), CallDetailRecord::getTcccRingTime, request.getStartTime());
        wrapper.lt(Objects.nonNull(request.getEndTime()), CallDetailRecord::getTcccRingTime, request.getEndTime());
        wrapper.eq(CallDetailRecord::getServiceFlag, 0);
        List<CallDetailRecord> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return callDetailRecordVOList;
        }
        list.forEach(callDetailRecord -> {
            callDetailRecordVOList.add(BeanUtil.copyProperties(callDetailRecord, CallDetailRecordVO.class));
        });
        return callDetailRecordVOList;
    }


    /**
     * 根据 tccc_record_id 查询通话记录
     *
     * @param sessionId 腾讯云呼叫中心会话id
     * @return 通话记录实体
     */
    @Override
    public Result<CallDetailRecordVO> getBySessionId(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return Result.failed("sessionId 不能为空");
        }

        LambdaQueryWrapper<CallDetailRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CallDetailRecord::getTcccSessionId, sessionId)
                .eq(CallDetailRecord::getDeleteFlag, 0)
                .orderByDesc(CallDetailRecord::getCreatedAt)
                .last("limit 1");


        CallDetailRecord record = callDetailRecordMapper.selectOne(queryWrapper);
        if (record == null) {
            //明确 null 的类型
            return Result.success((CallDetailRecordVO) null);
        }
        return Result.success(BeanUtil.copyProperties(record,CallDetailRecordVO.class));
    }

    @Value("${check.bdAndPatient.call.start.time:2025-10-01 00:00:00}")
    private String checkBdAndPatientCallStartTime;

    @Value("${check.bdAndPatient.call.limit.days:0}")
    private Integer checkBdAndPatientCallLimitDays;

    @Override
    public String checkBdAndPatientCall(Long bdUserId, Long patientId) {
        LocalDateTime ldt = LocalDateTime.parse(checkBdAndPatientCallStartTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Date checkBdAndPatientCallStartDate = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        if (Objects.nonNull(checkBdAndPatientCallLimitDays) && checkBdAndPatientCallLimitDays > 0) {
            checkBdAndPatientCallStartDate = DateUtils.parseLocalDateTimeToDate(LocalDateTime.now().minusDays(checkBdAndPatientCallLimitDays));
        }
        CallDetailRecord callDetailRecord = callDetailRecordMapper.selectOne(new LambdaQueryWrapper<CallDetailRecord>()
                .eq(CallDetailRecord::getCallerType, AccountTypeEnum.ASSISTANT.getValue())
                .eq(CallDetailRecord::getCallerUcUserId, bdUserId)
                .eq(CallDetailRecord::getCalleeType, AccountTypeEnum.PATIENT.getValue())
                .eq(CallDetailRecord::getCalleeId, patientId)
                .eq(CallDetailRecord::getCdrStatus, 1)
                .eq(CallDetailRecord::getDeleteFlag, DelFlagEnum.NO.getValue())
                .gt(CallDetailRecord::getCreatedAt, checkBdAndPatientCallStartDate)
                .orderByDesc(CallDetailRecord::getId)
                .last("limit 1"));
        if (Objects.nonNull(callDetailRecord)) {
            return StrUtil.isNotEmpty(callDetailRecord.getTcccCallee()) ? callDetailRecord.getTcccCallee() : callDetailRecord.getId().toString();
        }
        return null;
    }

    @Override
    public Boolean updateCdr(CdrUpdateRequest cdrUpdateRequest) {
        if (Objects.isNull(cdrUpdateRequest.getCdrId())) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        this.update(Wrappers.lambdaUpdate(CallDetailRecord.class)
                .eq(CallDetailRecord::getId, cdrUpdateRequest.getCdrId())
                .set(CallDetailRecord::getTcccSessionId, cdrUpdateRequest.getTcccSessionId()));
        return Boolean.TRUE;
    }

    @Override
    public CdrVO getCdrById(Long cdrId) {
        CallDetailRecord callDetailRecord = this.getById(cdrId);
        if (Objects.isNull(callDetailRecord)) {
            return null;
        }
        CdrVO cdrVO = buildCdrVO(callDetailRecord);
        CallDetailRecordAudio callDetailRecordAudio = recordAudioService.getBySessionIdAndRecordId(cdrVO.getTcccSessionId(), cdrVO.getTcccRecordId());
        if (callDetailRecordAudio == null) {
            callDetailRecordAudio = recordAudioService.getBySessionIdAndRecordId(cdrVO.getTcccSessionId(), null);
        }
        cdrVO.setAudioUrl(Optional.ofNullable(callDetailRecordAudio).map(CallDetailRecordAudio::getAudioUrl).orElse(""));
        return cdrVO;
    }

    @Override
    public List<CallDetailRecordVO> findConsultCallRecords(TcccInspectionRequest request) {
        List<CallDetailRecordVO> callDetailRecordVOList = new ArrayList<>();
        if (Objects.isNull(request) ||
                (Objects.isNull(request.getBusinessId()) ||
                        Objects.isNull(request.getCallerType()) ||
                        Objects.isNull(request.getCalleeType()) ||
                        StrUtil.isEmpty(request.getCallerUcUserId()) ||
                        StrUtil.isEmpty(request.getCalleeUcUserId()))) {
            // 对所有参数做校验，必传，防止出现全表查询的问题
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }
        LambdaQueryWrapper<CallDetailRecord> wrapper = Wrappers.<CallDetailRecord>lambdaQuery()
                .eq(CallDetailRecord::getCallerType, request.getCallerType())
                .eq(CallDetailRecord::getCallerUcUserId, request.getCallerUcUserId())
                .eq(CallDetailRecord::getCalleeType, request.getCalleeType())
                .eq(CallDetailRecord::getCalleeUcUserId, request.getCalleeUcUserId())
                .eq(CallDetailRecord::getBusinessType, request.getBusinessType())
                .apply("JSON_VALID(business_info)")
                .apply("JSON_CONTAINS(business_info, JSON_ARRAY({0}))", request.getBusinessId())
                .eq(CallDetailRecord::getDeleteFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(CallDetailRecord::getId);

        List<CallDetailRecord> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return callDetailRecordVOList;
        }

        // 取出所有 sessionId
        List<String> sessionIds = list.stream().map(CallDetailRecord::getTcccSessionId).collect(Collectors.toList());

        // 查询所有录音
        List<CallDetailRecordAudio> audioList = recordAudioService.list(
                Wrappers.<CallDetailRecordAudio>lambdaQuery()
                        .in(CallDetailRecordAudio::getTcccSessionId, sessionIds)
                        .eq(CallDetailRecordAudio::getDeleteFlag, DelFlagEnum.NO.getValue())
                        .orderByDesc(CallDetailRecordAudio::getId)
        );

        // 按 sessionId 分组
        Map<String, List<CallDetailRecordAudio>> audioMap = CollUtil.isEmpty(audioList)
                ? Collections.emptyMap()
                : audioList.stream().collect(Collectors.groupingBy(CallDetailRecordAudio::getTcccSessionId));

        // 转换 VO
        return list.stream().map(record -> {
            CallDetailRecordVO vo = BeanUtil.copyProperties(record, CallDetailRecordVO.class);
            vo.setTcccEndStatusStr(CdrEndStatusEnum.getDescByCode(vo.getTcccEndStatus()));
            List<CallDetailRecordAudio> audios = audioMap.get(record.getTcccSessionId());
            if (CollUtil.isNotEmpty(audios)) {
                vo.setAudioUrl(audios.get(0).getAudioUrl());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<CallDetailRecordVO> findConsultCallRecordListByBusinessIdList(TcccInspectionRequest request) {
        if (ObjectUtil.isNull(request)
                || ObjectUtil.isNull(request.getBusinessType())
                || (ObjectUtil.isNull(request.getBusinessId()) && CollectionUtil.isEmpty(request.getBusinessIdList()))) {
            throw new BusinessException(ResultStatus.PARAM_ERROR);
        }

        // 1. 首先获取满足基础条件的ID列表，减少数据量
        List<Long> candidateIds = getCandidateRecordIds(request);
        if (CollectionUtil.isEmpty(candidateIds)) {
            return Lists.newArrayList();
        }

        // 2. 分批查询，避免IN条件过多
        List<CallDetailRecord> resultList = new ArrayList<>();
        int batchSize = 500; // 每批500个ID

        for (int i = 0; i < candidateIds.size(); i += batchSize) {
            int end = Math.min(i + batchSize, candidateIds.size());
            List<Long> batchIds = candidateIds.subList(i, end);

            LambdaQueryWrapper<CallDetailRecord> batchWrapper = Wrappers.<CallDetailRecord>lambdaQuery()
                    .in(CallDetailRecord::getId, batchIds)
                    .orderByDesc(CallDetailRecord::getId);

            List<CallDetailRecord> batchResult = this.list(batchWrapper);
            if (CollectionUtil.isNotEmpty(batchResult)) {
                resultList.addAll(batchResult);
            }
        }

        // 3. 在内存中过滤business_info
        List<CallDetailRecord> filteredRecords = filterByBusinessInfo(resultList, request);

        if (CollectionUtil.isNotEmpty(filteredRecords)) {
            return BeanUtil.copyToList(filteredRecords, CallDetailRecordVO.class);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取满足基础条件的记录ID（不包含business_info条件）
     */
    private List<Long> getCandidateRecordIds(TcccInspectionRequest request) {
        // 使用只查询ID的方式，减少数据传输
        LambdaQueryWrapper<CallDetailRecord> idWrapper = Wrappers.<CallDetailRecord>lambdaQuery()
                .select(CallDetailRecord::getId)
                .eq(ObjectUtil.isNotNull(request.getCallerType()), CallDetailRecord::getCallerType, request.getCallerType())
                .eq(StrUtil.isNotEmpty(request.getCallerUcUserId()), CallDetailRecord::getCallerUcUserId, request.getCallerUcUserId())
                .eq(ObjectUtil.isNotNull(request.getCalleeType()), CallDetailRecord::getCalleeType, request.getCalleeType())
                .eq(StrUtil.isNotEmpty(request.getCalleeUcUserId()), CallDetailRecord::getCalleeUcUserId, request.getCalleeUcUserId())
                .eq(CallDetailRecord::getBusinessType, request.getBusinessType())
                .eq(CallDetailRecord::getDeleteFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(CallDetailRecord::getId);

        // 如果有时间范围，添加时间过滤，可以利用idx_start_time索引
        if (request.getStartTime() != null) {
            idWrapper.ge(CallDetailRecord::getTcccStartTime, request.getStartTime());
        }
        if (request.getEndTime() != null) {
            idWrapper.le(CallDetailRecord::getTcccStartTime, request.getEndTime());
        }

        List<CallDetailRecord> idList = this.list(idWrapper);
        return idList.stream()
                .map(CallDetailRecord::getId)
                .collect(Collectors.toList());
    }

    /**
     * 在内存中过滤business_info
     */
    private List<CallDetailRecord> filterByBusinessInfo(List<CallDetailRecord> records, TcccInspectionRequest request) {
        if (CollectionUtil.isEmpty(records)) {
            return Lists.newArrayList();
        }

        // 使用并行流提高过滤速度（如果数据量大）
        Stream<CallDetailRecord> stream = records.size() > 1000 ? records.parallelStream() : records.stream();

        return stream.filter(record -> {
            String businessInfo = record.getBusinessInfo();
            if (StrUtil.isEmpty(businessInfo)) {
                return false;
            }

            if (ObjectUtil.isNotNull(request.getBusinessId())) {
                return containsBusinessIdOptimized(businessInfo, request.getBusinessId());
            } else if (CollectionUtil.isNotEmpty(request.getBusinessIdList())) {
                return request.getBusinessIdList().stream().anyMatch(businessId -> containsBusinessIdOptimized(businessInfo, businessId));
            }
            return false;
        }).collect(Collectors.toList());
    }

    /**
     * 优化的business_id匹配方法
     */
    private boolean containsBusinessIdOptimized(String businessInfo, Long targetBusinessId) {
        if (StrUtil.isEmpty(businessInfo)) {
            return false;
        }

        // 先进行简单的字符串匹配，避免不必要的JSON解析
        String targetStr = targetBusinessId.toString();

        // 情况1: businessInfo就是单个ID（非JSON格式）
        if (businessInfo.equals(targetStr)) {
            return true;
        }

        // 情况2: businessInfo是JSON数组格式 [123,456]
        if (businessInfo.startsWith("[") && businessInfo.endsWith("]")) {
            // 快速检查：如果字符串包含目标ID，再尝试解析JSON
            if (!businessInfo.contains(targetStr)) {
                return false;
            }

            try {
                // 使用更高效的JSON解析方式
                return parseBusinessIdsFromJson(businessInfo).contains(targetBusinessId);
            } catch (Exception e) {
                // 解析失败，回退到字符串匹配
                return businessInfo.contains("\"" + targetStr + "\"") || businessInfo.contains(targetStr);
            }
        }

        // 情况3: 其他格式，直接字符串匹配
        return businessInfo.contains(targetStr);
    }

    /**
     * 使用缓存优化JSON解析
     */
    private static final Map<String, List<Long>> BUSINESS_INFO_CACHE = new ConcurrentHashMap<>(1000);

    private List<Long> parseBusinessIdsFromJson(String businessInfo) {
        // 使用缓存避免重复解析
        return BUSINESS_INFO_CACHE.computeIfAbsent(businessInfo, key -> {
            try {
                List<Long> ids = JSON.parseArray(businessInfo, Long.class);
                return ids != null ? ids : Lists.newArrayList();
            } catch (Exception e) {
                return Lists.newArrayList();
            }
        });
    }

    @Override
    public List<CallDetailRecordVO> findUserCallRecordList(TcccInspectionRequest request) {
        LambdaQueryWrapper<CallDetailRecord> wrapper = Wrappers.<CallDetailRecord>lambdaQuery()
                .in(CollectionUtils.isNotEmpty(request.getIdList()), CallDetailRecord::getId, request.getIdList())
                .eq(ObjectUtil.isNotNull(request.getCallerType()), CallDetailRecord::getCallerType, request.getCallerType())
                .eq(ObjectUtil.isNotNull(request.getCallerUcUserId()), CallDetailRecord::getCallerUcUserId, request.getCallerUcUserId())
                .eq(ObjectUtil.isNotNull(request.getCalleeType()), CallDetailRecord::getCalleeType, request.getCalleeType())
                .eq(ObjectUtil.isNotNull(request.getCalleeUcUserId()), CallDetailRecord::getCalleeUcUserId, request.getCalleeUcUserId())
                .eq(CallDetailRecord::getDeleteFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(CallDetailRecord::getId);

        if (ObjectUtil.isNotNull(request.getStartTime())
                && ObjectUtil.isNotNull(request.getEndTime())) {
            wrapper.between(CallDetailRecord::getTcccStartTime, request.getStartTime(), request.getEndTime());
        } else if (ObjectUtil.isNotNull(request.getStartTime())) {
            wrapper.ge(CallDetailRecord::getTcccStartTime, request.getStartTime());
        } else if (ObjectUtil.isNotNull(request.getEndTime())) {
            wrapper.le(CallDetailRecord::getTcccStartTime, request.getEndTime());
        }

        List<CallDetailRecordVO> list = Optional.ofNullable(this.list(wrapper))
                .orElse(Collections.emptyList())
                .stream()
                .map(record -> {
                    CallDetailRecordVO vo = BeanUtil.copyProperties(record, CallDetailRecordVO.class);
                    vo.setTcccEndStatusStr(CdrEndStatusEnum.getDescByCode(vo.getTcccEndStatus()));
                    return vo;
                }).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)){
            return new ArrayList<>();
        }

        // 取出所有 sessionId
        List<String> sessionIds = list.stream().map(CallDetailRecordVO::getTcccSessionId).distinct().collect(Collectors.toList());

        // 查询所有录音
        List<CallDetailRecordAudio> audioList = recordAudioService.list(
                Wrappers.<CallDetailRecordAudio>lambdaQuery()
                        .in(CallDetailRecordAudio::getTcccSessionId, sessionIds)
                        .eq(CallDetailRecordAudio::getDeleteFlag, DelFlagEnum.NO.getValue())
                        .orderByDesc(CallDetailRecordAudio::getId)
        );
        if (CollectionUtils.isEmpty(audioList)) {
            return list;
        }

        // 按 sessionId 分组
        Map<String, List<CallDetailRecordAudio>> audioMap = CollUtil.isEmpty(audioList)
                ? Collections.emptyMap()
                : audioList.stream().collect(Collectors.groupingBy(CallDetailRecordAudio::getTcccSessionId));

        for (CallDetailRecordVO vo : list) {
            if (Objects.nonNull(audioMap.get(vo.getTcccSessionId())) && CollectionUtils.isNotEmpty(audioMap.get(vo.getTcccSessionId())) && Objects.nonNull(audioMap.get(vo.getTcccSessionId()).get(0).getAudioUrl())) {
                vo.setAudioUrl(audioMap.get(vo.getTcccSessionId()).get(0).getAudioUrl());
            }
        }
        return list;
    }



    @Override
    public void sendPushPhoneCallsHandling() {
        //TODO 如果要求性能后期可以优化异步多线程处理
        log.info("开始执行电话处理情况统计推送任务");

        try {
            // 设置统计时间范围：当天0：00~24:00
            LocalDateTime startTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endTime = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);

            // 查询呼出量
            Integer callCount = callDetailRecordMapper.selectCount(Wrappers.<CallDetailRecord>lambdaQuery()
                    .eq(CallDetailRecord::getCallerType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                    .ge(CallDetailRecord::getCreatedAt, startTime)
                    .le(CallDetailRecord::getCreatedAt, endTime));

            // 查询呼出接通量
            Integer connectedCount = callDetailRecordMapper.selectCount(Wrappers.<CallDetailRecord>lambdaQuery()
                    .eq(CallDetailRecord::getCallerType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                    .eq(CallDetailRecord::getTcccEndStatus, CdrEndStatusEnum.OK.getCode())
                    .ge(CallDetailRecord::getCreatedAt, startTime)
                    .le(CallDetailRecord::getCreatedAt, endTime));

            // 计算呼出接通率
            double connectionRate = callCount > 0 ? (connectedCount * 100.0 / callCount) : 0;

            // 查询呼出通话总时长
            Long totalDuration = callDetailRecordMapper.sumTcccDurationByConditions(
                    AccountTypeEnum.DOCTOR_ASSISTANT.getValue(),
                    CdrEndStatusEnum.OK.getCode(),
                    startTime,
                    endTime
            );

            if (totalDuration == null) {
                totalDuration = 0L;
            }
            // 计算平均通话时长
            double avgDuration = connectedCount > 0 ? (totalDuration.doubleValue() / connectedCount) : 0;
            // 格式化通话时长
            String totalDurationFormat = formatDuration(totalDuration);
            String avgDurationFormat = formatDuration(Math.round(avgDuration));

            // 查询呼入量
            Integer calleeCount = callDetailRecordMapper.selectCount(Wrappers.<CallDetailRecord>lambdaQuery()
                    .eq(CallDetailRecord::getCalleeType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                    .ge(CallDetailRecord::getCreatedAt, startTime)
                    .le(CallDetailRecord::getCreatedAt, endTime));

            // 查询呼入接通量
            Integer calleeConnectedCount = callDetailRecordMapper.selectCount(Wrappers.<CallDetailRecord>lambdaQuery()
                    .eq(CallDetailRecord::getCalleeType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                    .eq(CallDetailRecord::getTcccEndStatus, CdrEndStatusEnum.OK.getCode())
                    .ge(CallDetailRecord::getCreatedAt, startTime)
                    .le(CallDetailRecord::getCreatedAt, endTime));
            // 计算呼入接通率
            double calleeConnectedRate = calleeCount > 0 ? (calleeConnectedCount * 100.0 / calleeCount) : 0;

            // 构建消息内容
            String formattedMessage =
                    DateUtil.format(LocalDateTime.now(), "yyyy年MM月dd日") + "健管数据" + "\n\n" +
                            "电话处理情况\n\n" +
                    "1、呼出量：" + callCount + "个\n" +
                    "2、呼出接通量：" + connectedCount + "个\n" +
                    "3、呼出接通率：" + String.format("%.2f", connectionRate) + "%\n" +
                    "4、呼出通话时长：" + totalDurationFormat + "\n" +
                    "5、呼出平均通话时长：" + avgDurationFormat + "\n" +
                    "6、呼入接听率：" + String.format("%.2f", calleeConnectedRate) + "%";

            log.info("构建完成推送消息内容: {}", formattedMessage);

            // 发送消息到企微
            ConstructionAlarmRequest constructionAlarmRequest = new ConstructionAlarmRequest();
            constructionAlarmRequest.setMessageBody(formattedMessage);
            constructionAlarmEnterpriseWechatSendServiceImpl.send(
                    SystemAlarmTypeEnum.CONSTRUCTION_ALERT.getValue(),
                    constructionAlarmRequest.getMessageBody());

            log.info("电话处理情况推送任务执行完成");
        } catch (Exception e) {
            log.error("执行电话处理情况统计推送任务时发生异常", e);
        }
    }

    /**
     * 格式化秒数为时分秒格式
     * @param seconds 秒数
     * @return 格式化后的时间字符串
     */
    private String formatDuration(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        StringBuilder sb = new StringBuilder();
        if (hours > 0) {
            sb.append(hours).append("小时");
        }
        if (minutes > 0) {
            sb.append(minutes).append("分钟");
        }
        sb.append(secs).append("秒");

        return sb.toString();
    }




    private CdrVO buildCdrVO(CallDetailRecord callDetailRecord) {
        CdrVO cdrVO = new CdrVO();
        cdrVO.setCdrId(callDetailRecord.getId());
        cdrVO.setCallerType(callDetailRecord.getCallerType());
        cdrVO.setCallerUcUserId(callDetailRecord.getCallerUcUserId());
        cdrVO.setCallerId(callDetailRecord.getCallerId());
        cdrVO.setCallerErpId(callDetailRecord.getCallerErpId());
        cdrVO.setCallerName(callDetailRecord.getCallerName());
        cdrVO.setCalleeType(callDetailRecord.getCalleeType());
        cdrVO.setCalleeUcUserId(callDetailRecord.getCalleeUcUserId());
        cdrVO.setCalleeId(callDetailRecord.getCalleeId());
        cdrVO.setCalleeErpId(callDetailRecord.getCalleeErpId());
        cdrVO.setCalleeName(callDetailRecord.getCalleeName());
        cdrVO.setUcDoctorId(callDetailRecord.getUcDoctorId());
        cdrVO.setDoctorId(callDetailRecord.getDoctorId());
        cdrVO.setDoctorName(callDetailRecord.getDoctorName());
        cdrVO.setTcccSessionId(callDetailRecord.getTcccSessionId());
        cdrVO.setTcccRecordId(callDetailRecord.getTcccRecordId());
        cdrVO.setEndStatus(callDetailRecord.getTcccEndStatus());
        cdrVO.setEndStatusDesc(CdrEndStatusEnum.getDescByCode(callDetailRecord.getTcccEndStatus()));
        cdrVO.setDirection(callDetailRecord.getTcccDirection());
        cdrVO.setStartTime(callDetailRecord.getTcccStartTime());
        cdrVO.setAcceptTime(callDetailRecord.getTcccAcceptTime());
        cdrVO.setEndTime(callDetailRecord.getTcccEndTime());
        cdrVO.setDuration(callDetailRecord.getTcccDuration());
        cdrVO.setTcccHungUpside(callDetailRecord.getTcccHungUpside());
        return cdrVO;
    }
}
