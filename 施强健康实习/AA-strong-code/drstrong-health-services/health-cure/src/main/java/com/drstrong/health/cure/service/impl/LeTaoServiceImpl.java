package com.drstrong.health.cure.service.impl;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.entity.BsUserInfoEntity;
import com.drstrong.health.cure.feign.TaskRemoteFeign;
import com.drstrong.health.cure.mapper.BsUserInfoMapper;
import com.drstrong.health.cure.service.ILeTaoService;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.third.party.model.letao.request.TaskDealEventRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;


/**
 * @author xck
 * 乐桃工单、日程、代办整合
 */
@Service
@Slf4j
public class LeTaoServiceImpl implements ILeTaoService {

    @Autowired
    TaskRemoteFeign taskRemoteFeign;

    @Autowired
    DoctorFacade doctorFacade;

    @Autowired
    BsUserInfoMapper bsUserInfoMapper;

    @Override
    public void sendLeTaoTaskRemote(TaskCreateEventRequest request) {
        log.info("发送乐桃代办日程：{}", request);
        if (Objects.isNull(request)) {
            log.warn("发送乐桃代办日程参数为空");
            return;
        }

        try {
            //查询并失效是否已有当前代办
            if (Objects.nonNull(request.getBizId())) {
                invalidTaskRemoteByBizId(request.getBizId(), request.getOperatorId());
            }
            taskRemoteFeign.create(request);
        } catch (Exception e) {
            log.error("发送乐桃代办日程失败:{}", e.getMessage());
            throw new BusinessException("e.getMessage()");
        }
    }

    @Override
    public void invalidLeTaoTaskRemote(TaskDealEventRequest request) {
        log.info("失效乐桃代办日程：{}", request);
        if (Objects.isNull(request) || Objects.isNull(request.getTaskId())) {
            log.warn("失效乐桃代办日程参数为空");
            return;
        }
        try {
            taskRemoteFeign.invalid(request);
        } catch (Exception e) {
            log.error("失效乐桃代办日程失败:{}", e.getMessage());
            throw new BusinessException("e.getMessage()");
        }
    }

    @Override
    public Long queryLeTaoTaskId(String bizId) {
        log.info("通过bizId：{}查询乐桃代办日程", bizId);
        Result<Long> longResult = taskRemoteFeign.queryTaskIdByBizId(bizId);
        if (longResult.isSuccess() && Objects.nonNull(longResult.getData())) {
            return longResult.getData();
        }

        return null;
    }

    @Override
    public void invalidTaskRemoteByBizId(String bizId, Long operatorId) {
        log.info("通过bizId：{}失效乐桃代办日程", bizId);
        Long taoTaskId = queryLeTaoTaskId(bizId);
        if (Objects.nonNull(taoTaskId)) {
            TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
            taskDealEventRequest.setOperatorId(operatorId);
            taskDealEventRequest.setTaskId(taoTaskId);
            invalidLeTaoTaskRemote(taskDealEventRequest);
        }
    }

    @Override
    public void invalidTaskRemoteByUcDoctorIdAndDate(Long ucDoctorId, Date reserveDate, Long operatorId, Integer reserveDateDetail) {
        log.info("通过医生和时间失效日程、代办 ucDoctorId:{} reserveDate:{} operatorId:{} reserveDateDetail:{}", ucDoctorId, reserveDate, operatorId, reserveDateDetail);
        // bizId设为bd+bdUserId+医生userid+年月日日期+上午下午枚举
        String s = buildBizId(ucDoctorId, reserveDate, reserveDateDetail);
        if (Objects.isNull(s)) {
            return;
        }
        Long aLong = queryLeTaoTaskId(s);
        if (Objects.nonNull(aLong)) {
            TaskDealEventRequest taskDealEventRequest = new TaskDealEventRequest();
            taskDealEventRequest.setTaskId(aLong);
            taskDealEventRequest.setOperatorId(operatorId);
            invalidLeTaoTaskRemote(taskDealEventRequest);
        }
    }

    private String buildBizId(Long ucDoctorId, Date reserveDate, Integer reserveDateDetail) {
        //根据ucDoctor获取医生信息
        Result<DoctorVO> doctorVO = doctorFacade.selectByUcUserId(ucDoctorId);
        if (!doctorVO.isSuccess() || Objects.isNull(doctorVO.getData())) {
            log.error("buildBizId[]该医生不存在:{}", ucDoctorId);
            return null;
        }

        //获取医生对应BD
        BsUserInfoEntity bsUserInfoEntity = bsUserInfoMapper.findBdByDoctor(doctorVO.getData().getId());
        if (bsUserInfoEntity == null) {
            log.error("buildBizId[]该医生：{}关联bd不存在", doctorVO.getData().getId());
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String formattedDate = sdf.format(reserveDate);
        return "BD" + bsUserInfoEntity.getUcUserId() + ucDoctorId + formattedDate + reserveDateDetail;
    }

}
