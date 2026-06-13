package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.dao.DaWarningTipViewLogDao;
import com.drstrong.health.assistant.entity.DaWarningTipEntity;
import com.drstrong.health.assistant.dao.DaWarningTipDao;
import com.drstrong.health.assistant.entity.DaWarningTipViewLogEntity;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.warningTip.WarningTipQueryPageRequest;
import com.drstrong.health.assistant.model.response.warningTip.WarningTipVO;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.service.IDaWarningTipService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.constant.DaWarningTipConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.workOrder.warningTip.WarningTipByPullingMqMsg;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImServiceApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 预警提醒信息表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2023-11-23
 */
@Slf4j
@Service
public class DaWarningTipServiceImpl extends ServiceImpl<DaWarningTipDao, DaWarningTipEntity> implements IDaWarningTipService {

    @Value("${permission.userIds}")
    private String userIds;

    @Autowired
    private DaWarningTipDao daWarningTipDao;

    @Autowired
    private DaWarningTipViewLogDao daWarningTipViewLogDao;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.doctor.assistant.pulling.warning.tip.topic}")
    private String pullingWarningTipTopic;

    @Value("${pulling.warning.tip.delay.seconds:5}")
    private Integer pullingWarningTipDelaySeconds;

    @Override
    public PageResult<WarningTipVO> queryPage(WarningTipQueryPageRequest request) {
        Long ucUserId = UserUtil.getUserId();
        Page<WarningTipVO> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<WarningTipVO> warningTipVoIPage = this.baseMapper.warningTipQueryPage(page, request);
        dealReadFlag(ucUserId);
        return new PageResult<>(warningTipVoIPage.getRecords(),
                (int) warningTipVoIPage.getTotal(),
                (int) warningTipVoIPage.getSize(),
                (int) warningTipVoIPage.getCurrent());
    }

    private void dealReadFlag(Long ucUserId) {
        DaWarningTipViewLogEntity entity = new DaWarningTipViewLogEntity();
        entity.setViewUcUserId(ucUserId);
        daWarningTipViewLogDao.insert(entity);
    }

    @Override
    public Integer getReadFlag() {
        Long ucUserId = UserUtil.getUserId();
        // 如果账号未管理账号则不通过erpSn 筛选
        if (!userIds.contains(ucUserId.toString())) {
            return YesNoEnum.NO.getValue();
        }
        LambdaQueryWrapper<DaWarningTipEntity> queryTipWrapper = Wrappers.<DaWarningTipEntity>lambdaQuery()
                .eq(DaWarningTipEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .orderByDesc(DaWarningTipEntity::getId).last("limit 1");
        DaWarningTipEntity tipEntity = daWarningTipDao.selectOne(queryTipWrapper);

        LambdaQueryWrapper<DaWarningTipViewLogEntity> queryLogWrapper = Wrappers.<DaWarningTipViewLogEntity>lambdaQuery()
                .eq(DaWarningTipViewLogEntity::getDeleteFlag, YesNoEnum.NO.getValue())
                .orderByDesc(DaWarningTipViewLogEntity::getId).last("limit 1");
        DaWarningTipViewLogEntity logEntity = daWarningTipViewLogDao.selectOne(queryLogWrapper);

        if (tipEntity == null) {
            return YesNoEnum.YES.getValue();
        }

        if (logEntity == null) {
            return YesNoEnum.NO.getValue();
        }

        return logEntity.getCreatedAt().compareTo(tipEntity.getCreatedAt()) < 0 ? YesNoEnum.NO.getValue() : YesNoEnum.YES.getValue();
    }

    @Override
    public void sendWarningTipByTask() {
        List<String> ucUserIdListStr = Arrays.asList(userIds.split(";"));
        if (CollUtil.isEmpty(ucUserIdListStr)) {
            log.info("用户中心idList为空，无法发送预警提醒im消息");
            return;
        }

        List<Long> ucUserIdList = ucUserIdListStr.stream().map(Long::parseLong).collect(Collectors.toList());

        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        // 2小时未分配
        req.setUnAllocatedFlag(2);
        List<WorkOrderInfoRespDto> list = workOrderCenterFeignPlus.queryWorkOrder(req);
        if (CollUtil.isEmpty(list)) {
            log.info("暂无两小时未分配工单，无需提醒");
            return;
        }

        Map<Integer, List<WorkOrderInfoRespDto>> map = list.stream().collect(Collectors.groupingBy(WorkOrderInfoRespDto::getBusinessType));
        List<String> workOrderNumList = new ArrayList<>(map.keySet().size());
        int sumCount = 0;
        for(Integer businessType : map.keySet()) {
            List<WorkOrderInfoRespDto> dtoList = map.get(businessType);
            workOrderNumList.add(String.format(DaWarningTipConstant.WORK_ORDER_NUM, WorkOrderBusinessTypeEnum.getNameByCode(businessType), dtoList.size()));
            sumCount += dtoList.size();
        }

        Integer noonFlag = DateUtil.getNoonFlag();
        String warningTipContent = String.format(DaWarningTipConstant.OVER_TIME_NOT_ALLOT, sumCount, workOrderNumList.stream().collect(Collectors.joining(",")));
        String dateStr = DateUtil.getDateTimeByNoonFlag(noonFlag);
        long secondsUntilMidnight = DateUtil.getSecondsUntilMidnight();
        for (Long ucUserId : ucUserIdList) {
            sendWarningTipImMessage(ucUserId, warningTipContent, noonFlag, dateStr);
            setWarningTipRedis(ucUserId, noonFlag, secondsUntilMidnight, warningTipContent);
        }
    }

    private void setWarningTipRedis(Long ucUserId, Integer noonFlag, long secondsUntilMidnight, String warningTipContent) {
        String key = RedisKeyGenerator.genDoctorAssistantWarningTipKey(ucUserId, noonFlag);
        redisTemplate.opsForValue().set(key, warningTipContent, secondsUntilMidnight, TimeUnit.SECONDS);
    }

    @Override
    public void sendWarningTipByPulling() {
        Long ucUserId = UserUtil.getUserId();
        WarningTipByPullingMqMsg msg = new WarningTipByPullingMqMsg();
        msg.setUcUserId(ucUserId);
        mqMessageHandler.sendSelfDefineDelayMsg(pullingWarningTipTopic, null, pullingWarningTipDelaySeconds, msg);
    }

    @Override
    public void readWarningTipPop(String noonFlag) {
        Long ucUserId = UserUtil.getUserId();
        String key = RedisKeyGenerator.genDoctorAssistantWarningTipKey(ucUserId, Integer.valueOf(noonFlag));
        redisTemplate.delete(key);
    }

    private void sendWarningTipImMessage(Long ucUserId, String warningTipContent, Integer noonFlag, String dateStr) {
        if (ucUserId == null) {
            log.info("用户中心id为空，无法发送预警提醒im消息");
            return;
        }
        Map<String,Object> content = new HashMap<>();
        content.put("ucAssistantId", ucUserId);
        content.put("warningTipContent", warningTipContent);
        content.put("noonFlag", noonFlag);
        content.put("dateStr", dateStr);
        log.info("发送预警提醒消息弹框消息：{}", content);
        imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), ucUserId, String.valueOf(MsgTypeEnum.ASSISTANT_WARNING_TIP.getBusinessType()), content);
    }

    @Override
    public void sendWarningTipImMessageByUcUserId(Long ucUserId) {
        String morningkey = RedisKeyGenerator.genDoctorAssistantWarningTipKey(ucUserId, DaWarningTipConstant.MORNING_FLAG);
        String morningWarningTipContent = redisTemplate.opsForValue().get(morningkey);
        if (StringUtils.isNotEmpty(morningWarningTipContent)) {
            String dateStr = DateUtil.getDateTimeByNoonFlag(DaWarningTipConstant.MORNING_FLAG);
            sendWarningTipImMessage(ucUserId, morningWarningTipContent, DaWarningTipConstant.MORNING_FLAG, dateStr);
        }

        String afternoonkey = RedisKeyGenerator.genDoctorAssistantWarningTipKey(ucUserId, DaWarningTipConstant.MORNING_FLAG);
        String afternoonWarningTipContent = redisTemplate.opsForValue().get(afternoonkey);
        if (StringUtils.isNotEmpty(afternoonWarningTipContent)) {
            String dateStr = DateUtil.getDateTimeByNoonFlag(DaWarningTipConstant.MORNING_FLAG);
            sendWarningTipImMessage(ucUserId, afternoonWarningTipContent, DaWarningTipConstant.MORNING_FLAG, dateStr);
        }
    }

    @Override
    public void insertWarningTipRecord(String warningHeader, Long warningBusinessId, Integer warningType) {
        String redisKey = RedisKeyGenerator.genDoctorAssistantWarningMsgKey(warningHeader + warningBusinessId + warningType);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "insert", 3, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("数据重复插入");
            return;
        }
        DaWarningTipEntity entity = new DaWarningTipEntity();
        entity.setWarningHeader(warningHeader);
        entity.setWarningType(warningType);
        entity.setWarningBusinessId(warningBusinessId);
        entity.setWarningContent(getWarningContentByType(warningType));
        daWarningTipDao.insert(entity);
    }

    @Override
    public List<DaWarningTipEntity> queryListByType(int warningType) {
        LambdaQueryWrapper<DaWarningTipEntity> queryTipWrapper = Wrappers.<DaWarningTipEntity>lambdaQuery()
                .eq(DaWarningTipEntity::getWarningType, warningType)
                .eq(DaWarningTipEntity::getWarningType, YesNoEnum.NO.getValue());
        return daWarningTipDao.selectList(queryTipWrapper);
    }

    private String getWarningContentByType(Integer warningType) {
        if (Objects.equals(warningType, DaWarningTipConstant.WARNING_TYPE_NOT_ALLOCATE)) {
            return DaWarningTipConstant.WORKORDER_NOT_ALLOT_WARNING;
        } else if (Objects.equals(warningType, DaWarningTipConstant.WARNING_TYPE_NOT_HANDLE)) {
            return DaWarningTipConstant.CONTINUE_UNTREATED_WARNING;
        } else {
            return "";
        }
    }

}
