package com.drstrong.health.assistant.strategy.warnPush;

import com.drstrong.health.assistant.dao.DwsWorkOrderCalculateResultDetailDao;
import com.drstrong.health.assistant.dao.NewAdsManagePerformanceDayStatDao;
import com.drstrong.health.assistant.feign.pro.DaDoctorAssistantFeignPlus;
import com.drstrong.health.assistant.model.response.WorkOrderStatisticsVO;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chuangyin
 * @date 2025/12/19 10:35
 * @description 健管工单处理情况
 */
@Slf4j
@Component
public class WorkOrderCountPushStrategy implements HealthManagePushStrategy {
    @Resource
    private DwsWorkOrderCalculateResultDetailDao dwsWorkOrderCalculateResultDetailDao;

    @Resource
    private SystemAlarmApi systemAlarmApi;

    @Resource
    private NewAdsManagePerformanceDayStatDao newAdsManagePerformanceDayStatDao;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Value
    private String

    @Override
    public void pushHealthManageWarn() {
        try {
            log.info("开始执行健管工单处理情况推送");

            // 获取今日开始时间和当前时间
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            LocalDateTime now = LocalDateTime.now();

            String todayStartStr = todayStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String nowStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // 1. 处理工单（点击处理）统计
            int todayNewHandleCount = dwsWorkOrderCalculateResultDetailDao.countHandleWorkOrderNewToday(todayStartStr, nowStr);
            int rollbackHandleCount = dwsWorkOrderCalculateResultDetailDao.countHandleWorkOrderFromRollback(todayStartStr, nowStr);
            int totalHandleCount = todayNewHandleCount + rollbackHandleCount;

            // 2. 回滚工单统计
            int todayNewRollbackCount = dwsWorkOrderCalculateResultDetailDao.countRollbackNewToday(todayStartStr, nowStr);
            int beforeYesterdayRollbackCount = dwsWorkOrderCalculateResultDetailDao.countRollbackBeforeYesterday(todayStartStr, nowStr);
            int totalRollbackCount = todayNewRollbackCount + beforeYesterdayRollbackCount;

            // 3. 未分配工单统计
            int todayNewUnassignedCount = dwsWorkOrderCalculateResultDetailDao.countUnassignedNewToday(todayStartStr, nowStr);
            int beforeYesterdayUnassignedCount = dwsWorkOrderCalculateResultDetailDao.countUnassignedBeforeYesterday(todayStartStr);
            int totalUnassignedCount = todayNewUnassignedCount + beforeYesterdayUnassignedCount;

            // 4. 已完成工单统计
            int todayNewCompleteCount = dwsWorkOrderCalculateResultDetailDao.countCompleteNewToday(todayStartStr, nowStr);
            int beforeYesterdayCompleteCount = dwsWorkOrderCalculateResultDetailDao.countCompleteBeforeYesterday(todayStartStr, nowStr);
            int totalCompleteCount = todayNewCompleteCount + beforeYesterdayCompleteCount;

            // 5. 健管完成工单排名
            List<String> healthManagerErpSns = dwsWorkOrderCalculateResultDetailDao.getAllHealthManagerUserIds(todayStartStr, nowStr);
            List<WorkOrderRankVO> rankList = new ArrayList<>();

            if (!CollectionUtils.isEmpty(healthManagerErpSns)) {
                // 获取健管人员信息（通过erpSn批量获取）
                List<DaDoctorAssistantVO> assistantList = daDoctorAssistantFeignPlus.batchSelectByErpIdList(healthManagerErpSns);
                Map<String, String> erpSnToNameMap = new HashMap<>();
                if (!CollectionUtils.isEmpty(assistantList)) {
                    erpSnToNameMap = assistantList.stream()
                            .filter(assistant -> assistant.getErpId() != null)
                            .collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, DaDoctorAssistantVO::getRealName, (k1, k2) -> k1));
                }

                Date startDate = java.sql.Timestamp.valueOf(todayStart);
                Date endDate = java.sql.Timestamp.valueOf(now);

                // 批量查询所有健管人员的工单统计数据（一次性查询，避免循环三次）
                List<WorkOrderStatisticsVO> statisticsList = dwsWorkOrderCalculateResultDetailDao.batchCountWorkOrderStatistics(startDate, endDate);
                Map<String, WorkOrderStatisticsVO> erpSnToStatisticsMap = new HashMap<>();
                if (!CollectionUtils.isEmpty(statisticsList)) {
                    erpSnToStatisticsMap = statisticsList.stream()
                            .filter(stat -> stat.getErpSn() != null && !stat.getErpSn().isEmpty())
                            .collect(Collectors.toMap(WorkOrderStatisticsVO::getErpSn, stat -> stat, (k1, k2) -> k1));
                }

                // 构建排名列表
                for (String erpSn : healthManagerErpSns) {
                    if (erpSn == null || erpSn.isEmpty()) {
                        continue;
                    }

                    // 从批量查询结果中获取统计数据
                    WorkOrderStatisticsVO statistics = erpSnToStatisticsMap.get(erpSn);
                    Integer completeCount = statistics != null && statistics.getCompleteCount() != null ? statistics.getCompleteCount() : 0;
                    Integer handleCount = statistics != null && statistics.getHandleCount() != null ? statistics.getHandleCount() : 0;
                    Integer rollbackCount = statistics != null && statistics.getRollbackCount() != null ? statistics.getRollbackCount() : 0;

                    // 获取姓名
                    String name = erpSnToNameMap.getOrDefault(erpSn, "未知");

                    WorkOrderRankVO rankVO = new WorkOrderRankVO();
                    rankVO.setName(name);
                    rankVO.setCompleteCount(completeCount);
                    rankVO.setHandleCount(handleCount);
                    rankVO.setRollbackCount(rollbackCount);
                    rankList.add(rankVO);
                }

                // 按已完成数量降序排序，完成数相同则随机排序
                rankList.sort((a, b) -> {
                    int completeCompare = Integer.compare(b.getCompleteCount(), a.getCompleteCount());
                    if (completeCompare != 0) {
                        return completeCompare;
                    }
                    // 完成数相同，随机排序
                    return (int)(Math.random() * 3) - 1; // 返回 -1, 0, 或 1
                });
            }

            // 构建基础消息内容
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy年MM月dd日"));
            StringBuilder baseContent = new StringBuilder();
            baseContent.append(today).append("健管数据").append("\n");
            baseContent.append("健管工单处理情况").append("\n");
            baseContent.append("1、处理工单（点击处理）").append(totalHandleCount).append("条（新分配").append(todayNewHandleCount)
                    .append("条+回滚分配").append(rollbackHandleCount).append("条）").append("\n");
            baseContent.append("2、回滚工单").append(totalRollbackCount).append("条（当日新").append(todayNewRollbackCount)
                    .append("条+昨日以前回滚").append(beforeYesterdayRollbackCount).append("条）").append("\n");
            baseContent.append("3、未分配工单").append(totalUnassignedCount).append("条（当日新").append(todayNewUnassignedCount)
                    .append("条+昨日以前回滚").append(beforeYesterdayUnassignedCount).append("条）").append("\n");
            baseContent.append("4、已完成工单").append(totalCompleteCount).append("条（当日新").append(todayNewCompleteCount)
                    .append("条+昨日以前回滚").append(beforeYesterdayCompleteCount).append("条）").append("\n");
            baseContent.append("5、健管完成工单排名：").append("\n");

            // 如果排行榜超过20条，分批发送
            int batchSize = 20;
            String[] rankNames = {"第一名", "第二名", "第三名", "第四名", "第五名", "第六名", "第七名", "第八名", "第九名", "第十名"};
            
            if (rankList.size() <= batchSize) {
                // 不超过20条，直接发送
                StringBuilder content = new StringBuilder(baseContent);
                for (int i = 0; i < rankList.size(); i++) {
                    WorkOrderRankVO rankVO = rankList.get(i);
                    String rankName = i < rankNames.length ? rankNames[i] : "第" + (i + 1) + "名";
                    content.append(rankName).append("：").append(rankVO.getName()).append("：已完成")
                            .append(rankVO.getCompleteCount()).append("条、处理").append(rankVO.getHandleCount())
                            .append("条、回滚").append(rankVO.getRollbackCount()).append("条").append("\n");
                }
                
                ConstructionAlarmRequest constructionAlarmRequest = new ConstructionAlarmRequest();
                constructionAlarmRequest.setMessageBody(content.toString());
                systemAlarmApi.sendPushSystemAlarm(constructionAlarmRequest);
                log.info("健管工单处理情况推送完成，内容：{}", content.toString());
            } else {
                // 超过20条，分批发送
                int totalBatches = (rankList.size() + batchSize - 1) / batchSize;
                for (int batch = 0; batch < totalBatches; batch++) {
                    int start = batch * batchSize;
                    int end = Math.min(start + batchSize, rankList.size());
                    
                    StringBuilder content = new StringBuilder(baseContent);
                    if (totalBatches > 1) {
                        content.append("（第").append(batch + 1).append("批/共").append(totalBatches).append("批）").append("\n");
                    }
                    
                    for (int i = start; i < end; i++) {
                        WorkOrderRankVO rankVO = rankList.get(i);
                        String rankName = i < rankNames.length ? rankNames[i] : "第" + (i + 1) + "名";
                        content.append(rankName).append("：").append(rankVO.getName()).append("：已完成")
                                .append(rankVO.getCompleteCount()).append("条、处理").append(rankVO.getHandleCount())
                                .append("条、回滚").append(rankVO.getRollbackCount()).append("条").append("\n");
                    }
                    
                    ConstructionAlarmRequest constructionAlarmRequest = new ConstructionAlarmRequest();
                    constructionAlarmRequest.setMessageBody(content.toString());
                    systemAlarmApi.sendPushSystemAlarm(constructionAlarmRequest);
                    log.info("健管工单处理情况推送完成（第{}批/共{}批），内容：{}", batch + 1, totalBatches, content.toString());
                }
            }
        } catch (Exception e) {
            log.error("健管工单处理情况推送失败", e);
        }
    }


    @Override
    public String getStrategyName() {
        return "健管工单处理情况";
    }

    @Override
    public int order() {
        return 1;
    }

    /**
     * 工单排名VO
     */
    private static class WorkOrderRankVO {
        private String name;
        private int completeCount;
        private int handleCount;
        private int rollbackCount;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCompleteCount() {
            return completeCount;
        }

        public void setCompleteCount(int completeCount) {
            this.completeCount = completeCount;
        }

        public int getHandleCount() {
            return handleCount;
        }

        public void setHandleCount(int handleCount) {
            this.handleCount = handleCount;
        }

        public int getRollbackCount() {
            return rollbackCount;
        }

        public void setRollbackCount(int rollbackCount) {
            this.rollbackCount = rollbackCount;
        }
    }
}
