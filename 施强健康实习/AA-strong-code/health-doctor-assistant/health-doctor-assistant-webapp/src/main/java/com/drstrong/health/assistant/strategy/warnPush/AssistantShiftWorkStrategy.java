package com.drstrong.health.assistant.strategy.warnPush;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.assistant.dao.DaShiftStatusLogMapper;
import com.drstrong.health.assistant.dao.DwsWorkOrderCalculateResultDetailDao;
import com.drstrong.health.assistant.dto.HealthManageShiftWarnItemDTO;
import com.drstrong.health.assistant.model.dto.RollbackRestEventRowDTO;
import com.drstrong.health.assistant.dto.ShiftStatusChangeRowDTO;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.message.model.request.ConstructionAlarmRequest;
import com.drstrong.health.message.remote.api.systemAlarm.SystemAlarmApi;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static jodd.time.TimeUtil.toDate;

@Slf4j
@Component
public class AssistantShiftWorkStrategy implements HealthManagePushStrategy {

    private static final Integer REST_STATUS = 1;
    private static final Integer MANUAL_SWITCH_TYPE = 1;

    private static final String REASON_LOGOUT_KEYWORD = "退出登陆";
    private static final String REASON_UNHANDLED_KEYWORD = "多次分配未处理";

    @Resource
    private DaShiftStatusLogMapper daShiftStatusLogMapper;

    @Resource
    private DwsWorkOrderCalculateResultDetailDao dwsWorkOrderCalculateResultDetailDao;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private SystemAlarmApi systemAlarmApi;

    @Override
    public void pushHealthManageWarn() {
        LocalDate today = LocalDate.now();
        Date windowStart = toDate(LocalDateTime.of(today, LocalTime.of(8, 30)));
        Date windowEnd = toDate(LocalDateTime.of(today, LocalTime.of(22, 25)));

        // 1) MySQL：捞状态变化+原因命中（一次）
        List<ShiftStatusChangeRowDTO> changeRows = daShiftStatusLogMapper.selectShiftStatusChanges(windowStart, windowEnd);
        if (CollectionUtils.isEmpty(changeRows)) {
            sendWeCom(buildEmptyMessageBody());
            return;
        }

        // 2) 按人分组（SQL 已排序）
        Map<Long, List<ShiftStatusChangeRowDTO>> byUser = changeRows.stream().filter(x -> x != null && x.getUcUserId() != null).collect(Collectors.groupingBy(ShiftStatusChangeRowDTO::getUcUserId, LinkedHashMap::new, Collectors.toList()));
        if (byUser.isEmpty()) {
            sendWeCom(buildEmptyMessageBody());
            return;
        }

        // 3) 批量查姓名（逻辑不动），并拿 erpId 作为 erpSn
        Map<Long, DaDoctorAssistantVO> assistantMap = queryAssistantMap(byUser.keySet());

        // 4) 准备本次涉及到的 erpSnList（去重、去空）
        Set<String> erpSnSet = new HashSet<>();
        for (Long ucUserId : byUser.keySet()) {
            DaDoctorAssistantVO vo = assistantMap.get(ucUserId);
            if (vo != null && StringUtils.hasText(vo.getErpId())) {
                erpSnSet.add(vo.getErpId());
            }
        }
        List<String> erpSnList = new ArrayList<>(erpSnSet);

        // 5) ClickHouse：一次性拉取窗口内所有“休息回滚”事件
        Map<String, List<Long>> rollbackTimeByErpSn = Collections.emptyMap();
        if (!erpSnList.isEmpty()) {
            List<RollbackRestEventRowDTO> events = dwsWorkOrderCalculateResultDetailDao.listRollbackRestEvents(windowStart, windowEnd, erpSnList);
            rollbackTimeByErpSn = buildRollbackTimeIndex(events);
        }

        // 6) 逐个监管：构造区间 + 二分统计回滚
        List<HealthManageShiftWarnItemDTO> result = new ArrayList<>();

        for (Map.Entry<Long, List<ShiftStatusChangeRowDTO>> entry : byUser.entrySet()) {
            Long ucUserId = entry.getKey();
            List<ShiftStatusChangeRowDTO> logs = entry.getValue();
            if (CollectionUtils.isEmpty(logs)) {
                continue;
            }

            DaDoctorAssistantVO assistant = assistantMap.get(ucUserId);
            String realName = (assistant != null && StringUtils.hasText(assistant.getRealName())) ? assistant.getRealName() : String.valueOf(ucUserId);
            String erpSn = (assistant != null && StringUtils.hasText(assistant.getErpId())) ? assistant.getErpId() : null;

            int manualRestCount = 0;
            int logoutCount = 0;
            int unhandledCount = 0;

            // 括号里的区间回滚（按：人为切休息 / 退出登陆 / 多次未处理 三种 start）
            List<Integer> rollbackPerIntervals = new ArrayList<>();
            Date currentRestStart = null;

            for (ShiftStatusChangeRowDTO row : logs) {
                Integer from = row.getOriginalShiftStatus();
                Integer to = row.getCurrentShiftStatus();
                Date createdAt = row.getCreatedAt();
                String reason = row.getSwitchReason();
                Integer switchShiftType = row.getSwitchShiftType();

                boolean enterRest = REST_STATUS.equals(to) && !REST_STATUS.equals(from);
                boolean exitRest  = REST_STATUS.equals(from) && !REST_STATUS.equals(to);

                boolean hitLogout = StringUtils.hasText(reason) && reason.contains(REASON_LOGOUT_KEYWORD);
                boolean hitUnhandled = StringUtils.hasText(reason) && reason.contains(REASON_UNHANDLED_KEYWORD);

                // 调整次数：原因命中就+1
                if (hitLogout) {
                    logoutCount++;
                }
                if (hitUnhandled) {
                    unhandledCount++;
                }

                // 调整次数：人为切到休息才+1
                boolean manualEnterRest = enterRest && MANUAL_SWITCH_TYPE.equals(switchShiftType);
                if (manualEnterRest) {
                    manualRestCount++;
                }

                boolean startInterval = manualEnterRest || (hitLogout && REST_STATUS.equals(to)) || (hitUnhandled && REST_STATUS.equals(to));
                if (startInterval) {
                    // 避免重叠：如果上段还没闭合，先闭合到当前时刻
                    if (currentRestStart != null) {
                        rollbackPerIntervals.add(countByIndex(rollbackTimeByErpSn, erpSn, currentRestStart, createdAt));
                    }
                    currentRestStart = createdAt;
                }

                // 区间结束：只要当前有区间，遇到离开休息就闭合
                if (exitRest && currentRestStart != null) {
                    rollbackPerIntervals.add(countByIndex(rollbackTimeByErpSn, erpSn, currentRestStart, createdAt));
                    currentRestStart = null;
                }
            }

            // 最后一段没结束：闭合到窗口结束
            if (currentRestStart != null) {
                rollbackPerIntervals.add(countByIndex(rollbackTimeByErpSn, erpSn, currentRestStart, windowEnd));
            }

            int adjustCount = manualRestCount + logoutCount + unhandledCount;
            if (adjustCount <= 0) {
                continue;
            }

            int rollbackTotal = sumIntList(rollbackPerIntervals);

            HealthManageShiftWarnItemDTO dto = new HealthManageShiftWarnItemDTO();
            dto.setUcUserId(ucUserId);
            dto.setRealName(realName);
            dto.setRestAdjustCount(adjustCount);
            dto.setRollbackCountPerRest(rollbackPerIntervals);
            dto.setRollbackTotalCount(rollbackTotal);
            result.add(dto);
        }

        if (result.isEmpty()) {
            sendWeCom(buildEmptyMessageBody());
            return;
        }

        result.sort(Comparator.comparingInt(HealthManageShiftWarnItemDTO::getRollbackTotalCount).reversed().thenComparingInt(HealthManageShiftWarnItemDTO::getRestAdjustCount).reversed());
        sendWeCom(buildMessageBody(result));
    }

    @Override
    public String getStrategyName() {
        return "健管坐班情况预警推送策略";
    }

    @Override
    public int order() {
        return 3;
    }

    // ================== 归因索引构建 ==================

    private Map<String, List<Long>> buildRollbackTimeIndex(List<RollbackRestEventRowDTO> events) {
        if (CollectionUtils.isEmpty(events)) {
            return Collections.emptyMap();
        }
        Map<String, List<Long>> map = new HashMap<String, List<Long>>();
        for (RollbackRestEventRowDTO e : events) {
            if (e == null || !StringUtils.hasText(e.getErpSn()) || e.getEventTime() == null) {
                continue;
            }
            List<Long> list = map.get(e.getErpSn());
            if (list == null) {
                list = new ArrayList<Long>();
                map.put(e.getErpSn(), list);
            }
            list.add(e.getEventTime().getTime());
        }
        // 每个 erpSn 的时间升序，便于二分计数
        for (List<Long> list : map.values()) {
            Collections.sort(list);
        }
        return map;
    }

    private int countByIndex(Map<String, List<Long>> rollbackTimeByErpSn, String erpSn, Date start, Date end) {
        if (!StringUtils.hasText(erpSn) || start == null || end == null) {
            return 0;
        }
        List<Long> times = rollbackTimeByErpSn.get(erpSn);
        if (times == null || times.isEmpty()) {
            return 0;
        }
        long s = start.getTime();
        long e = end.getTime();
        if (e <= s) {
            return 0;
        }
        int left = lowerBound(times, s);
        int right = lowerBound(times, e);
        return Math.max(0, right - left);
    }

    private int lowerBound(List<Long> arr, long target) {
        int l = 0, r = arr.size();
        while (l < r) {
            int m = (l + r) >>> 1;
            if (arr.get(m) >= target) {
                r = m;
            } else {
                l = m + 1;
            }
        }
        return l;
    }

    private Map<Long, DaDoctorAssistantVO> queryAssistantMap(Set<Long> ucUserIds) {
        if (CollectionUtils.isEmpty(ucUserIds)) {
            return Collections.emptyMap();
        }
        List<DaDoctorAssistantVO> list = userFeignPlus.getDaUcUserInfoByIds(new ArrayList<Long>(ucUserIds));
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyMap();
        }
        Map<Long, DaDoctorAssistantVO> map = new HashMap<Long, DaDoctorAssistantVO>();
        for (DaDoctorAssistantVO v : list) {
            if (v != null && v.getUcUserId() != null) {
                map.put(v.getUcUserId(), v);
            }
        }
        return map;
    }

    private int sumIntList(List<Integer> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (Integer v : list) {
            sum += (v == null ? 0 : v);
        }
        return sum;
    }

    private String buildEmptyMessageBody() {
        return "健管坐班情况\n\n调整休息状态：0人。\n";
    }

    private String buildMessageBody(List<HealthManageShiftWarnItemDTO> items) {
        StringBuilder sb = new StringBuilder(2048);
        sb.append("健管坐班情况\n\n");
        sb.append("调整休息状态：").append(items.size()).append("人。\n\n");

        int idx = 1;
        for (HealthManageShiftWarnItemDTO item : items) {
            List<Integer> per = item.getRollbackCountPerRest();

            String perStr;
            if (per == null || per.isEmpty()) {
                perStr = "无";
            } else {
                perStr = per.stream().map(String::valueOf).collect(Collectors.joining("+"));
            }

            sb.append(idx++).append("、健管").append(item.getRealName())
                    .append("：调整").append(item.getRestAdjustCount()).append("次，回滚工单：")
                    .append(item.getRollbackTotalCount()).append("条（")
                    .append(perStr)
                    .append("）。\n");
        }
        return sb.toString();
    }

    private void sendWeCom(String body) {
        ConstructionAlarmRequest req = new ConstructionAlarmRequest();
        req.setMessageBody(body);
        systemAlarmApi.sendPushSystemAlarm(req);
    }
}
