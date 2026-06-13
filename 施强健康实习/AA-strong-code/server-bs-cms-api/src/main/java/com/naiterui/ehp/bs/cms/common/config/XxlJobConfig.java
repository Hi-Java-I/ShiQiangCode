package com.naiterui.ehp.bs.cms.common.config;

import com.naiterui.ehp.bs.cms.modules.active.job.ActiveJob;
import com.naiterui.ehp.bs.cms.modules.dataCenter.job.BannerJob;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.job.DoctorLabelJob;
import com.naiterui.ehp.bs.cms.modules.evaluation.job.AutoEvaluationJob;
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
    public DoctorLabelJob startDoctorLabelJob() {
        return new DoctorLabelJob();
    }

    @Bean
    public BannerJob pollingBannerStatus() {
        return new BannerJob();
    }

    @Bean
    public ActiveJob startActiveJob(){
        return new ActiveJob();
    }

//    @Bean
//    public EvaluationJob startEvaluationJob(){
//        return new EvaluationJob();
//    }

    @Bean
    public AutoEvaluationJob autoEvaluation(){
        return new AutoEvaluationJob();
    }
}