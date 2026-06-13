package cn.strong.letao.work.order.facade;

import cn.strong.common.base.Result;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.utils.Asserts;
import cn.strong.erp.query.remote.api.StructureRemoteApi;
import cn.strong.leke.common.utils.BeanUtils;
import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.order.config.UserDeptListConfig;
import cn.strong.letao.work.order.constants.BdManagerDeptWorkOrderStatTimeSection;
import cn.strong.letao.work.order.constants.UserTypeEnum;
import cn.strong.letao.work.order.constants.WorkOrderErrorCodeEnum;
import cn.strong.letao.work.order.constants.WorkorderStatTimeSectionConfigBusinessEnum;
import cn.strong.letao.work.order.model.WorkorderStatTimeSectionConfig;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDurationDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.response.BdManagerDeptWorkStatResponse;
import cn.strong.letao.work.order.model.response.BdWorkOrderStatResponse;
import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.model.stat.WorkOrderDurationDayWeekMonthStat;
import cn.strong.letao.work.order.service.statistics.WorkOrderUserService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.model.auth.BaseUserInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: dongzhengbei
 * @since: 2022.07.20 17:50
 */
@Slf4j
@Component
public class WorkOrderStatFacade {

    @Resource
    private WorkorderStatTimeSectionConfigFacade statTimeSectionConfigFacade;
    @Resource
    private WorkOrderDayWeekMonthStatFacade dayWeekMonthStatFacade;
    @Resource
    private WorkOrderDurationDayWeekMonthStatFacade durationDayWeekMonthStatFacade;

    @DubboReference
    private StructureRemoteApi structureRemoteApi;

    @Resource
    private WorkOrderUserService workOrderUserService;

    @Resource
    private UserDeptListConfig userDeptListConfig;

    public Result<BdManagerDeptWorkStatResponse> statBdManagerWorkOrder(Integer type, BaseUserInfo userInfo) {
        BdManagerDeptWorkStatResponse response = new BdManagerDeptWorkStatResponse();
        //2.获取统计时间（根据type获取当月初一/周一/当天 yyyyMMdd）
        Date statDate = calStatDateByType(type);
        //------工单状态统计
        //3.根据部门id列表（用户id——in）+时间类型+统计时间+用户类型（固定2）查询获取统计数据列表
        WorkOrderDayWeekMonthStatQueryRequest query = new WorkOrderDayWeekMonthStatQueryRequest();
        query.setStatDate(statDate);
        query.setStatType(type);
        query.setUserType(UserTypeEnum.DEPT.getCode());

        List<Long> allDeptUserIds = userDeptListConfig.getAllDeptUserIds();

        if (CollectionUtils.isNotEmpty(allDeptUserIds) && allDeptUserIds.contains(userInfo.getUserId())) {

        } else {
            // 上面是获取组织架构的部门ID列表，实际需要获取该用户管理的部门ID列表
            Set<Long> depIds = workOrderUserService.getUserControlDeptIds(userInfo);

            if (CollectionUtils.isEmpty(depIds)) {
                return Result.ok(response);
            }
            query.setUserIds(new ArrayList<>(depIds));
        }

        BdWorkOrderStatResponse states = stateStat(query);
        response.getState().setProcessed(states.getProcessed());
        response.getState().setInvalid(states.getInvalid());
        response.getState().setFinished(states.getFinished());
        //------工单时间区间统计
        //5.根据business_id业务类型（本期固定1）获取区间配置信息
        response.setProcessTime(durationStat(query));
        return Result.ok(response);
    }

    public List<BdManagerDeptWorkStatResponse.ProcessTimeStatResponse> durationStat(WorkOrderDayWeekMonthStatQueryRequest query) {
        List<WorkorderStatTimeSectionConfig> configs = statTimeSectionConfigFacade.findBusinessSectionConfig(WorkorderStatTimeSectionConfigBusinessEnum.HUIHUI_PRIVATECHAT.getCode());
        //6.根据部门id列表（用户id——in）+时间类型+统计时间+用户类型（固定2） + 工单区间id 查询获取统计数据列表
        WorkOrderDurationDayWeekMonthStatQueryRequest queryRequest = new WorkOrderDurationDayWeekMonthStatQueryRequest();
        BeanUtils.copyProperties(queryRequest, query);
        queryRequest.setSectionIds(configs.parallelStream().map(WorkorderStatTimeSectionConfig::getId).collect(Collectors.toList()));
        List<WorkOrderDurationDayWeekMonthStat> timeList = durationDayWeekMonthStatFacade.findSectionTimeList(queryRequest);
        //7.根据工单区间id分组求和
        Map<Long, Integer> timeRes = timeList.parallelStream()
                .collect(Collectors.groupingBy(WorkOrderDurationDayWeekMonthStat::getSectionId,
                        Collectors.summingInt(WorkOrderDurationDayWeekMonthStat::getWorkOrderCnt)));
        //8.根据区间配置信息，转换response
        return configs.parallelStream().map(config->{
            BdManagerDeptWorkStatResponse.ProcessTimeStatResponse res = new BdManagerDeptWorkStatResponse.ProcessTimeStatResponse();
            res.setNum(Optional.ofNullable(timeRes.get(config.getId())).orElse(0));
            res.setSectionName(config.getSectionName());
            return res;
        }).collect(Collectors.toList());
    }

    private Date calStatDateByType(Integer type) {
        BdManagerDeptWorkOrderStatTimeSection section = BaseCode.getByCode(BdManagerDeptWorkOrderStatTimeSection.class, type);
        Asserts.notNull(section, "统计时间类型不存在");
        switch (section) {
            case TODAY:
                return DateUtil.getDayStartTime(new Date());
            case THIS_WEEK:
                return DateUtil.getBeginDayOfWeek();
            case THIS_MONTH:
                return DateUtil.getBeginDayOfMonthByDate(new Date());
            default:
                throw new BusinessRequestException(WorkOrderErrorCodeEnum.DEFAULT);
        }
    }

    public Result<BdWorkOrderStatResponse> statBdWorkOrder(Integer type, BaseUserInfo userInfo) {
        //1.获取统计时间（根据type获取当月初一/周一/当天 yyyyMMdd）
        Date statDate = calStatDateByType(type);
        //2.根据用户id+时间类型+统计时间+用户类型（固定1）查询获取统计数据
        WorkOrderDayWeekMonthStatQueryRequest query = new WorkOrderDayWeekMonthStatQueryRequest();
        query.setStatDate(statDate);
        query.setStatType(type);
        List<Long> allDeptUserIds = userDeptListConfig.getAllDeptUserIds();
        List<Long> deptUserIds = userDeptListConfig.getDeptUserIds();
        if (CollectionUtils.isNotEmpty(allDeptUserIds) && allDeptUserIds.contains(userInfo.getUserId())) {
            query.setUserType(UserTypeEnum.DEPT.getCode());
        }  else if (CollectionUtils.isNotEmpty(deptUserIds) && deptUserIds.contains(userInfo.getUserId())) {
            Set<Long> userControlDeptIds = workOrderUserService.getUserControlDeptIds(userInfo);
            if (cn.strong.common.utils.CollectionUtils.isEmpty(userControlDeptIds)) {
                log.warn("getUserControlDeptIds failed, userInfo={}", userInfo);
                return Result.ok(new BdWorkOrderStatResponse());
            }

            query.setUserType(UserTypeEnum.DEPT.getCode());
            query.setUserIds(Lists.newArrayList(userControlDeptIds));
        } else {
            query.setUserType(UserTypeEnum.SELF.getCode());
            query.setUserIds(Collections.singletonList(userInfo.getUserId()));
        }
        return Result.ok(stateStat(query));
    }

    private BdWorkOrderStatResponse stateStat(WorkOrderDayWeekMonthStatQueryRequest query) {
        BdWorkOrderStatResponse response = new BdWorkOrderStatResponse();
        List<WorkOrderDayWeekMonthStat> stateList = dayWeekMonthStatFacade.findDateStatList(query);
        if(CollectionUtils.isNotEmpty(stateList)) {
            //4.对不同工单状态的数量求和
            response.setProcessed(stateList.parallelStream().mapToInt(e -> e.getPendingWorkOrderCntCreated() + e.getProcessingWorkOrderCnt()).sum());
            response.setFinished(stateList.parallelStream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCntCreated).sum());
            response.setInvalid(stateList.parallelStream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidWorkOrderCntCreated).sum());
        }
        return response;
    }

}
