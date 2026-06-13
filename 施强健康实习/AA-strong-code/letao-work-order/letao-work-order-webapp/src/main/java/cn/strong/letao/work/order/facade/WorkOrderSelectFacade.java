package cn.strong.letao.work.order.facade;

import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.common.base.Page;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.exception.ForbiddenException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoMapper;
import cn.strong.letao.work.order.entity.WorkOrderStateNum;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.request.SelectWorkOrderListRequest;
import cn.strong.letao.work.order.model.response.SelectWorkOrderListResponse;
import cn.strong.letao.work.order.model.response.SelectWorkOrderResponse;
import cn.strong.letao.work.order.model.response.WorkOrderNumStatResponse;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.mybatis.page.PageAdapter;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 13:50.
 */
@Component
public class WorkOrderSelectFacade {
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private UserSelectFacade userSelectFacade;
    @Resource
    private WorkorderInfoMapper workorderInfoMapper;
    @Resource
    private WorkorderProcessService workorderProcessService;

    public Page<SelectWorkOrderListResponse> selectWorkOrderPage(SelectWorkOrderListRequest request, BaseUserInfo userInfo) {
        Asserts.notNull(request.getSelectType(), "请选择查询类型");

        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(request);
        LambdaQueryWrapper<WorkorderInfo> query = new LambdaQueryWrapper<>();
        if (request.getSelectType() != 4) {
            query.eq(WorkorderInfo::getBelongUserId, userInfo.getUserId());
        }

        query.eq(Objects.nonNull(request.getBusinessType()), WorkorderInfo::getBusinessType, request.getBusinessType());

        if (request.getSelectType() == 1) {
            // 产品需求：待处理包括待处理和处理中（如果存在已过期，则显示已超时）
            query.in(WorkorderInfo::getState, Sets.newHashSet( WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()) );
            query.in(WorkorderInfo::getType, Arrays.asList(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.CUSTOM.getCode()));
        } else if (request.getSelectType() == 2) {
            //产品需求：已完成工单列表里包含已完成和已失效两种状态
            query.in(WorkorderInfo::getState, Sets.newHashSet( WorkOrderState.FINISHED.getCode(), WorkOrderState.INVALID.getCode()));
            query.in(WorkorderInfo::getType, Arrays.asList(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.CUSTOM.getCode()));
        } else if (request.getSelectType() == 3) {
            query.eq(WorkorderInfo::getType, WorkOrderType.BD_MANAGER_CC.getCode());
        } else if (request.getSelectType() == 4) {
            query.eq(WorkorderInfo::getType, WorkOrderType.CUSTOM.getCode());
            query.eq(WorkorderInfo::getCreatedBy, userInfo.getUserId());
        } else {
            throw new BusinessRequestException(400, "请选择查询类型");
        }

        if (request.getType() != null) {
            query.eq(WorkorderInfo::getType, request.getType());
        }
        if (request.getPriority() != null) {
            query.eq(WorkorderInfo::getPriority, request.getPriority());
        }
        if (request.getSelectType() == 4) {
            query.orderByDesc(WorkorderInfo::getId);
        } else {
            query.orderByDesc(WorkorderInfo::getStartTime);
        }
        IPage<WorkorderInfo> page = workorderInfoService.getBaseMapper().selectPage(pageAdapter, query);
        List<WorkorderInfo> records = page.getRecords();
        if (records.isEmpty()) {
            return PageAdapter.of(page, Collections.emptyList());
        } else if (Boolean.TRUE.equals(request.getIsQueryProcess())) {
            records.forEach(this::setProcessTitle);
        }
        records.forEach(this::setHasExpired);

        Page<SelectWorkOrderListResponse> resultPage = PageAdapter.of(page, info -> WorkOrderUtils.convert(info, new SelectWorkOrderListResponse())).toPage();

        if (request.getSelectType() == 4) { // 我创建的
            setBelongUserNames(resultPage); // 设置工单处理人名称
        } else {
            setSourceUserNames(resultPage); // 设置工单创建人名称
        }
        return resultPage;
    }

    public void setHasExpired(WorkorderInfo info) {
        if (Objects.equals(WorkOrderType.CUSTOM.getCode(), info.getType())) {
            // 工单已完成时，则不会显示过期
            if (Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.REVOKE.getCode()).contains(info.getState())) {
                return;
            }

            if (!isExpiredBySubState(info.getSubState())) {
                return;
            }

            List<WorkorderProcess> workOrderProcesses = workorderProcessService.selectByWorkOrderIdAndProcessState(info.getId(), info.getState());
            if (CollectionUtils.isEmpty(workOrderProcesses)) {
                return;
            }

            if (workOrderProcesses.size() > 1) {
                workOrderProcesses.sort(Comparator.comparing(WorkorderProcess::getId).reversed());
            }

            boolean hasExpired = Objects.equals(WorkOrderEventType.P2P_OVERDUE_EVENT.getCode(), workOrderProcesses.get(0).getProcessEventType());
            info.setHasExpired(hasExpired);
        }
    }

    private boolean isExpiredBySubState(String subState) {
        if (StringUtils.isBlank(subState)) {
            return false;
        }

        SubStateBo subStateBo = JSON.parseObject(subState, SubStateBo.class);
        if (Objects.isNull(subStateBo)) {
            return false;
        }

        return Objects.equals(SecondStateEnum.EXPIRED.getCode(), subStateBo.getSecondState());
    }

    private void setSourceUserNames(Page<SelectWorkOrderListResponse> resultPage) {
        if (CollectionUtils.isEmpty(resultPage.getDataList())) {
            return;
        }
        // 获取工单处理人姓名
        Set<Long> sourceUserIds = resultPage.getDataList().stream()
                .map(SelectWorkOrderListResponse::getSourceUserId)
                .filter(userId -> Objects.nonNull(userId) && userId > 0)
                .collect(Collectors.toSet());

        if (CollectionUtils.isEmpty(sourceUserIds)) {
            return;
        }

        Map<Long, String> userIdAndNameMap = userSelectFacade.getUserIdAndNameMap(sourceUserIds);
        if (CollectionUtils.isEmpty(userIdAndNameMap)) {
            return;
        }
        resultPage.getDataList().forEach(data -> userIdAndNameMap.get(data.getSourceUserId()));
    }

    private void setBelongUserNames(Page<SelectWorkOrderListResponse> resultPage) {
        if (CollectionUtils.isEmpty(resultPage.getDataList())) {
            return;
        }
        // 获取工单处理人姓名
        Set<Long> belongUserIds = resultPage.getDataList().stream()
                .map(SelectWorkOrderListResponse::getBelongUserId)
                .filter(userId -> Objects.nonNull(userId) && userId > 0)
                .collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(belongUserIds)) {
            return;
        }
        Map<Long, String> userIdAndNameMap = userSelectFacade.getUserIdAndNameMap(belongUserIds);
        if (CollectionUtils.isEmpty(userIdAndNameMap)) {
            return;
        }
        resultPage.getDataList().forEach(data -> userIdAndNameMap.get(data.getBelongUserId()));
    }

    private void setProcessTitle(WorkorderInfo workorderInfo) {
        if (Objects.equals(WorkOrderType.CUSTOM.getCode(), workorderInfo.getType())) { // 自定义工单详情显示工单备注信息
            workorderInfo.setProcessTitle(workorderInfo.getRemark());
            return;
        }

        List<WorkorderProcess> workOrderProcesses = workorderProcessService.selectByWorkOrderIdAndProcessState(workorderInfo.getId(), workorderInfo.getState());
        if (CollectionUtils.isEmpty(workOrderProcesses)) {
            workorderInfo.setProcessTitle(CharSequenceUtil.EMPTY);
        } else {
            if (workOrderProcesses.size() > 1) {
                workOrderProcesses.sort(Comparator.comparing(WorkorderProcess::getId).reversed());
            }
            workorderInfo.setProcessTitle(workOrderProcesses.get(0).getProcessTitle());
        }
    }

    public WorkOrderNumStatResponse statWorkOrderNums(BaseUserInfo userInfo) {
        WorkOrderNumStatResponse response = new WorkOrderNumStatResponse();
        Long userId = userInfo.getUserId();
        List<WorkOrderStateNum> nums = workorderInfoMapper.statWorkOrderNumsGroupByState(userId, Lists.newArrayList(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.CUSTOM.getCode()));
        int ccTypeNum = workorderInfoMapper.countWorkOrderNum(userId, WorkOrderType.BD_MANAGER_CC.getCode());
        response.setTypeOfCc(ccTypeNum);
        Map<Integer, WorkOrderStateNum> map = CollectionUtils.toMap(nums, WorkOrderStateNum::getState);
        WorkOrderStateNum pending = map.get(WorkOrderState.PENDING.getCode());
        if (pending != null) {
            response.setStateOfPending(pending.getNum());
        }
        WorkOrderStateNum doing = map.get(WorkOrderState.DOING.getCode());
        if (Objects.nonNull(doing)) {
            response.setStateOfPending(response.getStateOfPending() + doing.getNum());
        }

        WorkOrderStateNum finished = map.get(WorkOrderState.FINISHED.getCode());
        if (finished != null) {
            response.setStateOfFinish(finished.getNum());
        }

        // 我创建的数量
        int stateOfCreate = workorderInfoMapper.countCreateWorkOrderNum(userId, WorkOrderType.CUSTOM.getCode());
        response.setStateOfCreate(stateOfCreate);

        return response;
    }

    public SelectWorkOrderResponse selectWorkOrderDetail(Long workOrderId, BaseUserInfo userInfo) {
        WorkorderInfo info = workorderInfoService.getById(workOrderId);
        Asserts.notNullAndReturn(info, "工单不存在");
        if (!info.getBelongUserId().equals(userInfo.getUserId())) {
            throw new ForbiddenException();
        }
        return WorkOrderUtils.convertDetail(info, new SelectWorkOrderResponse());
    }

}
