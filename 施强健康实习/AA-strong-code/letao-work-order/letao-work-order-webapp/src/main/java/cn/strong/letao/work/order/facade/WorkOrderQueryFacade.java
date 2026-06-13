package cn.strong.letao.work.order.facade;

import cn.strong.common.base.Page;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.consts.WorkOrderConst;
import cn.strong.letao.work.order.convert.WorkOrderInfoConvert;
import cn.strong.letao.work.order.convert.WorkOrderInfoRespDtoPgConvert;
import cn.strong.letao.work.order.convert.WorkOrderInfoRespPgConvert;
import cn.strong.letao.work.order.convert.WorkOrderProcessConvert;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoMapper;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoPostGreMapper;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.GroupPendingNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.GroupToBeAllocateNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderProcessResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.DateParseUtil;
import cn.strong.letao.work.order.utils.StringUtil;
import cn.strong.letao.work.task.utils.CollectionUtil;
import cn.strong.letao.work.task.utils.PageUtilPlus;
import cn.strong.mybatis.page.PageAdapter;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 工单查询功能服务
 * @author Mars
 * @date 2023/11/1 17:54
 */
@Service
public class WorkOrderQueryFacade {

    @Resource
    private WorkorderInfoMapper workorderInfoMapper;

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private WorkorderProcessService workorderProcessService;

    @Resource
    private WorkorderInfoPostGreMapper workorderInfoPostGreMapper;

    /**
     * 分组查询待处理工单数
     * @param queryReq 查询请求
     * @return 各归属用户对应的待处理工单数 列表
     */
    public List<GroupPendingNumRespDto> getGroupPendingNum(GroupPendingNumQueryReq queryReq) {
        List<GroupPendingNumRespDto> groupPendingList = workorderInfoMapper.getGroupPendingNum(queryReq);
        addSubGroupPendingList(queryReq, groupPendingList);
        return groupPendingList;
    }

    private void addSubGroupPendingList(GroupPendingNumQueryReq queryReq, List<GroupPendingNumRespDto> groupPendingList) {
        List<Long> dbBelongUserIds = CollectionUtils.convertList(groupPendingList, GroupPendingNumRespDto::getBelongUserId);
        Collection<Long> subBelongUserIds = org.apache.commons.collections4.CollectionUtils.subtract(queryReq.getBelongUserIds(), dbBelongUserIds);
        if (CollectionUtils.isEmpty(subBelongUserIds)) {
            return;
        }
        List<GroupPendingNumRespDto> subGroupPendingList = subBelongUserIds.stream().map(belongUserId -> {
            GroupPendingNumRespDto groupPendingNumRespDto = new GroupPendingNumRespDto();
            groupPendingNumRespDto.setBelongUserId(belongUserId);
            groupPendingNumRespDto.setPendingNum(0L);
            return groupPendingNumRespDto;
        }).collect(Collectors.toList());

        groupPendingList.addAll(subGroupPendingList);
    }

    public List<WorkOrderInfoResp> queryList(QueryWorkOrderListReq queryReq) {
        if (CollectionUtil.isAnyNotNullAndEmpty(queryReq.getIds(), queryReq.getBusinessTypes(), queryReq.getBelongUserIds(), queryReq.getStates())) {
            return Collections.emptyList();
        }

        QueryWrapper<WorkorderInfo> query = Wrappers.query();
        setQuery(queryReq, query);

        PageUtilPlus.setOrderBy(query.lambda(), queryReq.getSortMap(), WorkorderInfo.class);

        if (Objects.nonNull(queryReq.getLimit())) {
            query.last(" LIMIT " + queryReq.getLimit());
        }

        List<WorkorderInfo> workOrderInfoList = workorderInfoService.list(query);
        DateParseUtil.processDefaultTimeToNull(workOrderInfoList);
        return WorkOrderInfoConvert.INSTANCE.toDTOs(workOrderInfoList);
    }

    public List<Long> queryIdList(QueryWorkOrderListReq queryReq) {
        if (CollectionUtil.isAnyNotNullAndEmpty(queryReq.getIds(), queryReq.getBusinessTypes(), queryReq.getBelongUserIds(), queryReq.getStates())) {
            return Collections.emptyList();
        }

        QueryWrapper<WorkorderInfo> query = Wrappers.query();
        setQuery(queryReq, query);

        PageUtilPlus.setOrderBy(query.lambda(), queryReq.getSortMap(), WorkorderInfo.class);

        if (Objects.nonNull(queryReq.getLimit())) {
            query.last(" LIMIT " + queryReq.getLimit());
        }
        query.lambda().select(WorkorderInfo::getId);

        List<WorkorderInfo> workOrderInfoList = workorderInfoService.list(query);
        return CollectionUtils.convertList(workOrderInfoList, WorkorderInfo::getId);
    }

    private void setQuery(QueryWorkOrderListReq queryReq, QueryWrapper<WorkorderInfo> query) {
        query.lambda()
                .in(CollectionUtils.isNotEmpty(queryReq.getIds()), WorkorderInfo::getId, queryReq.getIds())
                // 工单系统目前只有施强健康一个机构，去除后会加快查询
//                .eq(WorkorderInfo::getTenantId, queryReq.getTenantId())
                .in(WorkorderInfo::getSource, Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode()))
                .eq(Objects.nonNull(queryReq.getBelongUserId()), WorkorderInfo::getBelongUserId, queryReq.getBelongUserId())
                .eq(Objects.nonNull(queryReq.getState()), WorkorderInfo::getState, queryReq.getState())
                .eq(Objects.nonNull(queryReq.getBusinessType()), WorkorderInfo::getBusinessType, queryReq.getBusinessType())
                .in(CollectionUtils.isNotEmpty(queryReq.getBelongUserIds()), WorkorderInfo::getBelongUserId, queryReq.getBelongUserIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), WorkorderInfo::getState, queryReq.getStates())
                .in(CollectionUtils.isNotEmpty(queryReq.getBusinessTypes()), WorkorderInfo::getBusinessType, queryReq.getBusinessTypes())
                .ge(Objects.nonNull(queryReq.getCreatedOnFrom()), WorkorderInfo::getCreatedOn, queryReq.getCreatedOnFrom())
                .le(Objects.nonNull(queryReq.getCreatedOnTo()), WorkorderInfo::getCreatedOn, queryReq.getCreatedOnTo())
                .ge(Objects.nonNull(queryReq.getStartTimeFrom()), WorkorderInfo::getStartTime, queryReq.getStartTimeFrom())
                .le(Objects.nonNull(queryReq.getStartTimeTo()), WorkorderInfo::getStartTime, queryReq.getStartTimeTo())
                .ge(Objects.nonNull(queryReq.getDealTimeFrom()), WorkorderInfo::getDealTime, queryReq.getDealTimeFrom())
                .le(Objects.nonNull(queryReq.getDealTimeTo()), WorkorderInfo::getDealTime, queryReq.getDealTimeTo())
                .ge(Objects.nonNull(queryReq.getCompleteTimeFrom()), WorkorderInfo::getCompleteTime, queryReq.getCompleteTimeFrom())
                .le(Objects.nonNull(queryReq.getCompleteTimeTo()), WorkorderInfo::getCompleteTime, queryReq.getCompleteTimeTo())
                .eq(Objects.nonNull(queryReq.getType()), WorkorderInfo::getType, queryReq.getType())
                .in(CollectionUtils.isNotEmpty(queryReq.getTypes()),WorkorderInfo::getType,queryReq.getTypes())
                .eq(Objects.nonNull(queryReq.getStateTag()), WorkorderInfo::getStateTag, queryReq.getStateTag())
                .eq(Objects.nonNull(queryReq.getSuspendTag()), WorkorderInfo::getSuspendTag, queryReq.getSuspendTag())
                .in(CollectionUtils.isNotEmpty(queryReq.getSuspendTags()), WorkorderInfo::getSuspendTag, queryReq.getSuspendTags())
                .eq(Objects.nonNull(queryReq.getRelationSign()), WorkorderInfo::getRelationSign, queryReq.getRelationSign());
        query.eq(Objects.nonNull(queryReq.getUcPatientId()), WorkOrderConst.UC_PATIENT_ID, queryReq.getUcPatientId())
                .eq(Objects.nonNull(queryReq.getUcDoctorId()), WorkOrderConst.UC_DOCTOR_ID, queryReq.getUcDoctorId())
                .eq(Objects.nonNull(queryReq.getDoctorPatientGroupId()), WorkOrderConst.DOCTOR_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getDoctorPatientGroupId()))
                .eq(Objects.nonNull(queryReq.getAssistantPatientGroupId()), WorkOrderConst.ASSISTANT_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getAssistantPatientGroupId()))
                .in(CollectionUtils.isNotEmpty(queryReq.getUcPatientIds()), WorkOrderConst.UC_PATIENT_ID, queryReq.getUcPatientIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getUcDoctorIds()), WorkOrderConst.UC_DOCTOR_ID, queryReq.getUcDoctorIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getDoctorPatientGroupIds()), WorkOrderConst.DOCTOR_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getDoctorPatientGroupIds()))
                .in(CollectionUtils.isNotEmpty(queryReq.getAssistantPatientGroupIds()), WorkOrderConst.ASSISTANT_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getAssistantPatientGroupIds()))
                .eq(Objects.nonNull(queryReq.getAllocateTag()), WorkOrderConst.EXTRA_INFO_ALLOCATE_TAG, queryReq.getAllocateTag())
                .eq(Objects.nonNull(queryReq.getTransferFlag()), WorkOrderConst.EXTRA_INFO_TRANSFER_FLAG, queryReq.getTransferFlag())
                .in(CollectionUtils.isNotEmpty(queryReq.getAllocateTags()), WorkOrderConst.EXTRA_INFO_ALLOCATE_TAG, queryReq.getAllocateTags())
                .eq(Objects.nonNull(queryReq.getGuideConsultGroupId()), WorkOrderConst.EXTRA_INFO_GUIDE_CONSULT_GROUP_ID, queryReq.getGuideConsultGroupId())
                .in(CollectionUtils.isNotEmpty(queryReq.getGuideConsultGroupIds()), WorkOrderConst.EXTRA_INFO_GUIDE_CONSULT_GROUP_ID, queryReq.getGuideConsultGroupIds());
    }

    public Page<WorkOrderInfoResp> queryPage(QueryWorkOrderPageReq queryReq) {
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(queryReq);

        if (CollectionUtil.isAnyNotNullAndEmpty(queryReq.getBusinessTypes(), queryReq.getBelongUserIds(), queryReq.getStates())) {
            return WorkOrderInfoConvert.INSTANCE.toDTOPage(pageAdapter);
        }

        QueryWrapper<WorkorderInfo> query = Wrappers.query();
        setQuery(queryReq, query);

        PageUtilPlus.setOrderBy(query.lambda(), queryReq, WorkorderInfo.class);

        Page<WorkorderInfo> workOrderInfoPage = workorderInfoService.page(pageAdapter, query);
        DateParseUtil.processDefaultTimeToNull(workOrderInfoPage.getDataList());
        return WorkOrderInfoConvert.INSTANCE.toDTOPage(workOrderInfoPage);
    }

    private void setQuery(QueryWorkOrderPageReq queryReq, QueryWrapper<WorkorderInfo> query) {
        query.lambda()
                // 工单系统目前只有施强健康一个机构，去除后会加快查询
//                .eq(WorkorderInfo::getTenantId, queryReq.getTenantId())
                .eq(Objects.nonNull(queryReq.getBelongUserId()), WorkorderInfo::getBelongUserId, queryReq.getBelongUserId())
                .eq(Objects.nonNull(queryReq.getState()), WorkorderInfo::getState, queryReq.getState())
                .eq(Objects.nonNull(queryReq.getBusinessType()), WorkorderInfo::getBusinessType, queryReq.getBusinessType())
                .in(WorkorderInfo::getSource, Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode()))
                .in(CollectionUtils.isNotEmpty(queryReq.getBelongUserIds()), WorkorderInfo::getBelongUserId, queryReq.getBelongUserIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), WorkorderInfo::getState, queryReq.getStates())
                .in(CollectionUtils.isNotEmpty(queryReq.getBusinessTypes()), WorkorderInfo::getBusinessType, queryReq.getBusinessTypes())
                .ge(Objects.nonNull(queryReq.getCreatedOnFrom()), WorkorderInfo::getCreatedOn, queryReq.getCreatedOnFrom())
                .le(Objects.nonNull(queryReq.getCreatedOnTo()), WorkorderInfo::getCreatedOn, queryReq.getCreatedOnTo())
                .ge(Objects.nonNull(queryReq.getStartTimeFrom()), WorkorderInfo::getStartTime, queryReq.getStartTimeFrom())
                .le(Objects.nonNull(queryReq.getStartTimeTo()), WorkorderInfo::getStartTime, queryReq.getStartTimeTo())
                .ge(Objects.nonNull(queryReq.getDealTimeFrom()), WorkorderInfo::getDealTime, queryReq.getDealTimeFrom())
                .le(Objects.nonNull(queryReq.getDealTimeTo()), WorkorderInfo::getDealTime, queryReq.getDealTimeTo())
                .ge(Objects.nonNull(queryReq.getCompleteTimeFrom()), WorkorderInfo::getCompleteTime, queryReq.getCompleteTimeFrom())
                .le(Objects.nonNull(queryReq.getCompleteTimeTo()), WorkorderInfo::getCompleteTime, queryReq.getCompleteTimeTo())
                .eq(Objects.nonNull(queryReq.getType()), WorkorderInfo::getType, queryReq.getType())
                .eq(Objects.nonNull(queryReq.getStateTag()), WorkorderInfo::getStateTag, queryReq.getStateTag());
        query.eq(Objects.nonNull(queryReq.getUcPatientId()), WorkOrderConst.UC_PATIENT_ID, queryReq.getUcPatientId())
                .eq(Objects.nonNull(queryReq.getUcDoctorId()), WorkOrderConst.UC_DOCTOR_ID, queryReq.getUcDoctorId())
                .eq(Objects.nonNull(queryReq.getDoctorPatientGroupId()), WorkOrderConst.DOCTOR_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getDoctorPatientGroupId()))
                .eq(Objects.nonNull(queryReq.getAssistantPatientGroupId()), WorkOrderConst.ASSISTANT_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getAssistantPatientGroupId()))
                .in(CollectionUtils.isNotEmpty(queryReq.getUcPatientIds()), WorkOrderConst.UC_PATIENT_ID, queryReq.getUcPatientIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getUcDoctorIds()), WorkOrderConst.UC_DOCTOR_ID, queryReq.getUcDoctorIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getDoctorPatientGroupIds()), WorkOrderConst.DOCTOR_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getDoctorPatientGroupIds()))
                .in(CollectionUtils.isNotEmpty(queryReq.getAssistantPatientGroupIds()), WorkOrderConst.ASSISTANT_PATIENT_GROUP_ID, StringUtil.addQuoteSymbol(queryReq.getAssistantPatientGroupIds()))
                .eq(Objects.nonNull(queryReq.getAllocateTag()), WorkOrderConst.EXTRA_INFO_ALLOCATE_TAG, queryReq.getAllocateTag())
                .eq(Objects.nonNull(queryReq.getTransferFlag()), WorkOrderConst.EXTRA_INFO_TRANSFER_FLAG, queryReq.getTransferFlag())
                .in(CollectionUtils.isNotEmpty(queryReq.getAllocateTags()), WorkOrderConst.EXTRA_INFO_ALLOCATE_TAG, queryReq.getAllocateTags());
    }

    public List<GroupToBeAllocateNumRespDto> getGroupToBeAllocateNum(GroupToBeAllocateNumQueryReq queryReq) {
        List<GroupToBeAllocateNumRespDto> groupToBeAllocateList = workorderInfoMapper.getGroupToBeAllocateNum(queryReq);
        addSubToBeAllocateList(queryReq, groupToBeAllocateList);
        return groupToBeAllocateList;
    }

    private void addSubToBeAllocateList(GroupToBeAllocateNumQueryReq queryReq, List<GroupToBeAllocateNumRespDto> groupToBeAllocateList) {
        if (CollectionUtils.isEmpty(queryReq.getBusinessTypes())) {
            return;
        }
        List<Integer> dbBusinessTypes = CollectionUtils.convertList(groupToBeAllocateList, GroupToBeAllocateNumRespDto::getBusinessType);
        Collection<Integer> subBusinessTypes = org.apache.commons.collections4.CollectionUtils.subtract(queryReq.getBusinessTypes(), dbBusinessTypes);
        if (CollectionUtils.isEmpty(subBusinessTypes)) {
            return;
        }
        List<GroupToBeAllocateNumRespDto> subGroupPendingList = subBusinessTypes.stream().map(businessType -> {
            GroupToBeAllocateNumRespDto groupToBeAllocateNumRespDto = new GroupToBeAllocateNumRespDto();
            groupToBeAllocateNumRespDto.setBusinessType(businessType);
            groupToBeAllocateNumRespDto.setToBeAllocateNum(0L);
            return groupToBeAllocateNumRespDto;
        }).collect(Collectors.toList());

        groupToBeAllocateList.addAll(subGroupPendingList);
    }

    public List<WorkOrderProcessResp> queryWorkOrderProcess(QueryWorkOrderProcessReq queryReq) {
        if (Objects.isNull(queryReq.getWorkorderId()) && CollectionUtils.isEmpty(queryReq.getWorkorderIds())) {
            throw new ParamValiateException("工单id、工单id列表至少有一个必填");
        }
        List<WorkorderProcess> workOrderProcessList = workorderProcessService.lambdaQuery()
                .eq(Objects.nonNull(queryReq.getWorkorderId()), WorkorderProcess::getWorkorderId, queryReq.getWorkorderId())
                .in(CollectionUtils.isNotEmpty(queryReq.getWorkorderIds()), WorkorderProcess::getWorkorderId, queryReq.getWorkorderIds())
                .eq(Objects.nonNull(queryReq.getWorkorderType()), WorkorderProcess::getWorkorderType, queryReq.getWorkorderType())
                .eq(Objects.nonNull(queryReq.getProcessEventType()), WorkorderProcess::getProcessEventType, queryReq.getProcessEventType())
                .in(CollectionUtils.isNotEmpty(queryReq.getProcessEventTypes()), WorkorderProcess::getProcessEventType, queryReq.getProcessEventTypes())
                .list();
        return WorkOrderProcessConvert.INSTANCE.toDTOs(workOrderProcessList);
    }

    public WorkOrderInfoResp getById(Long id) {
        WorkorderInfo workOrderInfo = workorderInfoService.getById(id);
        return WorkOrderInfoConvert.INSTANCE.toDTO(workOrderInfo);
    }

    public List<WorkOrderInfoResp> queryPostGreList(QueryWorkOrderListReq queryReq) {
        Set<String> doctorPatientGroupIds = queryReq.getDoctorPatientGroupIds();
        if (CollectionUtils.isNotEmpty(doctorPatientGroupIds)) {
            queryReq.setDoctorPatientGroupIds(StringUtil.addQuoteSymbol(doctorPatientGroupIds));
        }
        Set<String> assistantPatientGroupIds = queryReq.getAssistantPatientGroupIds();
        if (CollectionUtils.isNotEmpty(assistantPatientGroupIds)) {
            queryReq.setAssistantPatientGroupIds(StringUtil.addQuoteSymbol(assistantPatientGroupIds));
        }
        Set<String> guideConsultGroupIds = queryReq.getGuideConsultGroupIds();
        if (CollectionUtils.isNotEmpty(guideConsultGroupIds)) {
            queryReq.setGuideConsultGroupIds(StringUtil.addQuoteSymbol(guideConsultGroupIds));
        }
        if (!CollectionUtils.isEmpty(queryReq.getSortMap())) {
            queryReq.setSort(PageUtilPlus.getSort(queryReq.getSortMap()));
        }
        List<WorkorderInfoPostGre> workOrderInfoPostGreList = workorderInfoPostGreMapper.queryPostGreList(queryReq);
        return WorkOrderInfoRespPgConvert.INSTANCE.toDTOs(workOrderInfoPostGreList);
    }

    public List<Long> queryPostGreIdList(QueryWorkOrderListReq queryReq) {
        Set<String> doctorPatientGroupIds = queryReq.getDoctorPatientGroupIds();
        if (CollectionUtils.isNotEmpty(doctorPatientGroupIds)) {
            queryReq.setDoctorPatientGroupIds(StringUtil.addQuoteSymbol(doctorPatientGroupIds));
        }
        Set<String> assistantPatientGroupIds = queryReq.getAssistantPatientGroupIds();
        if (CollectionUtils.isNotEmpty(assistantPatientGroupIds)) {
            queryReq.setAssistantPatientGroupIds(StringUtil.addQuoteSymbol(assistantPatientGroupIds));
        }
        Set<String> guideConsultGroupIds = queryReq.getGuideConsultGroupIds();
        if (CollectionUtils.isNotEmpty(guideConsultGroupIds)) {
            queryReq.setGuideConsultGroupIds(StringUtil.addQuoteSymbol(guideConsultGroupIds));
        }
        if (!CollectionUtils.isEmpty(queryReq.getSortMap())) {
            queryReq.setSort(PageUtilPlus.getSort(queryReq.getSortMap()));
        }
        return workorderInfoPostGreMapper.queryPostGreIdList(queryReq);
    }

    public Page<WorkOrderInfoResp> queryPostGrePage(QueryWorkOrderPageReq queryReq) {
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(queryReq);
        Set<String> doctorPatientGroupIds = queryReq.getDoctorPatientGroupIds();
        if (CollectionUtils.isNotEmpty(doctorPatientGroupIds)) {
            queryReq.setDoctorPatientGroupIds(StringUtil.addQuoteSymbol(doctorPatientGroupIds));
        }
        Set<String> assistantPatientGroupIds = queryReq.getAssistantPatientGroupIds();
        if (CollectionUtils.isNotEmpty(assistantPatientGroupIds)) {
            queryReq.setAssistantPatientGroupIds(StringUtil.addQuoteSymbol(assistantPatientGroupIds));
        }
        Page<WorkorderInfoPostGre> workOrderInfoPostGrePage = workorderInfoPostGreMapper.queryPostGrePage(pageAdapter, queryReq);
        List<WorkorderInfoPostGre> dataList = workOrderInfoPostGrePage.getDataList();
        if (CollectionUtils.isEmpty(dataList)) {
            return WorkOrderInfoRespPgConvert.INSTANCE.toDTOPage(workOrderInfoPostGrePage);
        }

        QueryWorkOrderListReq queryListReq = new QueryWorkOrderListReq();
        queryListReq.setIds(CollectionUtils.convertToSet(dataList, WorkorderInfoPostGre::getId));
        List<WorkorderInfoPostGre> workorderInfoPostGreList = workorderInfoPostGreMapper.queryPostGreList(queryListReq);

        Map<Long, WorkorderInfoPostGre> idToWorkorderMap = workorderInfoPostGreList.stream()
                .collect(Collectors.toMap(WorkorderInfoPostGre::getId, Function.identity()));

        // 根据workOrderIds的顺序重新构建排列后的工单信息列表
        List<WorkorderInfoPostGre> sortedWorkorderInfoPostGreList = dataList.stream()
                .map(WorkorderInfoPostGre::getId)
                .map(idToWorkorderMap::get)
                .collect(Collectors.toList());
        workOrderInfoPostGrePage.setDataList(sortedWorkorderInfoPostGreList);

        return WorkOrderInfoRespPgConvert.INSTANCE.toDTOPage(workOrderInfoPostGrePage);
    }

    public Boolean hasWorkOrder(HasWorkOrderQueryReq queryReq) {
        Long anyOneId = workorderInfoMapper.getAnyOneId(queryReq);
        return Objects.nonNull(anyOneId);
    }

    public Long queryCount(QueryWorkOrderListReq queryReq) {
        QueryWrapper<WorkorderInfo> query = Wrappers.query();
        setQuery(queryReq, query);

        if (Objects.nonNull(queryReq.getLimit())) {
            query.last(" LIMIT " + queryReq.getLimit());
        }

        return workorderInfoService.count(query);
    }

    public Long queryPostGreCount(QueryWorkOrderListReq queryReq) {
        Set<String> doctorPatientGroupIds = queryReq.getDoctorPatientGroupIds();
        if (CollectionUtils.isNotEmpty(doctorPatientGroupIds)) {
            queryReq.setDoctorPatientGroupIds(StringUtil.addQuoteSymbol(doctorPatientGroupIds));
        }
        Set<String> assistantPatientGroupIds = queryReq.getAssistantPatientGroupIds();
        if (CollectionUtils.isNotEmpty(assistantPatientGroupIds)) {
            queryReq.setAssistantPatientGroupIds(StringUtil.addQuoteSymbol(assistantPatientGroupIds));
        }
        Set<String> guideConsultGroupIds = queryReq.getGuideConsultGroupIds();
        if (CollectionUtils.isNotEmpty(guideConsultGroupIds)) {
            queryReq.setGuideConsultGroupIds(StringUtil.addQuoteSymbol(guideConsultGroupIds));
        }
        return workorderInfoPostGreMapper.queryPostGreCount(queryReq);
    }

    public List<WorkOrderInfoResp> getRelationWorkOrder(Long id) {
        WorkorderInfo workorderInfo = workorderInfoService.getById(id);
        if (Objects.isNull(workorderInfo) || Objects.equals(workorderInfo.getRelationSign(), 0L)) {
            return Collections.emptyList();
        }
        QueryWorkOrderListReq orderListReq = new QueryWorkOrderListReq();
        orderListReq.setRelationSign(workorderInfo.getRelationSign());
        orderListReq.setType(workorderInfo.getType());
        return this.queryList(orderListReq);
    }

    public Page<WorkOrderInfoRespDto> queryBdWorkOrderPage(QueryBdWorkOrderPageReq queryReq) {
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(queryReq);
        setErpSnList(queryReq);
        if (Objects.nonNull(queryReq.getParentId())) {
            // 根据健管工单，查询对应关联的bd工单id
            WorkorderInfo adWorkorderInfo = workorderInfoService.getById(queryReq.getParentId());
            if (Objects.isNull(adWorkorderInfo) || Objects.isNull(adWorkorderInfo.getParentId())) {
                return WorkOrderInfoConvert.INSTANCE.toRespDtoPage(pageAdapter);
            }
            queryReq.setBdWorkOrderId(adWorkorderInfo.getParentId());
        }
        Page<WorkorderInfo> workorderInfoPage = workorderInfoService.queryBdWorkOrderPage(pageAdapter, queryReq);
        // 设置bd工单关联健管工单的id
        return setDaWorkOrderId(workorderInfoPage);
    }

    private Page<WorkOrderInfoRespDto> setDaWorkOrderId(Page<WorkorderInfo> workorderInfoPage) {
        Page<WorkOrderInfoRespDto> respDtoPage = WorkOrderInfoConvert.INSTANCE.toRespDtoPage(workorderInfoPage);
        Set<Long> bdIds = respDtoPage.getDataList().stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(bdIds)) {
            return respDtoPage;
        }
        // 通过关联工单id查询健管工单
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = Wrappers.<WorkorderInfo>lambdaQuery()
                .eq(WorkorderInfo::getType, WorkOrderType.DA_FOLLOW.getCode())
                .in(WorkorderInfo::getParentId, bdIds);
        List<WorkorderInfo> daWorkOrders = workorderInfoService.list(queryWrapper);
        Map<Long, WorkorderInfo> daWorkOrderMap = daWorkOrders.stream().collect(Collectors.toMap(WorkorderInfo::getParentId, Function.identity(), (a, b) -> b));
        // 设置bd工单相对应的健管工单
        respDtoPage.getDataList().forEach(i -> {
            WorkorderInfo workorderInfo = daWorkOrderMap.get(i.getId());
            i.setDaWorkOrderId(Objects.nonNull(workorderInfo) ? workorderInfo.getId() : null);
        });
        return respDtoPage;
    }

    private void setErpSnList(QueryBdWorkOrderPageReq queryReq) {
        List<String> erpSnList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(queryReq.getErpSnList())) {
            erpSnList.addAll(queryReq.getErpSnList());
        }
        if (StringUtils.isNotBlank(queryReq.getErpSn())) {
            erpSnList.add(queryReq.getErpSn());
        }
        queryReq.setErpSnList(erpSnList);
    }
}
