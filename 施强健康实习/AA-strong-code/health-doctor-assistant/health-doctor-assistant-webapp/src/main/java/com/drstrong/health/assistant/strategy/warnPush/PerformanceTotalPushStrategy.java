package com.drstrong.health.assistant.strategy.warnPush;

import com.drstrong.health.assistant.dao.DwsWorkOrderCalculateResultDetailDao;
import com.drstrong.health.assistant.dao.NewAdsManagePerformanceDayStatDao;
import com.drstrong.health.assistant.dao.WorkOrderExcellentCaseMapper;
import com.drstrong.health.assistant.entity.NewAdsManagePerformanceDayStatEntity;
import com.drstrong.health.assistant.model.dto.HealthWarnPushDTO;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * @author chuangyin
 * @date 2025/12/19 10:40
 * @description 绩效金额/优秀案例数量推送
 */
@Slf4j
@Component
public class PerformanceTotalPushStrategy implements HealthManagePushStrategy {
    @Resource
    private DwsWorkOrderCalculateResultDetailDao dwsWorkOrderCalculateResultDetailDao;
    @Resource
    private WorkOrderExcellentCaseMapper workOrderExcellentCaseMapper;
    @Resource
    private SystemAlarmApi systemAlarmApi;

    @Resource
    private NewAdsManagePerformanceDayStatDao newAdsManagePerformanceDayStatDao;

    @Override
    public void pushHealthManageWarn() {
        HealthWarnPushDTO dto = new HealthWarnPushDTO();
        ConstructionAlarmRequest constructionAlarmRequest = new ConstructionAlarmRequest();
        String todayStart = LocalDate.now().toString();
        NewAdsManagePerformanceDayStatEntity stat = newAdsManagePerformanceDayStatDao.performanceStatisticsAmount(todayStart);

        if (stat == null) {
            stat = new NewAdsManagePerformanceDayStatEntity();
        }
        BigDecimal benefitSales = stat.getBenefitSales() == null ? BigDecimal.ZERO : stat.getBenefitSales();
        BigDecimal refundSales = stat.getRefundSales() == null ? BigDecimal.ZERO : stat.getRefundSales();
        Long excellentCaseCnt = stat.getExcellentCaseCnt() == null ? 0L : stat.getExcellentCaseCnt();
        dto.setExcellentCaseCount(excellentCaseCnt);
        BigDecimal benefitAmount = benefitSales.subtract(refundSales).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        dto.setBenefitAmount(benefitAmount);
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));

        String content = new StringBuilder()
                .append(today).append("健管数据").append("\n")
                .append("1、效益金额：")
                .append(dto.getBenefitAmount() == null ? "0.00" : dto.getBenefitAmount())
                .append(" 元").append("\n")
                .append("2、优秀案例：")
                .append(dto.getExcellentCaseCount() == null ? 0 : dto.getExcellentCaseCount())
                .append(" 个")
                .toString();

        constructionAlarmRequest.setMessageBody(content);
        systemAlarmApi.sendPushSystemAlarm(constructionAlarmRequest);

    }

    @Override
    public String getStrategyName() {
        return "绩效金额/优秀案例数量预警推送策略";
    }

    @Override
    public int order() {
        return 5;
    }
}
