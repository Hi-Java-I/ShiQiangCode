package com.drstrong.health.assistant.config;

import com.drstrong.health.assistant.job.*;
import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class XxlJobConfig {
    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    @Value("${xxl.job.accessToken}")
    private String accessToken;

    @Value("${xxl.job.executor.appname}")
    private String appname;

    @Value("${xxl.job.executor.address}")
    private String address;

    @Value("${xxl.job.executor.ip}")
    private String ip;

    @Value("${xxl.job.executor.port}")
    private int port;

    @Value("${xxl.job.executor.logpath}")
    private String logPath;

    @Value("${xxl.job.executor.logretentiondays}")
    private int logRetentionDays;

    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        log.info(">>>>>>>>>>> xxl-job config init.");
        XxlJobSpringExecutor xxlJobSpringExecutor = new XxlJobSpringExecutor();
        xxlJobSpringExecutor.setAdminAddresses(adminAddresses);
        xxlJobSpringExecutor.setAppname(appname);
        xxlJobSpringExecutor.setAddress(address);
        xxlJobSpringExecutor.setIp(ip);
        xxlJobSpringExecutor.setPort(port);
        xxlJobSpringExecutor.setAccessToken(accessToken);
        xxlJobSpringExecutor.setLogPath(logPath);
        xxlJobSpringExecutor.setLogRetentionDays(logRetentionDays);
        return xxlJobSpringExecutor;
    }

    /**
     * 每隔10分钟分配一次工单
     */
    @Bean
    public AllotWorkOrderJob startAllotWorkOrder() {
        return new AllotWorkOrderJob();
    }

    @Bean
    public PrivateRecordJob startPrivateRecordJob() {
        return new PrivateRecordJob();
    }

    @Bean
    public ClearPastScheduleUnReadCountJob startClearPastScheduleUnReadCountJob() {
        return new ClearPastScheduleUnReadCountJob();
    }

    @Bean
    public ReminderCreateEventJob startReminderCreateEventJob() {
        return new ReminderCreateEventJob();
    }

    @Bean
    public ToBeReceivedCreateEventJob startToBeReceivedCreateEventJob() {
        return new ToBeReceivedCreateEventJob();
    }

    @Bean
    public CureReserveCreateEventJob startCureReserveCreateEventJob() {
        return new CureReserveCreateEventJob();
    }

    @Bean
    public LeTaoScheduleCountMsgJob startLeTaoScheduleCountMsgJob() {
        return new LeTaoScheduleCountMsgJob();
    }

    @Bean
    public WorkerOrderJob startWorkerOrderStatusChangeJob() {
        return new WorkerOrderJob();
    }

    @Bean
    public OpenReservationCreateEventJob startOpenReservationCreateEventJob() {
        return new OpenReservationCreateEventJob();
    }

    @Bean
    public TomorrowClinicCreateEventJob startTomorrowClinicCreateEventJob() {
        return new TomorrowClinicCreateEventJob();
    }

    @Bean
    public ReserveNotCompletedCreateEventJob reserveNotCompletedCreateEventJob() {
        return new ReserveNotCompletedCreateEventJob();
    }

    @Bean
    public FollowupDateUnConfirmCreateEventJob followupDateUnConfirmCreateEventJob() {
        return new FollowupDateUnConfirmCreateEventJob();
    }

    @Bean
    public FollowupTrackCreateEventJob followupTrackCreateEventJob() {
        return new FollowupTrackCreateEventJob();
    }

    @Bean
    public EffectivenessEvalCreateEventJob effectivenessEvalCreateEventJob() {
        return new EffectivenessEvalCreateEventJob();
    }

    @Bean
    public InvalidWorkOrderJob invalidWorkOrderJob() {
        return new InvalidWorkOrderJob();
    }

//    @Bean
//    public EffectiveScanCodeCreateEventJob effectiveScanCodeCreateEventJob() {
//        return new EffectiveScanCodeCreateEventJob();
//    }

    @Bean
    public SupplementMedicalRecordCreateEventJob supplementMedicalRecordCreateEventJob() {
        return new SupplementMedicalRecordCreateEventJob();
    }

    @Bean
    public FollowUpRemindDealBeforeNoEffectJob followUpRemindDealBeforeNoEffectJob() {
        return new FollowUpRemindDealBeforeNoEffectJob();
    }

    @Bean
    public FollowUpRemindCreateDaOrderJob followUpRemindCreateDaOrderJob() {
        return new FollowUpRemindCreateDaOrderJob();
    }

    @Bean
    public NewFollowUpPlanCardSendEventJob newFollowUpPlanCardSendEventJob() {
        return new NewFollowUpPlanCardSendEventJob();
    }

    @Bean
    public HospitalFollowupWorkOrderEventJob hospitalFollowupWorkOrderEventJob() {
        return new HospitalFollowupWorkOrderEventJob();
    }
}