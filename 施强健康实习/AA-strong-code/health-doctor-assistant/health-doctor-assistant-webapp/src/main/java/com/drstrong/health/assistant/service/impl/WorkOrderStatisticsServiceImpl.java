package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.dao.DwdHuiHuiWorkOrderEventRecordDetailDao;
import com.drstrong.health.assistant.dao.DwsWorkOrderCalculateResultDetailDao;
import com.drstrong.health.assistant.dao.WorkOrderExcellentCaseMapper;
import com.drstrong.health.assistant.feign.AdAssistantFeignClient;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.model.domain.StaffInfo;
import com.drstrong.health.assistant.model.request.WorkOrderSettlementReq;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;

import com.drstrong.health.assistant.model.response.WorkOrderSettlementVo;
import com.drstrong.health.assistant.service.WorkOrderStatisticsService;
import com.drstrong.health.assistant.strategy.warnPush.HealthManageContext;
import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2024/8/31 15:02
 */
@Service
@Slf4j
public class WorkOrderStatisticsServiceImpl implements WorkOrderStatisticsService {
    @Resource
    private UserFeignPlus userFeignPlus;
    @Resource
    private AdAssistantFeignClient adAssistantFeignClient;
    @Resource
    private DwsWorkOrderCalculateResultDetailDao dwsWorkOrderCalculateResultDetailDao;
    @Resource
    private DwdHuiHuiWorkOrderEventRecordDetailDao dwdHuiHuiWorkOrderEventRecordDetailDao;
    @Resource
    private WorkOrderExcellentCaseMapper workOrderExcellentCaseMapper;

    @Resource
    private HealthManageContext healthManageContext;

    @Override
    public Result<PageResult<WorkOrderSettlementVo>> listCompleteWorkOrder(WorkOrderSettlementReq req) {
        // 初始化查询参数
        CalculateResultQuery calculateResultQuery = initCalculateResultQuery(req);
        // 查询完成工单详情
        IPage<WorkOrderSettlementVo> page = dwsWorkOrderCalculateResultDetailDao.pageCompleteAmount(new Page<>(req.getPageNo(), req.getPageSize()), calculateResultQuery);
        PageResult<WorkOrderSettlementVo> result = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        if (CollectionUtils.isEmpty(result.getList())) {
            return Result.success(result);
        }
        // 处理工单类型
        result.getList().forEach(i->{i.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(i.getWorkOrderType()));});
        return Result.success(result);
    }

    @Override
    public Result<PageResult<WorkOrderSettlementVo>> listSatisfiedCntWorkOrder(WorkOrderSettlementReq req) {
        // 初始化查询参数
        CalculateResultQuery calculateResultQuery = initCalculateResultQuery(req);
        // 查询满意数详情
        IPage<WorkOrderSettlementVo> page = dwsWorkOrderCalculateResultDetailDao.pageSatisfiedAmount(new Page<>(req.getPageNo(), req.getPageSize()), calculateResultQuery);
        PageResult<WorkOrderSettlementVo> result = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        if (CollectionUtils.isEmpty(result.getList())) {
            return Result.success(result);
        }
        // 处理工单类型
        result.getList().forEach(i->{i.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(i.getWorkOrderType()));});
        return Result.success(result);
    }


    @Override
    public Result<PageResult<WorkOrderSettlementVo>> listDisSatisfiedCntWorkOrder(WorkOrderSettlementReq req) {
        // 初始化查询参数
        CalculateResultQuery calculateResultQuery = initCalculateResultQuery(req);
        // 查询不满意数详情
        IPage<WorkOrderSettlementVo> page = dwsWorkOrderCalculateResultDetailDao.pageDisSatisfiedAmount(new Page<>(req.getPageNo(), req.getPageSize()), calculateResultQuery);
        PageResult<WorkOrderSettlementVo> result = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        if (CollectionUtils.isEmpty(result.getList())) {
            return Result.success(result);
        }
        // 处理工单类型
        result.getList().forEach(i->{i.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(i.getWorkOrderType()));});
        return Result.success(result);
    }

    @Override
    public Result<PageResult<WorkOrderSettlementVo>> listMoreThreeRollback(WorkOrderSettlementReq req) {
        // 初始化查询参数
        CalculateResultQuery calculateResultQuery = initCalculateResultQuery(req);
        // 查询不满意数详情
        IPage<WorkOrderSettlementVo> page = dwdHuiHuiWorkOrderEventRecordDetailDao.pageMoreThreeRollBack(new Page<>(req.getPageNo(), req.getPageSize()), calculateResultQuery);
        PageResult<WorkOrderSettlementVo> result = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        if (CollectionUtils.isEmpty(result.getList())) {
            return Result.success(result);
        }
        // 处理工单类型
        result.getList().forEach(i->{i.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(i.getWorkOrderType()));});
        return Result.success(result);
    }

    @Override
    public void healthManageWarnPushJob() {
        // 依次执行四种预警统计推送策略
        healthManageContext.executeAll();
    }

    @Override
    public Result<PageResult<WorkOrderSettlementVo>> listBenefitAmountWorkOrder(WorkOrderSettlementReq req) {
        // 初始化查询参数
        CalculateResultQuery calculateResultQuery = initCalculateResultQuery(req);
        // 查询绩效金额明细
        IPage<WorkOrderSettlementVo> page = dwsWorkOrderCalculateResultDetailDao.pageBenefitAmount(new Page<>(req.getPageNo(), req.getPageSize()), calculateResultQuery);
        PageResult<WorkOrderSettlementVo> result = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        if (CollectionUtils.isEmpty(result.getList())) {
            return Result.success(result);
        }
        // 处理绩效金额
        result.getList().forEach(i->{
            i.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(i.getWorkOrderType()));
            i.setBenefitAmount(i.getBenefitAmount().divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP));
        });
        return Result.success(result);
    }

    @Override
    public Result<PageResult<WorkOrderSettlementVo>> listExcellentCase(WorkOrderSettlementReq req) {
        // 初始化查询参数
        CalculateResultQuery calculateResultQuery = initCalculateResultQuery(req);
        // 查询优秀案例
        IPage<WorkOrderSettlementVo> page = workOrderExcellentCaseMapper.pageExcellentCase(new Page<>(req.getPageNo(), req.getPageSize()), calculateResultQuery);
        PageResult<WorkOrderSettlementVo> result = new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        if (CollectionUtils.isEmpty(result.getList())) {
            return Result.success(result);
        }
        Set<Long> daUcUserIds = result.getList().stream().map(WorkOrderSettlementVo::getCreatedBy).collect(Collectors.toSet());
        List<DaDoctorAssistantVO> daUcUserInfoByIds = userFeignPlus.getDaUcUserInfoByIds(new ArrayList<>(daUcUserIds));
        Map<Long, String> daUcUserIdMap = daUcUserInfoByIds.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, DaDoctorAssistantVO::getRealName, (k1, k2) -> k2));

        // 处理工单类型
        result.getList().forEach(i -> {
            i.setCreatedByName(daUcUserIdMap.get(i.getCreatedBy()));
            i.setWorkOrderTypeName(WorkOrderBusinessTypeEnum.getNameByCode(i.getWorkOrderType()));
        });
        return Result.success(result);
    }

    private CalculateResultQuery initCalculateResultQuery(WorkOrderSettlementReq req) {
        CalculateResultQuery calculateResultQuery = new CalculateResultQuery();
        calculateResultQuery.setStartDate(req.getStartDate());
        calculateResultQuery.setEndDate(req.getEndDate());
        calculateResultQuery.setWorkOrderBusinessType(req.getWorkOrderType());
        calculateResultQuery.setDaUcUserId(req.getUserId());
        calculateResultQuery.setBusinessId(req.getWorkOrderId());
        Set<Long> jurisdictionDeptIds = getJurisdictionDeptIds(UserUtil.getUserId(), StrUtil.EMPTY);
        if (CollectionUtils.isNotEmpty(jurisdictionDeptIds)) {
            calculateResultQuery.setUserDepts(new ArrayList<>(jurisdictionDeptIds));
        }
        return calculateResultQuery;
    }

    private Set<Long> getJurisdictionDeptIds(Long ucUserId, String erpId) {
        try {
            com.drstrong.health.common.model.Result<StaffInfo> staffInfoResult = adAssistantFeignClient.getBaseInfoAndJurisdictionDeptIds(ucUserId, erpId);
            log.info("查询管辖部门信息 getBaseInfoAndJurisdictionDeptIds, result={}", staffInfoResult);
            return staffInfoResult.getData().getJurisdictionDeptIds();
        } catch (Exception e) {
            log.error("查询管辖部门信息失败", e);
        }
        return new HashSet<>();
    }

}
