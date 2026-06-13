package cn.strong.letao.work.order.facade.statistics;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.leke.common.utils.BeanUtils;
import cn.strong.letao.work.order.config.UserDeptListConfig;
import cn.strong.letao.work.order.constants.TimeStatisticsEnum;
import cn.strong.letao.work.order.constants.UserTypeEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderErrorCodeEnum;
import cn.strong.letao.work.order.convert.WorkOrderDayWeekMonthStatConvert;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderStatTimeSectionConfig;
import cn.strong.letao.work.order.model.request.stat.HealthDeptWorkOrderStatReq;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.request.stat.WorkOrderDurationDayWeekMonthStatQueryRequest;
import cn.strong.letao.work.order.model.response.statistics.DailyWorkOrderResponse;
import cn.strong.letao.work.order.model.response.statistics.DeptWorkOrderStatResponse;
import cn.strong.letao.work.order.model.response.statistics.WorkOrderBusinessTypeStatResp;
import cn.strong.letao.work.order.model.response.statistics.WorkOrderMemberStatResp;
import cn.strong.letao.work.order.model.stat.WorkOrderDayWeekMonthStat;
import cn.strong.letao.work.order.model.stat.WorkOrderDurationDayWeekMonthStat;
import cn.strong.letao.work.order.service.WorkOrderDeptService;
import cn.strong.letao.work.order.service.WorkorderStatTimeSectionConfigService;
import cn.strong.letao.work.order.service.stat.WorkOrderDayWeekMonthStatService;
import cn.strong.letao.work.order.service.stat.WorkOrderDurationDayWeekMonthStatService;
import cn.strong.letao.work.order.service.statistics.WorkOrderUserService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.vo.statistics.*;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.TimeStatisticsEnum.*;

/**
 * 工单统计 功能服务
 *
 * @author Mars
 * @date 2022/9/22 23:28
 */
@Slf4j
@Component
public class WorkOrderStatisticsFacade {

    @Resource
    private WorkOrderUserService workOrderUserService;

    @Resource
    private WorkOrderDayWeekMonthStatService workOrderDayWeekMonthStatService;

    @Resource
    private WorkorderStatTimeSectionConfigService workorderStatTimeSectionConfigService;

    @Resource
    private WorkOrderDurationDayWeekMonthStatService workOrderDurationDayWeekMonthStatService;

    @Resource
    private ThreadPoolExecutor dtpExecutor1;

    @Resource
    private UserSelectFacade userSelectFacade;

    @Value("#{'${letao.selfData.erpRoles:1,3}'.split(',')}")
    private List<Integer> selfDataErpRoles;

    @Resource
    private UserDeptListConfig userDeptListConfig;

    @Resource
    private WorkOrderDeptService workOrderDeptService;

    private static final List<Integer> DETP_BUSINESS_TYPE_LIST = Arrays.asList(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(),
            WorkOrderBusinessType.BUILD_RECORD.getCode(), WorkOrderBusinessType.TO_BE_PAY.getCode(), WorkOrderBusinessType.CUSTOM.getCode(),WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());

    /**
     * 部门工单统计
     * 本期（工单三期）只需支持部门维度，个人维度无需支持
     *
     * @param userInfo 用户信息
     * @param statType 统计类型：1-今日；2-本周；3-本月
     * @return 部门工单统计数据
     */
    public DeptWorkOrderStatResponse getDeptWorkOrderStatistics(BaseUserInfo userInfo, Integer statType) throws Exception {
        DeptWorkOrderStatResponse resultResponse = new DeptWorkOrderStatResponse();

        WorkOrderDayWeekMonthStatQueryRequest finalQuery = getWorkOrderDayWeekMonthStatQueryRequest(userInfo, statType);

        // 3、获取部门工单统计数据
        // 统计数据包括：工单数量和工单耗时，为了加快查询速度，异步查询工单数量和工单耗时数据
        CompletableFuture<Void> businessTypeWorkOrderFuture = CompletableFuture.runAsync(() -> {
            List<BusinessTypeWorkOrderVO> businessTypeWorkOrderList = getBusinessTypeWorkOrderList(finalQuery);
            resultResponse.setBusinessTypeWorkOrderList(businessTypeWorkOrderList);
        }, dtpExecutor1);

        CompletableFuture<Void> durationStatFuture = CompletableFuture.runAsync(() -> {
            List<DurationStatVO> durationStatList = getDurationStatList(finalQuery);
            resultResponse.setDurationStatList(durationStatList);
        }, dtpExecutor1);

        // 等待所有任务执行完
        CompletableFuture.allOf(businessTypeWorkOrderFuture, durationStatFuture).get();

        return resultResponse;
    }

    public WorkOrderBusinessTypeStatResp getDeptWorkOrderStatistics(HealthDeptWorkOrderStatReq healthDeptWorkOrderStatReq) {
        checkStatisticsParam(healthDeptWorkOrderStatReq);
        WorkOrderDayWeekMonthStatQueryRequest query = getWorkOrderDayWeekMonthStatQueryRequest(healthDeptWorkOrderStatReq);
        return getWorkOrderBusinessTypeStatList(query,healthDeptWorkOrderStatReq.getStatType());
    }

    private void checkStatisticsParam(HealthDeptWorkOrderStatReq healthDeptWorkOrderStatReq) {
        Assert.isTrue(StringUtils.isNotBlank(healthDeptWorkOrderStatReq.getErpSn()),"erpSn不能为空");
        Assert.notNull(healthDeptWorkOrderStatReq.getStatType(),"时间段类型不能为空");
    }

    private WorkOrderBusinessTypeStatResp getWorkOrderBusinessTypeStatList(WorkOrderDayWeekMonthStatQueryRequest query,Integer statType) {
        WorkOrderBusinessTypeStatResp workOrderBusinessTypeStatResp=new WorkOrderBusinessTypeStatResp();
        if(query==null){
            return workOrderBusinessTypeStatResp;
        }
        workOrderBusinessTypeStatResp.setBusinessType(query.getBusinessType());

        List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatList(query);
        if(CollectionUtils.isEmpty(workOrderDayWeekMonthStatList)){
            return workOrderBusinessTypeStatResp;
        }
        //工单统计
        workOrderStat(workOrderDayWeekMonthStatList,workOrderBusinessTypeStatResp,statType);
        //人员列表设置
        workOrderStatMember(query,workOrderBusinessTypeStatResp,statType);

        return workOrderBusinessTypeStatResp;
    }

    private void workOrderStatMember(WorkOrderDayWeekMonthStatQueryRequest query, WorkOrderBusinessTypeStatResp workOrderBusinessTypeStatResp,Integer statType) {
        //根据部门id查询部门下统计的用户
        List<Long> userIds=queryUserIdsByDeptIds(query);
//        System.out.println("人员id"+JsonUtils.toJSONString(userIds));
        query.setUserType(UserTypeEnum.SELF.getCode());
        query.setUserTypes(null);
        query.setUserIds(userIds);
        //查询每个用户统计明细
        List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatList(query);
        //设置用户工单数
        workOrderStatMember(workOrderDayWeekMonthStatList,workOrderBusinessTypeStatResp,statType);
    }

    /**
     * 查询工单统计范围内的工单处理人列表 userIds
     * @param query 查询参数
     * @return 处理人列表
     */
    private List<Long> queryUserIdsByDeptIds(WorkOrderDayWeekMonthStatQueryRequest query) {
        //今日统计工单 以修改时间为准,  工单时间修改时部门工单时间不变
        //今日需要工单统计人列表:选取一周内产生部门工单的人员
        Date statDate=query.getStatDate();
        Date endDate=queryEndDate(query);
        if(TimeStatisticsEnum.TODAY.getCode().equals(query.getStatType())){
            statDate=DateUtil.addDays(statDate,-7);
        }
        return workOrderDeptService.getUserIdsByDeptIds(query.getUserIds(),statDate,endDate);
    }

    private Date queryEndDate(WorkOrderDayWeekMonthStatQueryRequest query) {
        Integer statType=query.getStatType();
        if(TimeStatisticsEnum.TODAY.getCode().equals(statType)||TimeStatisticsEnum.YESTERDAY.getCode().equals(statType)){
            return DateUtil.addDays(query.getStatDate(),1);
        }
        if(TimeStatisticsEnum.THIS_WEEK.getCode().equals(statType)||TimeStatisticsEnum.LAST_WEEK.getCode().equals(statType)){
            return DateUtil.addDays(query.getStatDate(),7);
        }
        if(TimeStatisticsEnum.THIS_MONTH.getCode().equals(statType)||TimeStatisticsEnum.LAST_MONTH.getCode().equals(statType)){
            return DateUtil.addMonth(query.getStatDate(),1);
        }
        return new Date();
    }

    private void workOrderStatMember(List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList, WorkOrderBusinessTypeStatResp workOrderBusinessTypeStatResp,Integer statType) {
        //用户id列表
        Set<Long> userIds = workOrderDayWeekMonthStatList.stream().map(WorkOrderDayWeekMonthStat::getUserId).collect(Collectors.toSet());
        Map<Long, String> userIdAndNameMap = userSelectFacade.getUserIdAndNameMap(userIds);

        //通过人员分组
        Map<Long,List<WorkOrderDayWeekMonthStat>> workOrderStatMap=workOrderDayWeekMonthStatList.stream().collect(Collectors.groupingBy(WorkOrderDayWeekMonthStat::getUserId));
        //人员详情列表设置
        List<WorkOrderMemberStatResp> workOrderMemberStatRespList=new ArrayList<>();
        for(Map.Entry<Long,List<WorkOrderDayWeekMonthStat>> entry:workOrderStatMap.entrySet()){
            Long userId=entry.getKey();
            WorkOrderMemberStatResp workOrderMemberStatResp=statUserCount(entry.getValue(),statType);
            workOrderMemberStatResp.setUserId(userId);
            workOrderMemberStatResp.setUserName(userIdAndNameMap.get(userId));
            workOrderMemberStatRespList.add(workOrderMemberStatResp);
        }

        workOrderBusinessTypeStatResp.setWorkOrderMemberStatList(workOrderMemberStatRespList);
    }

    /**
     * 统计用户工单数据
     * @param workOrderDayWeekMonthStatList 工单统计列表
     * @return
     */
    private WorkOrderMemberStatResp statUserCount(List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList,Integer statType) {
        WorkOrderMemberStatResp workOrderMemberStatResp=new WorkOrderMemberStatResp();
        workOrderDayWeekMonthStatList.forEach(workOrderStat->{
            workOrderMemberStatResp.setOvertimeWorkOrderCnt(workOrderMemberStatResp.getOvertimeWorkOrderCnt()+workOrderStat.getOvertimeWorkOrderCnt());
            workOrderMemberStatResp.setNoOvertimeWorkOrderCnt(workOrderMemberStatResp.getNoOvertimeWorkOrderCnt()+workOrderStat.getNoTimeoutWorkOrderCnt());
            if(TimeStatisticsEnum.TODAY.getCode().equals(statType)){
                workOrderMemberStatResp.setCompletedWorkOrderCnt(workOrderMemberStatResp.getCompletedWorkOrderCnt()+workOrderStat.getCompletedWorkOrderCnt());
                workOrderMemberStatResp.setInvalidNoCommunicateCnt(workOrderMemberStatResp.getInvalidNoCommunicateCnt()+workOrderStat.getInvalidNoCommunicateCnt());
                workOrderMemberStatResp.setInvalidCommunicateCnt(workOrderMemberStatResp.getInvalidCommunicateCnt()+workOrderStat.getInvalidCommunicateCnt());
            }else {
                workOrderMemberStatResp.setCompletedWorkOrderCnt(workOrderMemberStatResp.getCompletedWorkOrderCnt()+workOrderStat.getCompletedWorkOrderCntCreated());
                workOrderMemberStatResp.setInvalidNoCommunicateCnt(workOrderMemberStatResp.getInvalidNoCommunicateCnt()+workOrderStat.getInvalidNoCommunicateCntCreated());
                workOrderMemberStatResp.setInvalidCommunicateCnt(workOrderMemberStatResp.getInvalidCommunicateCnt()+workOrderStat.getInvalidCommunicateCntCreated());
            }
        });
        return workOrderMemberStatResp;
    }

    private void workOrderStat(List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList,
                               WorkOrderBusinessTypeStatResp workOrderBusinessTypeStatResp,Integer statType) {
        // statType 今日按修改时间统计，其他的 按开始时间统计
        int completedWorkOrderCnt=0;
        int invalidNoCommunicateCnt=0;
        int invalidCommunicateCnt=0;
        if(TimeStatisticsEnum.TODAY.getCode().equals(statType)){
            completedWorkOrderCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCnt).sum();
            invalidNoCommunicateCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidNoCommunicateCnt).sum();
            invalidCommunicateCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidCommunicateCnt).sum();
        }else {
            completedWorkOrderCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCntCreated).sum();
            invalidNoCommunicateCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidNoCommunicateCntCreated).sum();
            invalidCommunicateCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidCommunicateCntCreated).sum();
        }
        int overtimeWorkOrderCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getOvertimeWorkOrderCnt).sum();
        int noOvertimeWorkOrderCnt=workOrderDayWeekMonthStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getNoTimeoutWorkOrderCnt).sum();
        int workOrderCnt=overtimeWorkOrderCnt+noOvertimeWorkOrderCnt+completedWorkOrderCnt+invalidNoCommunicateCnt+invalidCommunicateCnt;

        workOrderBusinessTypeStatResp.setOvertimeWorkOrderCnt(overtimeWorkOrderCnt);
        workOrderBusinessTypeStatResp.setNoOvertimeWorkOrderCnt(noOvertimeWorkOrderCnt);
        workOrderBusinessTypeStatResp.setCompletedWorkOrderCnt(completedWorkOrderCnt);
        workOrderBusinessTypeStatResp.setInvalidNoCommunicateCnt(invalidNoCommunicateCnt);
        workOrderBusinessTypeStatResp.setInvalidCommunicateCnt(invalidCommunicateCnt);
        workOrderBusinessTypeStatResp.setWorkOrderCnt(workOrderCnt);
    }

    private WorkOrderDayWeekMonthStatQueryRequest getWorkOrderDayWeekMonthStatQueryRequest(HealthDeptWorkOrderStatReq healthDeptWorkOrderStatReq) {
        WorkOrderDayWeekMonthStatQueryRequest query = new WorkOrderDayWeekMonthStatQueryRequest();
        query.setStatDate(calStatDateByType(healthDeptWorkOrderStatReq.getStatType()));
        query.setStatType(convertStatType(healthDeptWorkOrderStatReq.getStatType()));
        query.setUserType(UserTypeEnum.DEPT.getCode());
        query.setBusinessType(healthDeptWorkOrderStatReq.getBusinessType());
        query.setBusinessTypes(healthDeptWorkOrderStatReq.getBusinessTypes());
        if(CollectionUtils.isNotEmpty(healthDeptWorkOrderStatReq.getDeptIdList())){
            query.setUserIds(healthDeptWorkOrderStatReq.getDeptIdList());
            return query;
        }
        //根据erpSn查询用户信息
        CommonUserInfo userInfo=userSelectFacade.selectUserInfoByErpStaffSn(healthDeptWorkOrderStatReq.getErpSn());
        // 1、获取该用户管理的部门ID列表
        Set<Long> userControlDeptIds = workOrderUserService.getUserControlDeptIds(userInfo.getUserId(),userInfo.getLoginName());
        if (CollectionUtils.isNotEmpty(userControlDeptIds)) {
            query.setUserIds(Lists.newArrayList(userControlDeptIds));
        } else {
            return null;
        }
        return query;

    }

    private Integer convertStatType(Integer statType) {
        //昨日-查询今日，开始时间往前调1天 ，上周-为查询本周，开始时间往前移动7天 ,上月-本月，开始时间前移1月
        if(YESTERDAY.getCode().equals(statType)){
            return TODAY.getCode();
        }
        if(LAST_WEEK.getCode().equals(statType)){
            return THIS_WEEK.getCode();
        }
        if(LAST_MONTH.getCode().equals(statType)){
            return THIS_MONTH.getCode();
        }
        return statType;
    }

    private WorkOrderDayWeekMonthStatQueryRequest getWorkOrderDayWeekMonthStatQueryRequest(BaseUserInfo userInfo, Integer statType) {
        WorkOrderDayWeekMonthStatQueryRequest query = new WorkOrderDayWeekMonthStatQueryRequest();
        query.setStatDate(calStatDateByType(statType));
        query.setStatType(statType);
        query.setUserType(UserTypeEnum.DEPT.getCode());


        List<Long> allDeptUserIds = userDeptListConfig.getAllDeptUserIds();
        if (CollectionUtils.isEmpty(allDeptUserIds) || !allDeptUserIds.contains(userInfo.getUserId())) {
            // 1、获取该用户管理的部门ID列表
            Set<Long> userControlDeptIds = workOrderUserService.getUserControlDeptIds(userInfo);
            if (CollectionUtils.isNotEmpty(userControlDeptIds)) {
                query.setUserIds(Lists.newArrayList(userControlDeptIds));
            } else {
                return null;
            }
        }
        return query;
    }

    public List<DurationStatVO> getDurationStatList(WorkOrderDayWeekMonthStatQueryRequest query) {
        List<WorkOrderDurationDayWeekMonthStat> workOrderDurationStatList = Collections.emptyList();
        if (Objects.nonNull(query)) {
            WorkOrderDurationDayWeekMonthStatQueryRequest queryRequest = new WorkOrderDurationDayWeekMonthStatQueryRequest();
            BeanUtils.copyProperties(queryRequest, query);

            // 获取所有区间的工单数量记录
            workOrderDurationStatList = workOrderDurationDayWeekMonthStatService.getWorkOrderDurationStatList(queryRequest);
        }

        // 获取每个区间的工单数量
        Map<Long, Integer> sectionWorkOrderCntMap = workOrderDurationStatList.stream()
                .collect(Collectors.groupingBy(WorkOrderDurationDayWeekMonthStat::getSectionId, Collectors.summingInt(WorkOrderDurationDayWeekMonthStat::getWorkOrderCnt)));

        List<DurationStatVO> durationStatList = Lists.newArrayList();
        Map<Long, String> sectionConfigMap = CollectionUtils.toMap(workorderStatTimeSectionConfigService.list(), WorkorderStatTimeSectionConfig::getId, WorkorderStatTimeSectionConfig::getSectionName);
        sectionWorkOrderCntMap.forEach((sectionId, workOrderCnt) -> {
            DurationStatVO durationStatVO = new DurationStatVO();
            durationStatVO.setSectionId(sectionId);
            durationStatVO.setSectionName(sectionConfigMap.get(sectionId));
            durationStatVO.setWorkOrderCnt(workOrderCnt);
            durationStatList.add(durationStatVO);
        });

        // 补充工单耗时全为0的数据【因为大数据不会保存这部分数据】
        Set<Long> existSectionIds = sectionWorkOrderCntMap.keySet();
        complementDurationData(sectionConfigMap, existSectionIds, durationStatList);

        durationStatList.sort(Comparator.comparing(DurationStatVO::getSectionId).reversed());

        return durationStatList;
    }

    private void complementDurationData(Map<Long, String> sectionConfigMap, Set<Long> existSectionIds, List<DurationStatVO> durationStatList) {
        Collection<Long> subtractSectionIds = org.apache.commons.collections4.CollectionUtils.subtract(sectionConfigMap.keySet(), existSectionIds);
        subtractSectionIds.forEach(sectionId -> {
            DurationStatVO durationStatVO = new DurationStatVO();
            durationStatVO.setSectionId(sectionId);
            durationStatVO.setSectionName(sectionConfigMap.get(sectionId));
            durationStatVO.setWorkOrderCnt(0);
            durationStatList.add(durationStatVO);
        });
    }


    private List<BusinessTypeWorkOrderVO> getBusinessTypeWorkOrderList(WorkOrderDayWeekMonthStatQueryRequest query) {
        List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList = Collections.emptyList();
        if (Objects.nonNull(query)) {
            workOrderDayWeekMonthStatList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatList(query);
        }

        Map<Integer, List<WorkOrderDayWeekMonthStat>> businessTypeWorkOrderStatMap = CollectionUtils.getMapGroupByFeature(workOrderDayWeekMonthStatList, WorkOrderDayWeekMonthStat::getBusinessType);

        List<BusinessTypeWorkOrderVO> businessTypeWorkOrderList = Lists.newArrayList();
        businessTypeWorkOrderStatMap.forEach((businessType, workOrderStatList) -> {
            BusinessTypeWorkOrderVO businessTypeWorkOrderVO = new BusinessTypeWorkOrderVO();
            businessTypeWorkOrderVO.setBusinessType(businessType);
            //组装工单数量
            WorkOrderStateVO workOrderState =getWorkOrderStateVO(workOrderStatList,query.getStatType());
            businessTypeWorkOrderVO.setWorkOrderState(workOrderState);

            businessTypeWorkOrderList.add(businessTypeWorkOrderVO);
        });

        // 补充工单统计全为0的数据【因为大数据不会保存这部分数据】
        Set<Integer> existBusinessTypeList = businessTypeWorkOrderStatMap.keySet();
        complementBusinessTypeData(businessTypeWorkOrderList, existBusinessTypeList);

        businessTypeWorkOrderList.sort(Comparator.comparing(BusinessTypeWorkOrderVO::getBusinessType).reversed());

        return businessTypeWorkOrderList;
    }

    private WorkOrderStateVO getWorkOrderStateVO(List<WorkOrderDayWeekMonthStat> workOrderStatList, Integer statType) {
        WorkOrderStateVO workOrderState = new WorkOrderStateVO();
        if(TODAY.getCode().equals(statType)){
            workOrderState.setPendingWorkOrderCnt(workOrderStatList.stream().mapToInt(e -> e.getPendingWorkOrderCntModify() + e.getProcessingWorkOrderCntModify()).sum());
            workOrderState.setCompletedWorkOrderCnt(workOrderStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCnt).sum());
            workOrderState.setInvalidWorkOrderCnt(workOrderStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidWorkOrderCnt).sum());
            return workOrderState;
        }
        workOrderState.setPendingWorkOrderCnt(workOrderStatList.stream().mapToInt(e -> e.getPendingWorkOrderCntCreated() + e.getProcessingWorkOrderCnt()).sum());
        workOrderState.setCompletedWorkOrderCnt(workOrderStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCntCreated).sum());
        workOrderState.setInvalidWorkOrderCnt(workOrderStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidWorkOrderCntCreated).sum());
        return workOrderState;
    }

    private void complementBusinessTypeData(List<BusinessTypeWorkOrderVO> businessTypeWorkOrderList, Set<Integer> existBusinessTypeList) {
        Collection<Integer> subtractBusinessTypes = org.apache.commons.collections4.CollectionUtils.subtract(DETP_BUSINESS_TYPE_LIST, existBusinessTypeList);
        List<BusinessTypeWorkOrderVO> businessTypeWorkOrderVOS = CollectionUtils.convertToList(subtractBusinessTypes, this::buildBusinessTypeWorkOrderVO);
        businessTypeWorkOrderList.addAll(businessTypeWorkOrderVOS);
    }

    private BusinessTypeWorkOrderVO buildBusinessTypeWorkOrderVO(Integer businessType) {
        BusinessTypeWorkOrderVO businessTypeWorkOrderVO = new BusinessTypeWorkOrderVO();
        businessTypeWorkOrderVO.setBusinessType(businessType);
        return businessTypeWorkOrderVO;
    }

    private Date calStatDateByType(Integer type) {
        TimeStatisticsEnum section = BaseCode.getByCode(TimeStatisticsEnum.class, type);
        Asserts.notNull(section, "统计时间类型不存在");
        switch (section) {
            case TODAY:
                return DateUtil.getDayStartTime(new Date());
            case THIS_WEEK:
                return DateUtil.getBeginDayOfWeek();
            case THIS_MONTH:
                return DateUtil.getBeginDayOfMonthByDate(new Date());
            case YESTERDAY:
                return DateUtil.addDays(DateUtil.getDayStartTime(new Date()),-1);
            case LAST_WEEK:
                return DateUtil.addDays(DateUtil.getBeginDayOfWeek(),-7);
            case LAST_MONTH:
                return DateUtil.addMonth(DateUtil.getBeginDayOfMonthByDate(new Date()),-1);
            default:
                throw new BusinessRequestException(WorkOrderErrorCodeEnum.DEFAULT);
        }
    }

    /**
     * 每日工单处理情况
     *
     * @param userInfo     用户信息
     * @param statDateFrom 统计开始日期
     * @param statDateTo   统计结束日期
     * @return 该用户在统计日期范围内的每日工单处理情况
     */
    public DailyWorkOrderResponse getDailyWorkOrder(BaseUserInfo userInfo, Date statDateFrom, Date statDateTo) {
        if (Objects.isNull(statDateTo)) {
            statDateTo = DateUtil.getDayStartTime(new Date());
        }
        checkParams(statDateFrom, statDateTo);

        DailyWorkOrderResponse resultResponse = new DailyWorkOrderResponse();

        // 1、设置查询条件
        WorkOrderDayWeekMonthStatQueryRequest query = getWorkOrderStatQueryRequest(userInfo, statDateFrom, statDateTo);
        List<WorkOrderDayWeekMonthStat> workOrderDayWeekMonthStatList = Collections.emptyList();
        if (Objects.nonNull(query)) {
            // 2、查询每日工单处理数量记录
            workOrderDayWeekMonthStatList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatList(query);
        }

        // 3、封装VO返回
        Map<Date, List<WorkOrderDayWeekMonthStat>> stateDateWorkOrderMap = CollectionUtils.getMapGroupByFeature(workOrderDayWeekMonthStatList, WorkOrderDayWeekMonthStat::getStatDate);

        List<DailyWorkOrderVO> dailyWorkOrderList = Lists.newArrayList();
        stateDateWorkOrderMap.forEach((statDate, workOrderList) -> {
            DailyWorkOrderVO dailyWorkOrderVO = new DailyWorkOrderVO();
            dailyWorkOrderVO.setStatDate(statDate);
            dailyWorkOrderVO.setCreateWorkOrderCnt(workOrderList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCreateWorkOrderCnt).sum());
            dailyWorkOrderVO.setCompletedWorkOrderCnt(workOrderList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCnt).sum());
            dailyWorkOrderVO.setInvalidWorkOrderCnt(workOrderList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidWorkOrderCnt).sum());
            dailyWorkOrderList.add(dailyWorkOrderVO);
        });

        // 补充工单统计全为0的数据【因为大数据不会保存这部分数据】
        Set<Date> existDates = stateDateWorkOrderMap.keySet();
        complementWorkOrderStatData(statDateFrom, statDateTo, existDates, dailyWorkOrderList);

        // 每日工单处理情况按统计日期升序排列
        dailyWorkOrderList.sort(Comparator.comparing(DailyWorkOrderVO::getStatDate));
        resultResponse.setDailyWorkOrderList(dailyWorkOrderList);

        return resultResponse;
    }

    private void checkParams(Date statDateFrom, Date statDateTo) {
        long betweenDays = cn.hutool.core.date.DateUtil.betweenDay(statDateFrom, statDateTo, false);
        Asserts.isTrue(betweenDays <= 365, "筛选日期范围不能超过1年");
    }

    private void complementWorkOrderStatData(Date statDateFrom, Date statDateTo, Set<Date> existDates, List<DailyWorkOrderVO> dailyWorkOrderList) {
        List<DateTime> allDateList = cn.hutool.core.date.DateUtil.rangeToList(statDateFrom, statDateTo, DateField.DAY_OF_YEAR);
        Collection<Date> subtractDates = org.apache.commons.collections4.CollectionUtils.subtract(allDateList, existDates);

        List<DailyWorkOrderVO> dailyWorkOrderVOS = CollectionUtils.convertToList(subtractDates, this::buildDailyWorkOrderVO);
        dailyWorkOrderList.addAll(dailyWorkOrderVOS);
    }

    private DailyWorkOrderVO buildDailyWorkOrderVO(Date statDate) {
        DailyWorkOrderVO dailyWorkOrderVO = new DailyWorkOrderVO();
        dailyWorkOrderVO.setStatDate(statDate);
        return dailyWorkOrderVO;
    }

    private WorkOrderDayWeekMonthStatQueryRequest getWorkOrderStatQueryRequest(BaseUserInfo userInfo, Date statDateFrom, Date statDateTo) {
        WorkOrderDayWeekMonthStatQueryRequest query = new WorkOrderDayWeekMonthStatQueryRequest();

        query.setStatType(TODAY.getCode());
        query.setStatDateFrom(statDateFrom);
        query.setStatDateTo(statDateTo);

        List<Long> allDeptUserIds = userDeptListConfig.getAllDeptUserIds();

        // BD或医助查看个人数据，其他则查看管理范围的数据
        if (CollectionUtils.isNotEmpty(allDeptUserIds) && allDeptUserIds.contains(userInfo.getUserId())) {
            query.setUserType(UserTypeEnum.DEPT.getCode());
        } else {
            List<Long> deptUserIds = userDeptListConfig.getDeptUserIds();
            if (CollectionUtils.isNotEmpty(deptUserIds) && deptUserIds.contains(userInfo.getUserId())) {
                Set<Long> userControlDeptIds = workOrderUserService.getUserControlDeptIds(userInfo);
                if (CollectionUtils.isEmpty(userControlDeptIds)) {
                    log.warn("getUserControlDeptIds failed, userInfo={}", userInfo);
                    return null;
                }

                query.setUserType(UserTypeEnum.DEPT.getCode());
                query.setUserIds(Lists.newArrayList(userControlDeptIds));
            } else {
                Integer erpRole = workOrderUserService.getErpRoleByLoginName(userInfo);
                if (Objects.isNull(erpRole)) {
                    log.warn("getErpRoleByLoginName failed, userInfo={}", userInfo);
                    return null;
                }

                if (selfDataErpRoles.contains(erpRole)) {
                    query.setUserType(UserTypeEnum.SELF.getCode());
                    query.setUserId(userInfo.getUserId());
                } else {
                    Set<Long> userControlDeptIds = workOrderUserService.getUserControlDeptIds(userInfo);
                    if (CollectionUtils.isEmpty(userControlDeptIds)) {
                        log.warn("getUserControlDeptIds failed, userInfo={}", userInfo);
                        return null;
                    }

                    query.setUserType(UserTypeEnum.DEPT.getCode());
                    query.setUserIds(Lists.newArrayList(userControlDeptIds));
                }
            }
        }
        return query;
    }

    /**
     * 部门维度的工单统计
     *
     * @param statDateFrom 工单统计开始日期
     * @param statDateTo   工单统计结束日期
     * @return 部门维度的不同状态的工单数量
     */
    public List<DeptWorkOrderStatVO> deptWorkOrderStat(Date statDateFrom, Date statDateTo) {
        WorkOrderDayWeekMonthStatQueryRequest query = new WorkOrderDayWeekMonthStatQueryRequest();
        query.setUserType(UserTypeEnum.DEPT.getCode());
        query.setStatType(TODAY.getCode());
        query.setStatDateFrom(statDateFrom);
        query.setStatDateTo(statDateTo);

        List<WorkOrderDayWeekMonthStat> workOrderStatList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatList(query);
        if (CollectionUtils.isEmpty(workOrderStatList)) {
            return Collections.emptyList();
        }

        Map<Long, List<WorkOrderDayWeekMonthStat>> deptWorkOrderStatMap = CollectionUtils.getMapGroupByFeature(workOrderStatList, WorkOrderDayWeekMonthStat::getUserId);

        List<DeptWorkOrderStatVO> resultList = Lists.newArrayList();
        deptWorkOrderStatMap.forEach((deptId, workOrderStates) -> resultList.add(buildDeptWorkOrderStatVO(deptId, workOrderStates)));
        return resultList;
    }

    private DeptWorkOrderStatVO buildDeptWorkOrderStatVO(Long deptId, List<WorkOrderDayWeekMonthStat> workOrderStatList) {
        DeptWorkOrderStatVO deptWorkOrderStatVO = new DeptWorkOrderStatVO();
        deptWorkOrderStatVO.setDeptId(deptId);

        WorkOrderStateVO workOrderState = new WorkOrderStateVO();
        workOrderState.setPendingWorkOrderCnt(workOrderStatList.stream().mapToInt(e -> e.getPendingWorkOrderCnt() + e.getProcessingWorkOrderCnt()).sum());
        workOrderState.setCompletedWorkOrderCnt(workOrderStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getCompletedWorkOrderCnt).sum());
        workOrderState.setInvalidWorkOrderCnt(workOrderStatList.stream().mapToInt(WorkOrderDayWeekMonthStat::getInvalidWorkOrderCnt).sum());
        deptWorkOrderStatVO.setWorkOrderState(workOrderState);
        return deptWorkOrderStatVO;
    }

    /**
     * 日周月统计数据查询
     *
     * @param req
     * @return
     */
    public List<WorkOrderDayWeekMonthStatVO> dayWeekMonthQuery(WorkOrderDayWeekMonthStatQueryRequest req) {
        checkParams(req);

        List<WorkOrderDayWeekMonthStat> workOrderStatList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatList(req);
        if (CollectionUtils.isEmpty(workOrderStatList)) {
            return Collections.emptyList();
        }

        return WorkOrderDayWeekMonthStatConvert.INSTANCE.toVos(workOrderStatList);
    }

    private void checkParams(WorkOrderDayWeekMonthStatQueryRequest req) {
        if (CollectionUtils.isEmpty(req.getUserIds())
                && Objects.isNull(req.getStatDate()) && Objects.isNull(req.getStatDateFrom())) {
            throw new ParamValiateException();
        }

        if (Objects.nonNull(req.getStatDateFrom())) {
            if (Objects.isNull(req.getStatDateTo())) {
                req.setStatDateTo(DateUtil.getDayStartTime(new Date()));
            }

            // 筛选日期范围不能超过1年
            checkParams(req.getStatDateFrom(), req.getStatDateTo());
        }

    }

    public List<WorkOrderDayWeekMonthStatGroupVO> dayWeekMonthGroupQuery(WorkOrderDayWeekMonthStatQueryRequest req) {
        checkParams(req);

        Map<Long, String> userIdAndErpSnMap = setUserIdsByErpSns(req);

        Integer userType = req.getUserType();
        if (UserTypeEnum.SELF_AND_CHILDREN_DEPT.getCode().equals(userType)) {
            req.setUserTypes(Arrays.asList(UserTypeEnum.DEPT.getCode(), UserTypeEnum.CHILDREN_DEPT.getCode()));
            req.setUserType(null);
        }

        log.info("dayWeekMonthGroupQuery req={}", req);

        List<WorkOrderDayWeekMonthStatGroupVO> resultList = workOrderDayWeekMonthStatService.getWorkOrderDayWeekMonthStatGroup(req);
        if (!userIdAndErpSnMap.isEmpty() && CollectionUtils.isNotEmpty(resultList)) {
            resultList.forEach(result -> result.setErpSn(userIdAndErpSnMap.get(result.getUserId())));
        }
        return resultList;
    }

    private Map<Long, String> setUserIdsByErpSns(WorkOrderDayWeekMonthStatQueryRequest req) {
        Map<Long, String> userIdAndErpSnMap = Maps.newHashMap();
        if (Objects.equals(req.getUserType(), UserTypeEnum.SELF.getCode())) {
            // 档案号转换为用户ID
            if (Objects.nonNull(req.getErpSn())) {
                CommonUserInfo commonUserInfo = userSelectFacade.selectUserInfoByErpStaffSn(req.getErpSn());
                if (Objects.isNull(commonUserInfo)) {
                    log.error("transferUserIdParams转换用户ID失败, req={}", req);
                    throw new ParamValiateException("ERP编号转换用户ID失败");
                }

                Long userId = commonUserInfo.getUserId();
                log.info("setUserIdsByErpSns erpSn:{}转换为userId:{}", req.getErpSn(), userId);
                req.setUserId(userId);

                userIdAndErpSnMap.put(userId, req.getErpSn());
            }

            if (CollectionUtils.isNotEmpty(req.getErpSns())) {
                Map<String, Long> erpMapByErpSnList = userSelectFacade.getErpMapByErpSnList(req.getErpSns());
                if (CollectionUtils.isEmpty(erpMapByErpSnList)) {
                    log.warn("transferUserIdParams转换用户ID列表失败, req={}", req);
                    throw new ParamValiateException("ERP编号转换用户ID列表失败");
                }

                List<Long> userIds = Lists.newArrayList(erpMapByErpSnList.values());
                log.info("setUserIdsByErpSns erpSns:{}转换为userIds:{}", req.getErpSns(), userIds);
                req.setUserIds(userIds);

                erpMapByErpSnList.forEach((erpSn, userId) -> userIdAndErpSnMap.put(userId, erpSn));
            }
        }

        return userIdAndErpSnMap;
    }
}
