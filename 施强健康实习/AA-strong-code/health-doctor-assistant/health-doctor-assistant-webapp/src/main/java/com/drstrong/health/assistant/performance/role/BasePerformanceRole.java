package com.drstrong.health.assistant.performance.role;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.entity.DaEffectivePointsWorkLog;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.service.DaEffectivePointsWorkLogService;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Objects;

import static com.drstrong.health.assistant.performance.role.WorkOrderPerformanceRoleContext.PERFORMANCE_ROLE_BEAN_NAME_PREFIX;

@Component
@Slf4j
public abstract class BasePerformanceRole implements InitializingBean, IPerformanceRole {

    @Resource
    protected DaEffectivePointsWorkLogService daEffectivePointsWorkLogService;

    @Resource
    protected WorkOrderEventParent workOrderEventParent;

    /**
     * 是否保存日志 1：是 0：不
     */
    @Value("${BasePerformanceRole.saveLog:1}")
    private Integer saveLog;

    @Override
    public void afterPropertiesSet() throws Exception {
        WorkOrderPerformanceRoleContext.register(PERFORMANCE_ROLE_BEAN_NAME_PREFIX+this.getClass().getName(),this);
    }

    @Override
    public boolean reachGoal(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Object... dataList) {
        return this.reachGoal(workCompleteMsg,info);
    }

    @Override
    public void saveLog(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Object... dataList) {
        if (saveLog != 1){
            return;
        }
        try {
            log.info("保存工单有效积分记录 workCompleteMsg:{} dataList:{}", JSONObject.toJSONString(workCompleteMsg),dataList);
            DaEffectivePointsWorkLog daEffectivePointsWorkLog = buildDaEffectivePointsWorkLog(workCompleteMsg, info, dataList);
            daEffectivePointsWorkLogService.save(daEffectivePointsWorkLog);
        }catch (Exception e){
            e.printStackTrace();
            log.error("保存工单有效积分记录失败 e:{}",e);
        }
    }


    protected DaEffectivePointsWorkLog buildDaEffectivePointsWorkLog(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        return DaEffectivePointsWorkLog.builder()
                .ucDoctorAssistantId(Objects.isNull(workCompleteMsg.getUcCompleteDoctorAssistantId()) ? 0L : workCompleteMsg.getUcCompleteDoctorAssistantId())
                .ucPatientId(Objects.isNull(info.getUcPatientId()) ? 0L : info.getUcPatientId())
                .doctorPatientGroupId(Objects.isNull(info.getDoctorPatientGroupId()) ? "" : info.getDoctorPatientGroupId())
                .assistantPatientGroupId(Objects.isNull(info.getAssistantPatientGroupId()) ? "" : info.getAssistantPatientGroupId())
                .erpId(Objects.isNull(info.getErpSn()) ? "" : info.getErpSn())
                .businessType(Objects.isNull(workCompleteMsg.getBusinessType()) ? 0 : workCompleteMsg.getBusinessType())
                .workOrderId(Objects.isNull(workCompleteMsg.getId()) ? 0L : workCompleteMsg.getId())
                .build();
    }


    protected DaEffectivePointsWorkLog buildDaEffectivePointsWorkLog(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Object... dataList) {
        DaEffectivePointsWorkLog daEffectivePointsWorkLog = buildDaEffectivePointsWorkLog(workCompleteMsg, info);
        StringBuilder clazzString = new StringBuilder();
        JSONArray jsonArray = new JSONArray();
        if (Objects.nonNull(dataList) && dataList.length > 0) {
            for (int i = 0; i < dataList.length; i++) {
                if (dataList[i] instanceof Collection) {
                    if (CollectionUtils.isEmpty((Collection<?>) dataList[i])){
                        break;
                    }
                    clazzString.append(dataList[i].getClass().getName());
                    clazzString.append("#");
                    clazzString.append(((Collection<?>) dataList[i]).toArray()[0].getClass().getName());
                } else {
                    clazzString.append(dataList[i].getClass().getName());
                }
                clazzString.append(",");
                jsonArray.add(dataList[i]);
            }
        }
        daEffectivePointsWorkLog.setReasonJavaClazz(clazzString.toString());
        daEffectivePointsWorkLog.setReason(jsonArray.toJSONString());
        daEffectivePointsWorkLog.setReasonType(this.getClass().getName());
        return daEffectivePointsWorkLog;
    }

}
