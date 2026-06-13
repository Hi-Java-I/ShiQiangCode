package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.DaShiftStatusLogMapper;
import com.drstrong.health.assistant.dao.DwsWorkOrderCalculateResultDetailDao;
import com.drstrong.health.assistant.dto.DaShiftStatusRestTimeDTO;
import com.drstrong.health.assistant.entity.DaShiftStatusLog;
import com.drstrong.health.assistant.enums.ShiftStatusEnum;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.model.dto.DoctorAssistantSumWorkTimeDTO;
import com.drstrong.health.assistant.service.IDaShiftStatusLogService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 医生助手坐班状态日志表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
@Service
@Slf4j
public class DaShiftStatusLogServiceImpl extends ServiceImpl<DaShiftStatusLogMapper, DaShiftStatusLog> implements IDaShiftStatusLogService {

    @Resource
    private DaShiftStatusLogMapper daShiftStatusLogMapper;

    @Resource
    private DwsWorkOrderCalculateResultDetailDao dwsWorkOrderCalculateResultDetailDao;

    @Resource
    private SystemAlarmApi systemAlarmApi;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    private static final String REASON_FORCE_REST = "多次分配未处理";


    @Override
    @Async("asyncServiceExecutor")
    public void asyncSave(DaShiftStatusLog daShiftStatusLog) {
        DaShiftStatusLog latestLog = SpringUtil.getBean(DaShiftStatusLogServiceImpl.class).saveDaShiftStatusLogs(daShiftStatusLog);
        //事务提交后异步推送企微告警
        if (Objects.nonNull(latestLog) && !latestLog.getCurrentShiftStatus().equals(daShiftStatusLog.getCurrentShiftStatus()) && ShiftStatusEnum.isRest(daShiftStatusLog.getCurrentShiftStatus())) {
            asyncPushDaShiftStatusRestTime(daShiftStatusLog.getUcUserId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DaShiftStatusLog saveDaShiftStatusLogs(DaShiftStatusLog daShiftStatusLog){
        List<DaShiftStatusLog> daShiftStatusLogs = new ArrayList<>();
        DateTime now = DateUtil.date();
        DaShiftStatusLog latestLog = getLatestLog(daShiftStatusLog.getUcUserId());
        if (null != latestLog) {
            // 当前坐班状态没有变化就不做任何操作
            if (latestLog.getCurrentShiftStatus().equals(daShiftStatusLog.getCurrentShiftStatus())) {
                return null;
            }
            // 原始状态不是休息都要计算坐班时长
            if (!ShiftStatusEnum.isRest(daShiftStatusLog.getOriginalShiftStatus())) {

                //时间跨度多天的，要切分时间段，方便统计每天坐班时长
                while (DateUtil.between(latestLog.getCreatedAt(), DateUtil.endOfDay(now), DateUnit.DAY) >= 1L) {
                    daShiftStatusLog.setWorkingSeconds(DateUtil.between(latestLog.getCreatedAt(), DateUtil.endOfDay(latestLog.getCreatedAt()), DateUnit.SECOND));
                    DaShiftStatusLog splitLog = BeanUtil.copyProperties(daShiftStatusLog, DaShiftStatusLog.class);
                    splitLog.setCreatedAt(DateUtil.offsetSecond(DateUtil.endOfDay(latestLog.getCreatedAt()), -1));
                    splitLog.setChangedAt(DateUtil.offsetSecond(DateUtil.endOfDay(latestLog.getCreatedAt()), -1));
                    daShiftStatusLogs.add(splitLog);
                    latestLog.setCreatedAt(DateUtil.beginOfDay(DateUtil.offsetDay(latestLog.getCreatedAt(), 1)));
                }
                daShiftStatusLog.setWorkingSeconds(DateUtil.between(latestLog.getCreatedAt(), now, DateUnit.SECOND));
                daShiftStatusLog.setCreatedAt(now);
                daShiftStatusLog.setChangedAt(now);
                daShiftStatusLogs.add(daShiftStatusLog);

            }else {
                daShiftStatusLog.setCreatedAt(now);
                daShiftStatusLog.setChangedAt(now);
                daShiftStatusLogs.add(daShiftStatusLog);
            }
        }else {
            daShiftStatusLog.setCreatedAt(now);
            daShiftStatusLog.setChangedAt(now);
            daShiftStatusLogs.add(daShiftStatusLog);
        }
        saveBatch(daShiftStatusLogs);
        return latestLog;
    }

    @Override
    public DaShiftStatusLog getLatestLog(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().getLatestLog(ucUserId);
    }

    @Override
    public List<DoctorAssistantSumWorkTimeDTO> getDoctorAssistantSumWorkTimeDTO(LocalDateTime beginTime, LocalDateTime endTime) {
        return daShiftStatusLogMapper.getDoctorAssistantSumWorkTimeDTO(beginTime,endTime);
    }
    @Override
    public DaShiftStatusRestTimeDTO pushDaShiftStatusRestTime(Long ucUserId) {

        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        DaShiftStatusRestTimeDTO dto = new DaShiftStatusRestTimeDTO();

        // 查健管信息
        DaDoctorAssistantVO daDoctorAssistant = null;
        try {
            daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
        } catch (Exception e) {
            log.warn("selectByUcUserId failed, ucUserId: {}", ucUserId, e);
        }
        String assistantName = getAssistantDisplayName(ucUserId, daDoctorAssistant);
        String erpSn = getErpSn(daDoctorAssistant);

        // 今天调为休息次数
        Date todayStart = DateUtil.beginOfDay(new Date());
        Date todayEnd = DateUtil.endOfDay(new Date());
        Integer restCount = daShiftStatusLogMapper.countTodayRest(ucUserId, todayStart, todayEnd);
        dto.setRestCount(restCount);

        // 最近一次调为休息的记录
        DaShiftStatusLog restLog = daShiftStatusLogMapper.getLatestRestStart(ucUserId);
        if (restLog == null) {
            return dto;
        }
        Date restStartTime = restLog.getCreatedAt();
        dto.setRestStartTime(restStartTime);
        dto.setReason(restLog.getSwitchReason());

        Long workingSeconds = restLog.getWorkingSeconds();
        if (workingSeconds == null || workingSeconds <= 0) {
            return dto;
        }
        Date workStartTime = new Date(restStartTime.getTime() - workingSeconds * 1000);

        // 工单统计
        Integer receiveCount = 0;
        Integer completeCount = 0;
        Integer rollbackCount = 0;

        if (ObjectUtil.isNotEmpty(erpSn)) {
            receiveCount = dwsWorkOrderCalculateResultDetailDao.countReceive(erpSn, workStartTime, restStartTime);
            completeCount = dwsWorkOrderCalculateResultDetailDao.countComplete(erpSn, workStartTime, restStartTime);
            rollbackCount = dwsWorkOrderCalculateResultDetailDao.countRollback(erpSn, workStartTime, restStartTime);
        } else {
            log.warn("erpSn is empty, skip workorder statistics. ucUserId: {}", ucUserId);
        }

        dto.setReceiveWorkOrderCount(receiveCount);
        dto.setCompleteWorkOrderCount(completeCount);
        dto.setRollbackWorkOrderCount(rollbackCount);

        // ======== 拼话术 + 推送 ========
        try {
            String body = buildRestWeComBody(assistantName, restCount, restLog, receiveCount, completeCount, rollbackCount);
            sendWeCom(body);
        } catch (Exception e) {
            log.warn("pushDaShiftStatusRestTime build/send wecom failed, ucUserId: {}", ucUserId, e);
        }

        return dto;
    }

    private String buildRestWeComBody(String assistantName, Integer restCount, DaShiftStatusLog restLog, Integer receiveCount, Integer completeCount, Integer rollbackCount) {

        String timeStr = DateUtil.format(restLog.getCreatedAt(), "yyyy年MM月dd日HH：mm分");
        String reason = restLog.getSwitchReason();
        if (ObjectUtil.isEmpty(reason)) {
            reason = "无理由休息";
        }

        int displayCount = ObjectUtil.defaultIfNull(restCount, 0);
        if (displayCount <= 0) {
            displayCount = 1;
        }

        int rc = ObjectUtil.defaultIfNull(receiveCount, 0);
        int cc = ObjectUtil.defaultIfNull(completeCount, 0);
        int rbc = ObjectUtil.defaultIfNull(rollbackCount, 0);

        // 强制休息：文案必须是 “因4次未处理工单导致系统强制为休息状态”
        if (reason.contains(REASON_FORCE_REST)) {
            return String.format(
                    "健管-%s%s因4次未处理工单导致系统强制为休息状态。截止本次调整状态时：接收工单：%d条，已完成工单：%d条，回滚工单：%d条。",
                    assistantName, timeStr, rc, cc, rbc
            );
        }


        // 其它情况：统一模板
        return String.format(
                "健管-%s%s第%d次调为休息状态，调整原因：%s。截止本次调整状态时：接收工单：%d条，已完成工单：%d条，回滚工单：%d条。",
                assistantName, timeStr, displayCount, reason, rc, cc, rbc
        );
    }


    private void sendWeCom(String body) {
        ConstructionAlarmRequest req = new ConstructionAlarmRequest();
        req.setMessageBody(body);
        systemAlarmApi.sendPushSystemAlarm(req);
    }

    /**
     * 查健管展示名
     */
    private String getAssistantDisplayName(Long ucAssistantId, DaDoctorAssistantVO daDoctorAssistant) {
        if (daDoctorAssistant != null && ObjectUtil.isNotEmpty(daDoctorAssistant.getRealName())) {
            return daDoctorAssistant.getRealName();
        }
        return String.valueOf(ucAssistantId);
    }

    /**
     * 从健管信息中拿
     */
    private String getErpSn(DaDoctorAssistantVO daDoctorAssistant) {
        if (daDoctorAssistant == null) {
            return null;
        }
        return ObjectUtil.isNotEmpty(daDoctorAssistant.getErpId()) ? daDoctorAssistant.getErpId() : null;
    }



    @Override
    public void asyncPushDaShiftStatusRestTime(Long ucUserId) {
        try {
            // CompletableFuture.supplyAsync(() -> this.pushDaShiftStatusRestTime(ucUserId));
            this.pushDaShiftStatusRestTime(ucUserId);
        } catch (Exception e) {
            log.warn("asyncPushDaShiftStatusRestTime error, ucUserId: {}", ucUserId, e);
        }
    }

    @Override
    public Integer getScheduledRestCount(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        // 今天调为休息次数
        Date todayStart = DateUtil.beginOfDay(new Date());
        Date todayEnd = DateUtil.endOfDay(new Date());
        return daShiftStatusLogMapper.countTodayRest(ucUserId, todayStart, todayEnd);
    }

}
