package com.naiterui.ehp.bs.recommend.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.recommend.RecomOrderInfoBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.ScheduleUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.RecomAuditLog;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditLogDao;
import com.naiterui.ehp.bs.recommend.remote.IRemoter;
import com.naiterui.ehp.bs.recommend.service.IBuyNoticeService;
import com.naiterui.ehp.bs.recommend.util.Constants;
import com.naiterui.ehp.bs.recommend.util.SMSUtil;

import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * @author guoyongxiang
 * @date 2020/6/5 14:49
 * @since 1.0.0
 */
@Slf4j
@Service
public class BuyNoticeServiceImpl implements IBuyNoticeService {

    private static String NOTICE_CONFIG = ConfigUtil.getString("unbuy.notice.time.after");

    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;
    @Autowired
    private IRemoter remoter;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Override
    public void unbuyNotice(Long recomId, Integer times) throws BusinessException {
        // 查询提醒配置
        String[] timeConfigs = NOTICE_CONFIG.split(",");
        if (times > timeConfigs.length) {
            log.warn("未购提醒,次数超出配置值，跳过本次提醒, recomId:{}, times:{}", recomId, times);
            return;
        }

        // 查询处方(校验处方是否过期、作废、已购)
        DrMedicationRecomInfo info = this.medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        if (info == null) {
            log.warn("未购提醒,处方ID不存在，跳过本次提醒, recomId:{}, times:{}", recomId, times);
            return;
        }

        if (DrMedicationRecomInfo.CHECKING_STATUS_DEF != info.getCheckingStatus() && DrMedicationRecomInfo.CHECKING_STATUS_PASS != info.getCheckingStatus()) {
            log.warn("未购提醒,处方审核状态未通过，跳过本次提醒, recomId:{}, times:{}, checkingStatus:{}", recomId, times, info.getCheckingStatus());
            return;
        }

        MedicationRecom recom = this.medicationRecomDao.getMedicationRecomById(recomId);
        if (recom == null) {
            log.warn("未购提醒,处方ID不存在，跳过本次提醒, recomId:{}, times:{}", recomId, times);
            return;
        }

        //多个子处方子实例只发送一次
        List<PrescriptionInstanceRelation> relationList = instanceRelationService.queryOtherSonInstanceBySn(recom.getSerialNumber());
        if (CollUtil.isEmpty(relationList)) {
            log.warn("处方子实例不存在, recomId:{}, times:{}", recomId, times);
            return;
        }
        if (relationList.size() > 2) {
            if (ObjectUtil.notEqual(recom.getRecomType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                //最后一个西药处方实例发送完才发送公众号消息
                log.warn("处方实例多个,当前未发送完不推送消息, recomId:{}, times:{}", recomId, times);
                return;
            }
        }

        if (recom.getExpireAt().getTime() < System.currentTimeMillis()) {
            log.warn("未购提醒,处方已失效，跳过本次提醒, recomId:{}, times:{}", recomId, times);
            return;
        }

        if (0 != recom.getStatus() && RecomOrderInfoBO.BUY_STATUS_WATI_PAY != recom.getStatus()) {
            log.warn("未购提醒,处方购买可能已购或取消购买，跳过本次提醒, recomId:{}, times:{}, status:{}", recomId, times, recom.getStatus());
            return;
        }

        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recomId);
        // 获取已审核处方审核时间
        Long noticeMinute = Long.valueOf(timeConfigs[times - 1]);
        Long noticeTime = auditLog.getChangedAt().getTime() + noticeMinute * 60 * 1000;

        // 超时立即发送
        if (noticeTime <= System.currentTimeMillis() + 5000) {
            this.sendSmsNotice(recomId, times, recom.getPatientId(), auditLog.getDoctorName());

            // 增加下次定时任务
            if (times < timeConfigs.length) {
                Long nextNoticeMinute = Long.valueOf(timeConfigs[times]);
                Date nextNotice = new Date(auditLog.getChangedAt().getTime() + nextNoticeMinute * 60 * 1000);
                this.addTask(recomId, times + 1, nextNotice);
                log.info("未购提醒, 增加下次复购提醒任务 recomId:{}, nextTimes:{}, date:{}", recomId, times + 1, DateUtil.formatDate(nextNotice,
                        DateUtil.DATE_TIME_FORMAT));
            }
        } else {
            // 定时任务
            this.addTask(recomId, times, new Date(noticeTime));
            log.info("未购提醒, 增加复购提醒任务 recomId:{}, nextTimes:{}, date:{}", recomId, times, DateUtil.formatDate(new Date(noticeTime),
                    DateUtil.DATE_TIME_FORMAT));
        }
    }

    private void sendSmsNotice(Long recomId, Integer times, Long patientId, String doctorName) throws BusinessException {
        RecomUserInfoBO userInfoBO = this.remoter.getUserInfo(null, patientId);
        if (userInfoBO.getPatient() == null || userInfoBO.getPatient().getPhone() == null) {
            log.warn("未购提醒,患者id不存在或未填写手机号，跳过本次提醒, recomId:{}, times:{}, patientId:{}", recomId, times, patientId);
            return;
        }
        log.info("未购提醒, 发送未购提醒, recomId:{}, times:{}, patientId:{}", recomId, times, patientId);
        SMSUtil.sendSMS(userInfoBO.getPatient().getPhone(), SMSUtil.Template.RECOMMEND_UNBUY_NOTICE_TEMPLATE, doctorName);
    }

    private void addTask(Long recomId, Integer times, Date sendTime) {
        // 创建任务前先取消任务，避免修改时间导致无法生效
        this.removeTask(recomId);

        Map<String, String> param = new HashMap<>();
        param.put("recomId", recomId + "");
        param.put("times", times + "");
        try {
            ScheduleUtils.addCustomerTask(
                    ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST),
                    DateUtil.formatDate(sendTime, DateUtil.CRON_TIME_FORMAT),
                    ScheduleUtils.TASK_TYPE_DRUG_UNBUY,
                    recomId + "",
                    ConfigUtil.getString(Constants.RECOM_DRUG_UNBUY_CALLBACK), param);
        } catch (Exception e) {
            log.error("未购提醒，创建定时任务失败 recomId:{}, times:{}, sendTime:{}", recomId, times, sendTime);
        }
    }

    @Override
    public void removeTask(Long recomId) {
        try {
            ScheduleUtils.removeCustomerTask(ConfigUtil.getString(Constants.TASK_SCHEDULE_HOST), ScheduleUtils.TASK_TYPE_DRUG_UNBUY, recomId + "");
        } catch (Exception e) {
            log.error("未购提醒，处方已购买删除提醒任务 recomId:{}", recomId);
        }
    }
}
