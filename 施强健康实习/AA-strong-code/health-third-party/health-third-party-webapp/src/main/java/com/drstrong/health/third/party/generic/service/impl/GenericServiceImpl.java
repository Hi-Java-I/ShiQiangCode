package com.drstrong.health.third.party.generic.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.BacklogOperationEnum;
import com.drstrong.health.common.enums.MessagePushTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.common.mq.GenericMessageMsg;
import com.drstrong.health.third.party.digitalmarketing.feign.plus.UserFeignPlus;
import com.drstrong.health.third.party.digitalmarketing.healthtask.constant.HealthTaskConstant;
import com.drstrong.health.third.party.generic.constant.GenericConstant;
import com.drstrong.health.third.party.generic.service.IGenericService;
import com.drstrong.health.third.party.model.generic.request.GenericBacklogAndMessageRequest;
import com.drstrong.health.third.party.model.generic.request.GenericBacklogRequest;
import com.drstrong.health.third.party.model.generic.request.GenericMessageRequest;
import com.drstrong.health.third.party.mq.ThirdPartyBacklogProducer;
import com.drstrong.health.third.party.mq.ThirdPartyMessageProducer;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/4/16 14:16
 * @ClassName: GenericServiceImpl
 * @Description : 通用业务——serviceImpl类
 */
@Service
@Slf4j
public class GenericServiceImpl implements IGenericService {

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private ThirdPartyBacklogProducer thirdPartyBacklogProducer;

    @Resource
    private ThirdPartyMessageProducer thirdPartyMessageProducer;

    @Override
    public void addBacklogAndMessage(GenericBacklogAndMessageRequest request) throws ParseException {
        log.info("通用业务——生成待办 or 消息 入参request:{}", request);
        // 校验入参
        checkAddDoctorBacklogRequest(request);
        // 查询医生信息
        DoctorVO doctorVO = userFeignPlus.selectByUcUserId(request.getUcDoctorId());
        if (ObjectUtil.isEmpty(doctorVO)) {
            log.info("查询不到当前医生信息，ucDoctorId:{}", request.getUcDoctorId());
            throw new BusinessException("查询不到当前医生信息");
        }
        if (GenericConstant.BACKLOG_TYPE.equals(request.getBusinessType())) {
            // 生成待办
            BacklogMqMsg backlogMqMsg = buildBacklogMqMsg(request.getGenericBacklogRequest(), doctorVO);
            thirdPartyBacklogProducer.sendGenericBacklog(backlogMqMsg);
        } else if (GenericConstant.MESSAGE_TYPE.equals(request.getBusinessType())) {
            // 生成消息
            GenericMessageMsg genericMessageMsg = buildMessageMqMsg(request.getGenericMessageRequest(), doctorVO);
            thirdPartyMessageProducer.sendGenericMessage(genericMessageMsg);
        }
    }

    /**
     * 校验通用生成待办和消息入参
     *
     * @param request
     */
    private void checkAddDoctorBacklogRequest(GenericBacklogAndMessageRequest request) {
        // 校验
        if (ObjectUtil.isNull(request) || ObjectUtil.isNull(request.getUcDoctorId()) || ObjectUtil.isNull(request.getBusinessType())) {
            throw new BusinessException("入参为空");
        }
        if (GenericConstant.BACKLOG_TYPE.equals(request.getBusinessType())) {
            // 待办入参校验
            GenericBacklogRequest genericBacklogRequest = request.getGenericBacklogRequest();
            if (ObjectUtil.isNull(genericBacklogRequest)) {
                throw new BusinessException("genericBacklogRequest不能为空");
            }
            if (ObjectUtil.isNull(genericBacklogRequest.getBacklogType())) {
                throw new BusinessException("backlogType不能为空");
            }
            if (ObjectUtil.isNull(genericBacklogRequest.getBacklogBusinessType())) {
                throw new BusinessException("backlogBusinessType不能为空");
            }
            if (ObjectUtil.isNull(genericBacklogRequest.getBusinessId())) {
                throw new BusinessException("businessId不能为空");
            }
        } else if (GenericConstant.MESSAGE_TYPE.equals(request.getBusinessType())) {
            // 消息入参校验
            GenericMessageRequest genericMessageRequest = request.getGenericMessageRequest();
            if (ObjectUtil.isNull(genericMessageRequest)) {
                throw new BusinessException("genericMessageRequest不能为空");
            }
        }
    }

    /**
     * 构建处理待办MQ消息体
     *
     * @param request
     * @param doctorVO
     * @return
     */
    private BacklogMqMsg buildBacklogMqMsg(GenericBacklogRequest request, DoctorVO doctorVO) throws ParseException {
        BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                // 为了走不同的策略类
                .setBacklogType(request.getBacklogType())
                // 走策略类里面不同的业务
                .setBacklogOperation(request.getBacklogOperation())
                .setOwnerId(doctorVO.getId())
                .setUcOwnerId(doctorVO.getUcUserId())
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                // 入库区别业务类型
                .setBusinessType(request.getBacklogBusinessType())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogTitle(request.getBacklogTitle())
                .setBacklogSubTitle(request.getBacklogSubTitle())
                .setBacklogUrl(request.getBacklogUrl())
                .setBacklogContent(request.getBacklogContent())
                .setBusinessId(Long.valueOf(request.getBusinessId()))
                .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                .setBacklogToUserId(doctorVO.getUcUserId())
                .setRemark(request.getRemark())
                .setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue())
                .setCreatedAt(new Date())
                .setChangedAt(new Date());
        // 仅在创建待办的时候才需要获取过期时间
        if (ObjectUtil.equal(BacklogOperationEnum.LE_TAO_ACADEMY_GENERATE.getValue(), request.getBacklogOperation()) && StrUtil.isNotBlank(request.getExpiredTime())) {
            backlogMqMsg.setExpiredTime(GenericConstant.EXPIRED_TIME_FORMATTER.parse(request.getExpiredTime()));
        }
        return backlogMqMsg;
    }


    private GenericMessageMsg buildMessageMqMsg(GenericMessageRequest genericMessageRequest, DoctorVO doctorVO) {
        GenericMessageMsg genericMessageMsg = GenericMessageMsg.builder()
                .doctorId(doctorVO.getId())
                .content(genericMessageRequest.getContent())
                .messageJumpUrl(genericMessageRequest.getMessageJumpUrl())
                .notice(genericMessageRequest.getNotice())
                .type(genericMessageRequest.getType())
                .build();
        if (StrUtil.isNotBlank(genericMessageRequest.getRecordId())) {
            genericMessageMsg.setRecordId(Long.valueOf(genericMessageRequest.getRecordId()));
        }
        return genericMessageMsg;
    }
}
