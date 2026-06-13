package com.naiterui.ehp.bs.doctor.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.service.IConsultSessionService;
import com.naiterui.ehp.bs.doctor.service.IDrMessageConsultOrderService;
import com.naiterui.ehp.bs.doctor.service.IPlanService;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import com.naiterui.ehp.bs.doctor.vo.SessionParamVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class ConsultSessionServiceImpl implements IConsultSessionService {

    /**
     * 日志对象：<code>logger</code>
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(ConsultSessionServiceImpl.class);

    @Autowired
    private IDoctorChargeDao doctorChargeDao;
    @Autowired
    private IConsultSessionDao consultSessionDao;
    @Autowired
    private IConsultBillDao consultBillDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IPatientDao patientDao;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private IDrMessageConsultOrderService drMessageConsultOrderService;
    @Autowired
    private PatientFeignClient patientFeignClient;
    @Autowired
    private IPlanService planService;

    /*
     * IM聊天创建会话 IConsultSessionService.addNewSession()
     */
    @Override
    public Map<String, Object> addNewSession(SessionParamVO paramVO) throws BusinessException {

        /*
         * 解析fromId、toId
         */
        Long patientId = null;
        Long doctorId = null;
        boolean isDocStart = false;

        if (paramVO.getRelation() == 0) {
            // 患者发起
            patientId = paramVO.getFromId();
            doctorId = paramVO.getToId();
        } else if (paramVO.getRelation() == 1) {
            // 医生发起
            patientId = paramVO.getToId();
            doctorId = paramVO.getFromId();
            isDocStart = true;
        } else {
            LOGGER.error("= addNewSession ERROR ; illegal IM relation : relation {}", paramVO.getRelation());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        /*
         * 构建收费信息
         */
        Integer costType = 0;
        Integer cost = 0;
        if (!isDocStart) {
            // 医生发起默认免费,非医生发起获取相关设置(1：图文；2：电话；4：视频)
            DoctorCharge doctorCharge = doctorChargeDao.getDoctorChargeByType(doctorId, 1);
            if (null != doctorCharge && null != doctorCharge.getCharge() && doctorCharge.getCharge() > 0) {
                costType = 1;
                cost = doctorCharge.getCharge();
            }
        }

        /*
         * 创建mysql端session记录
         */
        ConsultSession session = new ConsultSession();
        session.setCost(cost);
        session.setCostType(costType);
        session.setDoctorId(doctorId);
        session.setPatientId(patientId);
        session.setRelation(paramVO.getRelation());
        session.setRecomDrugFlag(0);
        session.setSessionId(paramVO.getSessionId());
        session.setStartTime(new Date(paramVO.getBeginTime()));
        session.setCommnetStatus(ConsultSession.HAVE_NOT_COMMENT);
        // session.setEndTime(new Date(paramVO.getEndTime()));

        consultSessionDao.save(session);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("cost", cost);
        resultMap.put("costType", costType);
        resultMap.put("consultSessionId", session.getId());
        return resultMap;
    }

    /*
     * IM医生主动结束咨询会话+超时自动结束会话 IConsultSessionService.updateSessionForClose()
     */
    @Override
    public Map<String, Object> updateSessionForClose(String sessionId, Long endTime, Integer freeFlag, Boolean isManual, Boolean isDeletePatient)
            throws BusinessException {

        ConsultSession session = consultSessionDao.getBySessionId(sessionId);
        if (null == session) {
            LOGGER.warn("- updateSessionForClose PARAM ERROR ; session not exist : IMsessionId {},endTime {},freeFlag {}", sessionId,
                    endTime, freeFlag);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (null != session.getEndTime()) {
            // 已结束会话处理
            LOGGER.warn("- updateSessionForClose PARAM ERROR ; session already closed: IMsessionId {},endTime {},freeFlag {}", sessionId,
                    endTime, freeFlag);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        Long doctorId = session.getDoctorId();
        Long patientId = session.getPatientId();
        boolean isDocStart = false;
        if (session.getRelation() == 0) {
            // 患者发起
            LOGGER.debug("- updateSessionForClose patient closed session: patientId:{}, doctorId:{}, IMsessionId {}, endTime {}, freeFlag {}",
                    patientId, doctorId, sessionId, endTime, freeFlag);
        } else if (session.getRelation() == 1) {
            // 医生发起
            isDocStart = true;
            LOGGER.debug("- updateSessionForClose doctor closed session: patientId:{}, doctorId:{}, IMsessionId {}, endTime {}, freeFlag {}",
                    patientId, doctorId, sessionId, endTime, freeFlag);
        } else {
            LOGGER.warn("- updateSessionForClose PARAM ERROR ; illegal IM relation : relation {}", session.getRelation());
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        /*
         * 结束会话，创建ConsultBill记录
         */
        ConsultBill bill = new ConsultBill();
        bill.setAmount(session.getCost());
        bill.setCreatedAt(new Date());
        bill.setDiscountAmount(0);
        bill.setDoctorId(doctorId);
        bill.setPatientId(patientId);
        bill.setPayAmount(0);
        bill.setPayStatus(ConsultBill.PAY_STATUS_NO_PAID);
        // bill.setConsultSessionId(session.getId());
        // bill.setPayTime(null);
        // 账单来源类型、账单支付状态
        Integer resourceType = null;

        // 免费(未开启收费、医生主动发起)的账单 支付状态默认已付款 change by Gaoll 2016年3月7日
        if (isDocStart) {
            // 3：医生主动发起，默认的免费
            resourceType = 3;
            bill.setPayStatus(ConsultBill.PAY_STATUS_PAID);
            bill.setPayTime(new Date());
        } else if (session.getCostType() == 0) {
            // 0：患者主动发起，医生没有开启收费
            resourceType = 2;
            bill.setPayStatus(ConsultBill.PAY_STATUS_PAID);
            bill.setPayTime(new Date());
        } else if (session.getCostType() == 1 && session.getCost() > 0) {
            if (freeFlag == 0) {
                // 1：患者主动发起，医生开启收费，需要收费，医生免单
                resourceType = 1;
            } else {
                // 2：患者主动发起，医生开启收费，正常收费
                resourceType = 0;
            }
        } else {
            LOGGER.error(" updateSessionForClose ERROR ; illegal param resourceType error :  IMsessionId {},endTime {},freeFlag {}",
                    sessionId, endTime, freeFlag);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        bill.setResourceType(resourceType);
        Long billId = consultBillDao.save(bill);

        /*
         * 更新ConsultSession bill相关信息
         */
        session.setBillId(billId);
        session.setEndTime(new Date(endTime));
        consultSessionDao.update(session);

        /*
         * V2.7.0 会话结束，变更图文咨询订单会话状态：已结束
         */
        drMessageConsultOrderService.updateMessageConsultOrderSessionStatusBySessionId(sessionId, DrMessageConsultOrder.CONSULT_SESSION_STATUS_END);
        RedisUtils.delete(CommonConstant.PT_MESSAGE_CONSULT + patientId + "_" + doctorId);
        RedisUtils.delete(CommonConstant.PT_MESSAGE_CONSULT + patientId + "_" + doctorId + "_" + "flag");

        /*
         * 账单生成成功，异步触发患者端支付提醒等相关操作
         */
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        Patient patient = patientMapper.selectById(patientId);;
//        Patient patient = patientDao.get(patientId);
        if (null != doctor && null != patient) {
            String content;
            if (isDeletePatient) {
                content = "本次会话已结束，如有问题没有咨询完成，可再次向医生发起咨询~";
            } else {
                content = "当前与" + doctor.getName() + "医生的问诊已结束。如有需要请再次向医生咨询~";
            }
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("doctorId", doctorId);
            paramMap.put("content", content);
            paramMap.put("patientId", patientId);
            patientFeignClient.patientPush(patientFeignClient.PATIENT_PUSH_PLATFORMID,
                    PatientFeignClient.PATIENT_PUSH_TEMPLATED_SESSION_FINISH,
                    JSON.toJSONString(paramMap));
        } else {
            LOGGER.error("结束回话生成账单异常：医生或患者不存在：doctorId {},patientId {}", doctorId, patientId);
        }

        //if (null != doctor && null != patient) {
        //    AsyncUtil.patientBillPush(session, doctorId, doctor.getName(), patientId, patient.getOpenId(), resourceType, isManual, isDeletePatient);
        //} else {
        //    LOGGER.error("结束回话生成账单异常：医生或患者不存在：doctorId {},patientId {}", doctorId, patientId);
        //}

        // 随访计划执行处理
        planService.saveCloseSessionSurveySend(session.getId());

        // 构建返回结果：session对应账单支付状态 change by Gaoll 2016年3月7日
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("payStatus", bill.getPayStatus());
        resultMap.put("consultId", session.getId());
        return resultMap;
    }

    @Override
    public void updateSessionRecomFlag(Long consultSessionId) {
        consultSessionDao.updateSessionRecomFlag(consultSessionId);
    }

}
