package cn.strong.letao.work.order.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Page;
import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.consts.WorkOrderConst;
import cn.strong.letao.work.order.convert.WorkOrderInfoClickHouseConvert;
import cn.strong.letao.work.order.convert.WorkOrderInfoPgConvert;
import cn.strong.letao.work.order.convert.WorkOrderInfoRespDtoPgConvert;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoClickHouseMapper;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoMapper;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoPostGreMapper;
import cn.strong.letao.work.order.exception.NoMatchUserByErpSnException;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderInfoClickHouse;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import cn.strong.letao.work.order.model.dto.AssistantGroupDto;
import cn.strong.letao.work.order.model.dto.BelongWorkOrderCountDto;
import cn.strong.letao.work.order.model.dto.QueryWorkOrderCountDto;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.invalid.OvertimeInvalidReq;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.order.model.request.transfer.SaleChangeEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.PersonWorkOrderNumRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.QueryCountRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.RelationWorkOrderInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.task.UserTaskListResp;
import cn.strong.letao.work.order.model.response.workorder.TodoOrderInfoResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.ConvertUtils;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.order.utils.StringUtil;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.letao.work.task.pojo.TaskTree;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import cn.strong.letao.work.task.utils.PageUtilPlus;
import cn.strong.mybatis.page.PageAdapter;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import cn.strong.permission.enums.IsDeleteEnum;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * <p>
 * 工单信息表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@RefreshScope
@Service
@Slf4j
public class WorkorderInfoServiceImpl extends CustomServiceImpl<WorkorderInfoMapper, WorkorderInfo> implements WorkorderInfoService {

    @Value("${letao.query.pg:false}")
    private Boolean queryPg;

    @Value("${letao.query.pgByClickHouse:false}")
    private Boolean queryPgByClickHouse;

    @Value("${letao.taskOvertime.beforeMinutes:10}")
    private Long taskOvertimeBeforeMinutes;

    @Resource
    private WorkorderInfoMapper workorderInfoMapper;
    @Resource
    private UserSelectFacade userSelectFacade;
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private WorkorderInfoClickHouseMapper workorderInfoClickHouseMapper;
    @Resource
    private WorkorderInfoPostGreMapper workorderInfoPostGreMapper;

    private static final List<Integer> UN_FINAL_STATE_LIST = Arrays.asList(WorkOrderState.TO_BE_CONFIRM.getCode(),
            WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode(), WorkOrderState.DENY.getCode());

    /**
     * 分页查询最大页数
     */
    private static final int PAGE_MAX_SIZE=5000;

    @Override
    public WorkorderInfo getWorkOrderByParentId(Long parentId, Integer type) {
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getParentId, parentId);
        queryWrapper.eq(WorkorderInfo::getType, type);
        queryWrapper.eq(WorkorderInfo::getIsDeleted, Boolean.FALSE);
        queryWrapper.last(" limit 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByParentId(Long parentId) {
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getParentId, parentId);
        queryWrapper.eq(WorkorderInfo::getIsDeleted, Boolean.FALSE);
        return this.list(queryWrapper);
    }

    @Override
    public long getWorkOrderCountByUserId(Long ucDoctorId, Long ucPatientId, Set<Integer> stateSet, Integer businessType, Integer type) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", Boolean.FALSE)
                .in("state", stateSet)
                .eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode())
                .eq("extra_info_ucDoctorId", ucDoctorId)
                .eq("extra_info_ucPatientId", ucPatientId);
        if (Objects.nonNull(businessType)) {
            queryWrapper.eq("business_type", businessType);
        }
        if (type != null) {
            queryWrapper.eq("type", type);
        } else {
            queryWrapper.in("type", getWorkOrderTypeList());
        }
        return this.count(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderListByUserId(Long ucDoctorId, Long ucPatientId, Set<Integer> stateSet, Integer businessType, Integer type) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", Boolean.FALSE)
                .in("state", stateSet)
                .eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode())
                .eq("extra_info_ucDoctorId", ucDoctorId)
                .eq("extra_info_ucPatientId", ucPatientId);
        if (Objects.nonNull(businessType)) {
            queryWrapper.eq("business_type", businessType);
        }
        if (Objects.nonNull(type)) {
            queryWrapper.eq("type", type);
        }
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByPendingState(Long userId, Integer tenantId, Set<Integer> stateSet,List<Long> doctorIdList) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("tenant_id",tenantId);
        queryWrapper.eq("belong_user_id",userId);
        queryWrapper.in("type",getBdTypeSet());
        queryWrapper.in("state",stateSet);
        if (CollectionUtil.isNotEmpty(doctorIdList)) {
            queryWrapper.in("extra_info_ucDoctorId", doctorIdList);
        }
        return list(queryWrapper);
    }

    @Override
    public long getWorkOrderByPatientId(Long ucPatientId, LocalDateTime createdOn, Integer businessType, Long ucDoctorId) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode())
                .eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode())
                .eq("extra_info_ucPatientId", ucPatientId)
                .eq("extra_info_ucDoctorId", ucDoctorId)
                .gt("created_on", createdOn);
        queryWrapper.in("type", getWorkOrderTypeList());
        if (Objects.nonNull(businessType)) {
            queryWrapper.eq("business_type", businessType);
        }
        return this.count(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> queryOvertimeInvalidList(OvertimeInvalidReq overtimeInvalidReq) {
        //工单失效 工单最大的创建时间
        Date invalidDate = DateUtil.addHours(-overtimeInvalidReq.getInvalidTime());
        //工单失效 工单最小的创建时间
        Date minInvalidDate = DateUtil.addHours(invalidDate,-overtimeInvalidReq.getInvalidTime());

        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getTenantId, overtimeInvalidReq.getTenantId());
        queryWrapper.eq(Objects.nonNull(overtimeInvalidReq.getType()), WorkorderInfo::getType, overtimeInvalidReq.getType());
        queryWrapper.in(CollectionUtils.isNotEmpty(overtimeInvalidReq.getStates()), WorkorderInfo::getState, overtimeInvalidReq.getStates());
        queryWrapper.in(CollectionUtils.isNotEmpty(overtimeInvalidReq.getBusinessTypes()), WorkorderInfo::getBusinessType, overtimeInvalidReq.getBusinessTypes());
        queryWrapper.in(CollectionUtils.isNotEmpty(overtimeInvalidReq.getTypes()), WorkorderInfo::getType, overtimeInvalidReq.getTypes());
        queryWrapper.lt(WorkorderInfo::getCreatedOn, invalidDate);
        queryWrapper.gt(WorkorderInfo::getCreatedOn, minInvalidDate);
        queryWrapper.last("limit 1000");
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> queryOverdueList(Integer tenantId) {
        //查询过期时间为昨天
        Date startTime = DateUtil.yesterdayStartTime();
        Date endTime = DateUtil.yesterdayEndTime();

        //查询状态
        Set<Integer> stateSet = new HashSet<>();
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());

        //查询工单业务类型
        Set<Integer> businessType = new HashSet<>();
        businessType.add(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());

        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getTenantId, tenantId);
        queryWrapper.eq(WorkorderInfo::getType, WorkOrderType.BD_REPLY.getCode());
        queryWrapper.ge(WorkorderInfo::getCreatedOn, startTime);
        queryWrapper.le(WorkorderInfo::getCreatedOn, endTime);
        queryWrapper.in(WorkorderInfo::getState, stateSet);
        queryWrapper.in(WorkorderInfo::getBusinessType, businessType);
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> queryOverdueList(Integer tenantId, Integer type, Integer businessType) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tenant_id", tenantId);
        queryWrapper.eq(Objects.nonNull(type), "type", type);
        queryWrapper.eq(Objects.nonNull(businessType), "business_type", businessType);
        queryWrapper.notIn("state", Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.REVOKE.getCode()));
        queryWrapper.lt("timeout_time", LocalDateTime.now());
        queryWrapper.and(wp -> wp.isNull("sub_state_secondState")
                .or()
                .ne("sub_state_secondState", SecondStateEnum.EXPIRED.getCode()));
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByParentIdAndType(Long parentId, Set<Integer> stateSet) {
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getParentId, parentId);
        queryWrapper.eq(WorkorderInfo::getIsDeleted, Boolean.FALSE);
        queryWrapper.in(WorkorderInfo::getState, stateSet);

        Set<Integer> workOrderTypeList = new HashSet<>();
        workOrderTypeList.add(WorkOrderType.BD_REPLY.getCode());
        workOrderTypeList.add(WorkOrderType.DA_FOLLOW.getCode());

        queryWrapper.in(WorkorderInfo::getType, workOrderTypeList);
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByIdAndType(Long workOrderId, Set<Integer> stateSet) {
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getId, workOrderId);
        queryWrapper.eq(WorkorderInfo::getIsDeleted, Boolean.FALSE);
        queryWrapper.in(WorkorderInfo::getState, stateSet);
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByFollUpPlanId(Long follUpPlanId, Set<Integer> stateSet, Integer businessType) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("state", stateSet)
                .eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode())
                .eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode())
                .eq("business_type", businessType);
        queryWrapper.eq("extra_info->'$.follUpPlanId'", follUpPlanId);
        return this.list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByFollUpPlanId(Long follUpPlanId, Set<Integer> stateSet, Set<Integer> businessTypeSet) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("business_type", businessTypeSet);
        queryWrapper.eq("extra_info->'$.follUpPlanId'", follUpPlanId);
        return this.list(queryWrapper);
    }


    @Override
    public List<WorkorderInfo> getWorkOrderByBelongUser(Long belongUserId, Integer state, Integer type) {
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getBelongUserId, belongUserId);
        queryWrapper.eq(WorkorderInfo::getIsDeleted, Boolean.FALSE);
        queryWrapper.eq(WorkorderInfo::getState, state);
        queryWrapper.eq(WorkorderInfo::getType, type);
        return list(queryWrapper);
    }

    @Override
    public List<WorkOrderInfoRespDto> queryWorkOrderList(WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("tenant_id",TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("source", Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode()));
        queryWrapper.in(CollUtil.isNotEmpty(workOrderInfoQueryReq.getWorkOrderIdList()), "id", workOrderInfoQueryReq.getWorkOrderIdList());
        if(workOrderInfoQueryReq.getType()!=null){
            queryWrapper.eq("type",workOrderInfoQueryReq.getType());
        }else {
            List<Integer> workOrderTypeList=getWorkOrderTypeList();
            queryWrapper.in("type",workOrderTypeList);
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getBelongUserErpSn())) {
            Long belongUserId = getUserIdByErpSn(workOrderInfoQueryReq.getBelongUserErpSn());
            queryWrapper.eq("belong_user_id", belongUserId);
        }
        if (workOrderInfoQueryReq.getWorkOrderId() != null) {
            queryWrapper.eq("id", workOrderInfoQueryReq.getWorkOrderId());
        }
        if (workOrderInfoQueryReq.getParentWorkOrderId() != null) {
            queryWrapper.eq("parent_id", workOrderInfoQueryReq.getParentWorkOrderId());
        }
        if (workOrderInfoQueryReq.getBusinessType() != null) {
            queryWrapper.eq("business_type", workOrderInfoQueryReq.getBusinessType());
        }
        if (workOrderInfoQueryReq.getState() != null) {
            queryWrapper.eq("state", workOrderInfoQueryReq.getState());
        }
        if (workOrderInfoQueryReq.getStateList() != null) {
            queryWrapper.in("state", workOrderInfoQueryReq.getStateList());
        }
        if (workOrderInfoQueryReq.getSubState() != null) {
            queryWrapper.eq("sub_state_secondState", workOrderInfoQueryReq.getSubState());
        }
        if (workOrderInfoQueryReq.getTransferFlag() != null) {
            queryWrapper.eq("extra_info->'$.transferFlag'", workOrderInfoQueryReq.getTransferFlag());
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getDoctorPatientGroupId())) {
            queryWrapper.eq("extra_info_doctorPatientGroupId", StringUtil.addQuoteSymbol(workOrderInfoQueryReq.getDoctorPatientGroupId()));
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getAssistantPatientGroupId())) {
            queryWrapper.eq("extra_info_assistantPatientGroupId", StringUtil.addQuoteSymbol(workOrderInfoQueryReq.getAssistantPatientGroupId()));
        }
        if (workOrderInfoQueryReq.getCreateTimeStart() != null) {
            queryWrapper.ge("created_on", workOrderInfoQueryReq.getCreateTimeStart());
        }
        if (workOrderInfoQueryReq.getCreateTimeEnd() != null) {
            queryWrapper.le("created_on", workOrderInfoQueryReq.getCreateTimeEnd());
        }
        if (workOrderInfoQueryReq.getAllocateTimeStart() != null) {
            queryWrapper.ge("start_time", workOrderInfoQueryReq.getAllocateTimeStart());
        }
        if (workOrderInfoQueryReq.getAllocateTimeEnd() != null) {
            queryWrapper.le("start_time", workOrderInfoQueryReq.getAllocateTimeEnd());
        }
        if (workOrderInfoQueryReq.getDealTimeStart() != null) {
            queryWrapper.ge("deal_time", workOrderInfoQueryReq.getDealTimeStart());
        }
        if (workOrderInfoQueryReq.getDealTimeEnd() != null) {
            queryWrapper.le("deal_time", workOrderInfoQueryReq.getDealTimeEnd());
        }
        if (workOrderInfoQueryReq.getCompleteTimeStart() != null) {
            queryWrapper.ge("complete_time", workOrderInfoQueryReq.getCompleteTimeStart());
        }
        if (workOrderInfoQueryReq.getCompleteTimeEnd() != null) {
            queryWrapper.le("complete_time", workOrderInfoQueryReq.getCompleteTimeEnd());
        }
        if (workOrderInfoQueryReq.getName() != null) {
            queryWrapper.and(queryOr -> queryOr.like("extra_info_ucPatientName", workOrderInfoQueryReq.getName())
                    .or().like("extra_info_ucDoctorName", workOrderInfoQueryReq.getName()));
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getReminder())) {
            queryWrapper.like("extra_info->'$.reminder'", workOrderInfoQueryReq.getReminder());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getUcPatientId())) {
            queryWrapper.eq("extra_info_ucPatientId", workOrderInfoQueryReq.getUcPatientId());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getUcDoctorId())) {
            queryWrapper.eq("extra_info_ucDoctorId", workOrderInfoQueryReq.getUcDoctorId());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getUcPatientIdList())) {
            queryWrapper.in("extra_info_ucPatientId", workOrderInfoQueryReq.getUcPatientIdList());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getUcDoctorIdList())) {
            queryWrapper.in("extra_info_ucDoctorId", workOrderInfoQueryReq.getUcDoctorIdList());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getBusinessTypeList())) {
            queryWrapper.in("business_type", workOrderInfoQueryReq.getBusinessTypeList());
        }
        if(StringUtils.isNotBlank(workOrderInfoQueryReq.getAcceptorName())){
            queryWrapper.like("extra_info_acceptorName", workOrderInfoQueryReq.getAcceptorName());
        }
        if (workOrderInfoQueryReq.getIsValid() != null) {
            queryWrapper.eq("state", WorkOrderState.FINISHED.getCode());
            if (Objects.equals(workOrderInfoQueryReq.getIsValid(), 1)) {
                queryWrapper.eq("extra_info->'$.isValid'", workOrderInfoQueryReq.getIsValid());
            } else {
                queryWrapper.and(wp -> wp.isNull("extra_info->'$.isValid'").or().eq("extra_info->'$.isValid'", workOrderInfoQueryReq.getIsValid()));
            }
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getStateTag())) {
            queryWrapper.eq("state_tag", workOrderInfoQueryReq.getStateTag());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getAllocateTag())) {
            queryWrapper.eq("extra_info->'$.allocateTag'", workOrderInfoQueryReq.getAllocateTag());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getAllocatedNumType())) {
            if (workOrderInfoQueryReq.getAllocatedNumType() < 5) {
                queryWrapper.eq("allocated_num", workOrderInfoQueryReq.getAllocatedNumType());
            } else {
                // 查询被分配次数为5次及5次以上
                queryWrapper.ge("allocated_num", workOrderInfoQueryReq.getAllocatedNumType());
            }
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getSuspendTag())) {
            queryWrapper.eq("suspend_tag", workOrderInfoQueryReq.getSuspendTag());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getSuspendTags())) {
            queryWrapper.in("suspend_tag", workOrderInfoQueryReq.getSuspendTags());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getUnAllocatedFlag())) {
            if (Objects.nonNull(workOrderInfoQueryReq.getAllocatedNumType())) {
                return Collections.emptyList();
            }
            Integer queryState = workOrderInfoQueryReq.getState();
            if (Objects.nonNull(queryState) && !WorkOrderState.TO_BE_ALLOCATE.getCode().equals(queryState)) {
                return Collections.emptyList();
            }
            queryWrapper.eq("state", WorkOrderState.TO_BE_ALLOCATE.getCode());
            queryWrapper.le("created_on", LocalDateTime.now().minusHours(workOrderInfoQueryReq.getUnAllocatedFlag()));
            queryWrapper.eq("allocated_num", 0);
        }

        if (workOrderInfoQueryReq.getOrderByModifiedOn() != null) {
            if (workOrderInfoQueryReq.getOrderByModifiedOn() == 1) {
                queryWrapper.orderByDesc("modified_on");
            } else {
                queryWrapper.orderByAsc("modified_on");
            }
        } else {
            PageUtilPlus.setOrderBy(queryWrapper.lambda(), workOrderInfoQueryReq, WorkorderInfo.class);
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getRelationSign())){
            queryWrapper.eq("relation_sign", workOrderInfoQueryReq.getRelationSign());
        }
        queryWrapper.in(CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getPrescriptionIds()), WorkOrderConst.EXTRA_INFO_PRESCRIPTIONID,workOrderInfoQueryReq.getPrescriptionIds());
        queryWrapper.in(CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getPatientMedicationScheduleIds()),WorkOrderConst.PATIENT_MEDICATION_SCHEDULE_ID,workOrderInfoQueryReq.getPatientMedicationScheduleIds());
        queryWrapper.in(CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getSerialNumbers()),WorkOrderConst.EXTRA_INFO_SERIALNUMBER,workOrderInfoQueryReq.getSerialNumbers());

        queryWrapper.last("limit 30000");
        return ConvertUtils.sourceToTarget(list(queryWrapper), WorkOrderInfoRespDto.class);
    }

    private List<Integer> getWorkOrderTypeList() {
        List<Integer> list = new ArrayList<>();
        list.add(WorkOrderType.BD_REPLY.getCode());
        list.add(WorkOrderType.DA_FOLLOW.getCode());
        return list;
    }

    private Long getUserIdByErpSn(String belongUserErpSn) {
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(belongUserErpSn);
        if (userInfo == null) {
            throw new NoMatchUserByErpSnException(belongUserErpSn);
        }
        return userInfo.getUserId();
    }

    @Override
    public WorkOrderInfoRespDto queryById(Long id) {
        WorkorderInfo workorderInfo = getById(id);
//        DateParseUtil.processDefaultTimeToNull(workorderInfo);
        return ConvertUtils.sourceToTarget(workorderInfo, WorkOrderInfoRespDto.class);
    }

    @Override
    public QueryCountRespDto queryCount(String erpSn, Integer type) {
        QueryCountRespDto queryCountDto = new QueryCountRespDto();
        Asserts.notBlank(erpSn, "erp号不能为空");

        List<Integer> states = new ArrayList<>();
        states.add(WorkOrderState.PENDING.getCode());
        states.add(WorkOrderState.DOING.getCode());

        Long userId = getUserIdByErpSn(erpSn);
        List<QueryWorkOrderCountDto> list = workorderInfoMapper.queryCountByState(userId, states, type);
        if (CollectionUtils.isEmpty(list)) {
            return queryCountDto;
        }
        Map<Integer, Integer> map = list.stream().collect(Collectors.toMap(QueryWorkOrderCountDto::getState, QueryWorkOrderCountDto::getCountNum));
        if (map.get(WorkOrderState.PENDING.getCode()) != null) {
            queryCountDto.setPendingCount(map.get(WorkOrderState.PENDING.getCode()));
        }
        if (map.get(WorkOrderState.DOING.getCode()) != null) {
            queryCountDto.setDoingCount(map.get(WorkOrderState.DOING.getCode()));
        }
        return queryCountDto;
    }

    @Override
    public List<WorkOrderInfoRespDto> queryByAssistant(QueryWorkOrderReq workOrderReq) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(workOrderReq.getBelongUserErpSn())) {
            CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(workOrderReq.getBelongUserErpSn());
            queryWrapper.eq("belong_user_id", userInfo.getUserId());
        }
        if (Objects.nonNull(workOrderReq.getWorkOrderId())) {
            queryWrapper.eq("id", workOrderReq.getWorkOrderId());
        }
        if (Objects.nonNull(workOrderReq.getQueryName())) {
            queryWrapper.and(i -> i.like("extra_info_ucPatientName", workOrderReq.getQueryName()).or()
                    .like("extra_info_ucDoctorName", workOrderReq.getQueryName()));
        }
        if (Objects.nonNull(workOrderReq.getBusinessType())) {
            queryWrapper.eq("business_type", workOrderReq.getBusinessType());
        }
        if (Objects.nonNull(workOrderReq.getUcPatientId())) {
            queryWrapper.eq("extra_info_ucPatientId", workOrderReq.getUcPatientId());
        }
        if (Objects.nonNull(workOrderReq.getUcDoctorId())) {
            queryWrapper.eq("extra_info_ucDoctorId", workOrderReq.getUcDoctorId());
        }
        queryWrapper.in("state", globalCommonEventHandler.getPendingState());

        return ConvertUtils.sourceToTarget(this.list(queryWrapper), WorkOrderInfoRespDto.class);
    }

    @Override
    public List<WorkOrderInfoRespDto> queryByDoctorAndPatient(QueryWorkOrderReq workOrderReq) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        if (Objects.nonNull(workOrderReq.getBusinessType())) {
            queryWrapper.eq("business_type", workOrderReq.getBusinessType());
        }
        if (Objects.nonNull(workOrderReq.getUcPatientId())) {
            queryWrapper.eq("extra_info_ucPatientId", workOrderReq.getUcPatientId());
        }
        if (Objects.nonNull(workOrderReq.getUcDoctorId())) {
            queryWrapper.eq("extra_info_ucDoctorId", workOrderReq.getUcDoctorId());
        }
        queryWrapper.in("state", globalCommonEventHandler.getNoInvalidState());

        return ConvertUtils.sourceToTarget(this.list(queryWrapper), WorkOrderInfoRespDto.class);
    }



    @Override
    public Page<WorkOrderInfoRespDto> getWorkInfoPage(QueryWorkInfoPage queryWorkInfoPage) {
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(queryWorkInfoPage);
        QueryWrapper<WorkorderInfo> query = new QueryWrapper<>();
        query.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        if (StringUtils.isNotBlank(queryWorkInfoPage.getBelongUserErpSn())) {
            CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(queryWorkInfoPage.getBelongUserErpSn());
            query.eq("belong_user_id", userInfo.getUserId());
        }
        if (Objects.nonNull(queryWorkInfoPage.getWorkOrderId())) {
            query.eq("id", queryWorkInfoPage.getWorkOrderId());
        }
        if (Objects.nonNull(queryWorkInfoPage.getQueryName())) {
            query.and(i -> i.like("extra_info_ucPatientName", queryWorkInfoPage.getQueryName()).or()
                    .like("extra_info_ucDoctorName", queryWorkInfoPage.getQueryName()));
        }
        if (Objects.nonNull(queryWorkInfoPage.getBusinessType())) {
            query.eq("business_type", queryWorkInfoPage.getBusinessType());
        }
        if (Objects.nonNull(queryWorkInfoPage.getUcPatientId())) {
            query.eq("extra_info_ucPatientId", queryWorkInfoPage.getUcPatientId());
        }
        if (Objects.nonNull(queryWorkInfoPage.getUcDoctorId())) {
            query.eq("extra_info_ucDoctorId", queryWorkInfoPage.getUcDoctorId());
        }
        if (Objects.nonNull(queryWorkInfoPage.getReminder())) {
            query.like("extra_info->'$.reminder'", queryWorkInfoPage.getReminder());
        }
        if (Objects.nonNull(queryWorkInfoPage.getSelectType())) {
            if (queryWorkInfoPage.getSelectType().equals(WorkOrderState.PENDING.getCode())) {
                query.eq("state", WorkOrderState.PENDING.getCode());
            } else if (queryWorkInfoPage.getSelectType().equals(WorkOrderState.DOING.getCode())) {
                query.eq("state", WorkOrderState.DOING.getCode());
            } else if (queryWorkInfoPage.getSelectType().equals(WorkOrderState.INVALID.getCode())) {
                Set<Integer> secondStates = new HashSet<>();
                secondStates.add(SecondStateEnum.CONDITION_INVALID.getCode());
                secondStates.add(SecondStateEnum.OVERTIME_INVALID.getCode());
                query.in("sub_state_secondState", secondStates);
            } else if (queryWorkInfoPage.getSelectType().equals(WorkOrderState.FINISHED.getCode())) {
                query.eq("state", WorkOrderState.FINISHED.getCode());
            } else if (queryWorkInfoPage.getSelectType().equals(WorkOrderState.EXPIRED.getCode())) {
                query.eq("sub_state_secondState", SecondStateEnum.EXPIRED.getCode());
            } else {
                throw new BusinessRequestException(400, "请选择正确的查询类型");
            }
        }
//        query.orderByDesc("priority").orderByAsc("id");
        query.orderByDesc("id");

        IPage<WorkorderInfo> page = this.getBaseMapper().selectPage(pageAdapter, query);
        List<WorkorderInfo> records = page.getRecords();
        if (records.isEmpty()) {
            return PageAdapter.of(page, Collections.emptyList());
        }
        return PageAdapter.of(page, ConvertUtils.sourceToTarget(records, WorkOrderInfoRespDto.class));
    }

    @Override
    public Map<Long, Integer> queryOnDutyWorkOrderNum(List<Long> onDutyList) {
        if (CollectionUtils.isEmpty(onDutyList)) {
            return new HashMap<>();
        }
        //所有工单数统一赋值0
        Map<Long, Integer> onDutyNumMap=new HashMap<>();
        for(Long userId:onDutyList) {
            onDutyNumMap.put(userId, 0);
        }
        //查询医助工单数
        List<BelongWorkOrderCountDto> queryNumList = workorderInfoMapper.queryOnDutyWorkOrderNum(onDutyList);
        if (CollectionUtils.isEmpty(queryNumList)) {
            return onDutyNumMap;
        }
        Map<Long, Integer> queryNumMap = queryNumList.stream().collect(Collectors.toMap(BelongWorkOrderCountDto::getBelongUserId, BelongWorkOrderCountDto::getCountNum));
        onDutyNumMap.putAll(queryNumMap);
        return onDutyNumMap;
    }

    @Override
    public Page<WorkOrderInfoRespDto> queryWorkOrderListByPage(WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        if(workOrderInfoQueryReq.getCurPage()!=null && workOrderInfoQueryReq.getCurPage()>PAGE_MAX_SIZE){
            throw new BusinessRequestException(400,"查询数量过大");
        }
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(workOrderInfoQueryReq);

        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("tenant_id",TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("source", Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode()));
        queryWrapper.in(CollUtil.isNotEmpty(workOrderInfoQueryReq.getWorkOrderIdList()), "id", workOrderInfoQueryReq.getWorkOrderIdList());
        if(workOrderInfoQueryReq.getType()!=null){
            queryWrapper.eq("type",workOrderInfoQueryReq.getType());
        }else {
            List<Integer> workOrderTypeList=getWorkOrderTypeList();
            queryWrapper.in("type",workOrderTypeList);
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getBelongUserErpSn())) {
            Long belongUserId = getUserIdByErpSn(workOrderInfoQueryReq.getBelongUserErpSn());
            queryWrapper.eq("belong_user_id", belongUserId);
        }
        if (workOrderInfoQueryReq.getWorkOrderId() != null) {
            queryWrapper.eq("id", workOrderInfoQueryReq.getWorkOrderId());
        }
        if (workOrderInfoQueryReq.getBusinessType() != null) {
            queryWrapper.eq("business_type", workOrderInfoQueryReq.getBusinessType());
        }
        if (workOrderInfoQueryReq.getState() != null) {
            queryWrapper.eq("state", workOrderInfoQueryReq.getState());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getStateList())) {
            queryWrapper.in("state", workOrderInfoQueryReq.getStateList());
        }
        if (workOrderInfoQueryReq.getSubState() != null) {
            queryWrapper.eq("sub_state_secondState", workOrderInfoQueryReq.getSubState());
        }
        if (workOrderInfoQueryReq.getTransferFlag() != null) {
            queryWrapper.eq("extra_info->'$.transferFlag'", workOrderInfoQueryReq.getTransferFlag());
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getDoctorPatientGroupId())) {
            queryWrapper.eq("extra_info_doctorPatientGroupId", StringUtil.addQuoteSymbol(workOrderInfoQueryReq.getDoctorPatientGroupId()));
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getAssistantPatientGroupId())) {
            queryWrapper.eq("extra_info_assistantPatientGroupId", StringUtil.addQuoteSymbol(workOrderInfoQueryReq.getAssistantPatientGroupId()));
        }
        if (workOrderInfoQueryReq.getCreateTimeStart() != null) {
            queryWrapper.ge("created_on", workOrderInfoQueryReq.getCreateTimeStart());
        }
        if (workOrderInfoQueryReq.getCreateTimeEnd() != null) {
            queryWrapper.le("created_on", workOrderInfoQueryReq.getCreateTimeEnd());
        }
        if (workOrderInfoQueryReq.getAllocateTimeStart() != null) {
            queryWrapper.ge("start_time", workOrderInfoQueryReq.getAllocateTimeStart());
        }
        if (workOrderInfoQueryReq.getAllocateTimeEnd() != null) {
            queryWrapper.le("start_time", workOrderInfoQueryReq.getAllocateTimeEnd());
        }
        if (workOrderInfoQueryReq.getDealTimeStart() != null) {
            queryWrapper.ge("deal_time", workOrderInfoQueryReq.getDealTimeStart());
        }
        if (workOrderInfoQueryReq.getDealTimeEnd() != null) {
            queryWrapper.le("deal_time", workOrderInfoQueryReq.getDealTimeEnd());
        }
        if (workOrderInfoQueryReq.getCompleteTimeStart() != null) {
            queryWrapper.ge("complete_time", workOrderInfoQueryReq.getCompleteTimeStart());
        }
        if (workOrderInfoQueryReq.getCompleteTimeEnd() != null) {
            queryWrapper.le("complete_time", workOrderInfoQueryReq.getCompleteTimeEnd());
        }
        if (workOrderInfoQueryReq.getName() != null) {
            queryWrapper.and(queryOr -> queryOr.like("extra_info_ucPatientName", workOrderInfoQueryReq.getName())
                    .or().like("extra_info_ucDoctorName", workOrderInfoQueryReq.getName()));
        }
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getReminder())) {
            queryWrapper.like("extra_info->'$.reminder'", workOrderInfoQueryReq.getReminder());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getUcPatientId())) {
            queryWrapper.eq("extra_info_ucPatientId", workOrderInfoQueryReq.getUcPatientId());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getUcDoctorId())) {
            queryWrapper.eq("extra_info_ucDoctorId", workOrderInfoQueryReq.getUcDoctorId());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getUcPatientIdList())) {
            queryWrapper.in("extra_info_ucPatientId", workOrderInfoQueryReq.getUcPatientIdList());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getUcDoctorIdList())) {
            queryWrapper.in("extra_info_ucDoctorId", workOrderInfoQueryReq.getUcDoctorIdList());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getBusinessTypeList())) {
            queryWrapper.in("business_type", workOrderInfoQueryReq.getBusinessTypeList());
        }
        if(StringUtils.isNotBlank(workOrderInfoQueryReq.getAcceptorName())){
            queryWrapper.like("extra_info_acceptorName", workOrderInfoQueryReq.getAcceptorName());
        }
        if (workOrderInfoQueryReq.getIsValid() != null) {
            // isValid字段仅供茴茴查询使用，该逻辑是为了方便茴茴业务逻辑统一处理
            queryWrapper.eq("state", WorkOrderState.FINISHED.getCode());
            if (Objects.equals(workOrderInfoQueryReq.getIsValid(), 1)) {
                queryWrapper.eq("extra_info->'$.isValid'", workOrderInfoQueryReq.getIsValid());
            } else {
                queryWrapper.and(wp -> wp.isNull("extra_info->'$.isValid'")
                        .or()
                        .eq("extra_info->'$.isValid'", workOrderInfoQueryReq.getIsValid()));
            }
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getStateTag())){
            queryWrapper.eq("state_tag", workOrderInfoQueryReq.getStateTag());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getAllocateTag())){
            queryWrapper.eq("extra_info->'$.allocateTag'", workOrderInfoQueryReq.getAllocateTag());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getSuspendTag())) {
            queryWrapper.eq("suspend_tag", workOrderInfoQueryReq.getSuspendTag());
        }
        if (CollectionUtils.isNotEmpty(workOrderInfoQueryReq.getSuspendTags())) {
            queryWrapper.in("suspend_tag", workOrderInfoQueryReq.getSuspendTags());
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getAllocatedNumType())) {
            if (workOrderInfoQueryReq.getAllocatedNumType() < 5) {
                queryWrapper.eq("allocated_num", workOrderInfoQueryReq.getAllocatedNumType());
            } else {
                // 查询被分配次数为5次及5次以上
                queryWrapper.ge("allocated_num", workOrderInfoQueryReq.getAllocatedNumType());
            }
        }
        if (Objects.nonNull(workOrderInfoQueryReq.getUnAllocatedFlag())) {
            if (Objects.nonNull(workOrderInfoQueryReq.getAllocatedNumType())) {
                return PageAdapter.of(pageAdapter, Collections.emptyList());
            }
            Integer queryState = workOrderInfoQueryReq.getState();
            if (Objects.nonNull(queryState) && !WorkOrderState.TO_BE_ALLOCATE.getCode().equals(queryState)) {
                return PageAdapter.of(pageAdapter, Collections.emptyList());
            }
            queryWrapper.eq("state", WorkOrderState.TO_BE_ALLOCATE.getCode());
            queryWrapper.le("created_on", LocalDateTime.now().minusHours(workOrderInfoQueryReq.getUnAllocatedFlag()));
            queryWrapper.eq("allocated_num", 0);
        }

        if (workOrderInfoQueryReq.getOrderByModifiedOn() != null) {
            if (workOrderInfoQueryReq.getOrderByModifiedOn() == 1) {
                queryWrapper.orderByDesc("modified_on");
            } else {
                queryWrapper.orderByAsc("modified_on");
            }
        } else {
            PageUtilPlus.setOrderBy(queryWrapper.lambda(), workOrderInfoQueryReq, WorkorderInfo.class);
        }

        IPage<WorkorderInfo> page = this.getBaseMapper().selectPage(pageAdapter, queryWrapper);
        List<WorkorderInfo> records = page.getRecords();
        if (records.isEmpty()) {
            return PageAdapter.of(page, Collections.emptyList());
        }
        return PageAdapter.of(page, ConvertUtils.sourceToTarget(records, WorkOrderInfoRespDto.class));
    }

    @Override
    public Page<WorkOrderInfoRespDto> queryWorkOrderListByClickHousePage(WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        if (workOrderInfoQueryReq.getCurPage() != null && workOrderInfoQueryReq.getCurPage() > PAGE_MAX_SIZE) {
            throw new BusinessRequestException(400, "查询数量过大");
        }
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(workOrderInfoQueryReq);

        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getBelongUserErpSn())) {
            Long belongUserId = getUserIdByErpSn(workOrderInfoQueryReq.getBelongUserErpSn());
            workOrderInfoQueryReq.setLongBelongUserId(belongUserId);
        }
        if (!CollectionUtils.isEmpty(workOrderInfoQueryReq.getSortMap())) {
            workOrderInfoQueryReq.setSort(PageUtilPlus.getSort(workOrderInfoQueryReq.getSortMap()));
        }
        Page<WorkorderInfoClickHouse> workorderInfoPage = workorderInfoClickHouseMapper.queryPage(pageAdapter, workOrderInfoQueryReq);
        List<WorkorderInfoClickHouse> dataList = workorderInfoPage.getDataList();
        if (CollectionUtils.isEmpty(dataList)) {
            return WorkOrderInfoClickHouseConvert.INSTANCE.toDTOPage(workorderInfoPage);
        }

        WorkOrderInfoQueryReq queryReq = new WorkOrderInfoQueryReq();
        queryReq.setWorkOrderIdList(CollectionUtils.convertList(dataList, WorkorderInfoClickHouse::getId));
        queryReq.setLimit(dataList.size());
        List<WorkorderInfoClickHouse> workorderInfoPostGreList = workorderInfoClickHouseMapper.queryList(queryReq);

        Map<Long, WorkorderInfoClickHouse> idToWorkorderMap = workorderInfoPostGreList.stream()
                .collect(Collectors.toMap(WorkorderInfoClickHouse::getId, Function.identity()));

        // 根据workOrderIds的顺序重新构建排列后的工单信息列表
        List<WorkorderInfoClickHouse> sortedWorkorderInfoPostGreList = dataList.stream()
                .map(WorkorderInfoClickHouse::getId)
                .map(idToWorkorderMap::get)
                .collect(Collectors.toList());
        workorderInfoPage.setDataList(sortedWorkorderInfoPostGreList);

        return WorkOrderInfoClickHouseConvert.INSTANCE.toDTOPage(workorderInfoPage);
    }

    @Override
    public Page<WorkOrderInfoRespDto> queryWorkOrderListByPostGrePage(WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        if (queryPgByClickHouse) {
            log.info("queryWorkOrderListByPostGrePage通过clickhouse查询优化");
            return queryWorkOrderListByClickHousePage(workOrderInfoQueryReq);
        }

        if (workOrderInfoQueryReq.getCurPage() != null && workOrderInfoQueryReq.getCurPage() > PAGE_MAX_SIZE) {
            throw new BusinessRequestException(400, "查询数量过大");
        }
        PageAdapter<WorkorderInfo> pageAdapter = PageAdapter.of(workOrderInfoQueryReq);

        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getBelongUserErpSn())) {
            Long belongUserId = getUserIdByErpSn(workOrderInfoQueryReq.getBelongUserErpSn());
            workOrderInfoQueryReq.setLongBelongUserId(belongUserId);
        }
        if (!CollectionUtils.isEmpty(workOrderInfoQueryReq.getSortMap())) {
            workOrderInfoQueryReq.setSort(PageUtilPlus.getSort(workOrderInfoQueryReq.getSortMap()));
        }
        Page<WorkorderInfoPostGre> workorderInfoPage = workorderInfoPostGreMapper.queryPage(pageAdapter, workOrderInfoQueryReq);
        List<WorkorderInfoPostGre> dataList = workorderInfoPage.getDataList();
        if (CollectionUtils.isEmpty(dataList)) {
            return WorkOrderInfoRespDtoPgConvert.INSTANCE.toDTOPage(workorderInfoPage);
        }

        QueryWorkOrderListReq queryReq = new QueryWorkOrderListReq();
        queryReq.setIds(CollectionUtils.convertToSet(dataList, WorkorderInfoPostGre::getId));
        queryReq.setLimit(dataList.size());
        List<WorkorderInfoPostGre> workorderInfoPostGreList = workorderInfoPostGreMapper.queryPostGreList(queryReq);

        Map<Long, WorkorderInfoPostGre> idToWorkorderMap = workorderInfoPostGreList.stream()
                .collect(Collectors.toMap(WorkorderInfoPostGre::getId, Function.identity()));

        // 根据workOrderIds的顺序重新构建排列后的工单信息列表
        List<WorkorderInfoPostGre> sortedWorkorderInfoPostGreList = dataList.stream()
                .map(WorkorderInfoPostGre::getId)
                .map(idToWorkorderMap::get)
                .collect(Collectors.toList());
        workorderInfoPage.setDataList(sortedWorkorderInfoPostGreList);

        return WorkOrderInfoRespDtoPgConvert.INSTANCE.toDTOPage(workorderInfoPage);
    }

    @Override
    public List<WorkOrderInfoRespDto> queryWorkOrderListByPostGre(WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        if (StringUtils.isNotBlank(workOrderInfoQueryReq.getBelongUserErpSn())) {
            Long belongUserId = getUserIdByErpSn(workOrderInfoQueryReq.getBelongUserErpSn());
            workOrderInfoQueryReq.setLongBelongUserId(belongUserId);
        }
        if (!CollectionUtils.isEmpty(workOrderInfoQueryReq.getSortMap())) {
            workOrderInfoQueryReq.setSort(PageUtilPlus.getSort(workOrderInfoQueryReq.getSortMap()));
        }
        List<WorkorderInfoPostGre> workorderInfoList = workorderInfoPostGreMapper.queryList(workOrderInfoQueryReq);
        return WorkOrderInfoRespDtoPgConvert.INSTANCE.toDTOs(workorderInfoList);
    }

    @Override
    public List<WorkorderInfo> queryUntreatedWorkOrder(QueryWorkOrderListReq queryReq) {
        return workorderInfoMapper.queryUntreatedWorkOrder(queryReq);
    }

    @Override
    public List<QueryWorkOrderCountDto> queryCountBySates(QueryAllCountReqDto queryAllCountReqDto) {
        Asserts.notNull(queryAllCountReqDto, "queryAllCountReqDto不能为空");
        if(StringUtils.isBlank(queryAllCountReqDto.getErpSn()) && CollectionUtils.isEmpty(queryAllCountReqDto.getUcDoctorIdList())){
            Asserts.notNull(null,"erp号,医生id列表不能都为空");
        }
        Asserts.notNull(queryAllCountReqDto.getType(), "工单类型不能为空");
        if (CollectionUtils.isEmpty(queryAllCountReqDto.getStateList())) {
            queryAllCountReqDto.setStateList(getDefaultState());
        }

        Long userId = null;
        if(StringUtils.isNotBlank(queryAllCountReqDto.getErpSn())){
            userId=getUserIdByErpSn(queryAllCountReqDto.getErpSn());
        }
        return workorderInfoMapper.queryCountByStateType(userId, queryAllCountReqDto.getStateList(),
                queryAllCountReqDto.getType(),queryAllCountReqDto.getUcDoctorIdList());
    }

    @Override
    public Map<Long, Set<String>> queryExistGroup(List<Long> usableList) {
        if (CollectionUtils.isEmpty(usableList)) {
            return new HashMap<>();
        }
        //查询可用医助已有群主列表
        List<AssistantGroupDto> groupDtoList = workorderInfoMapper.queryExistGroup(usableList);
        if (CollectionUtils.isEmpty(groupDtoList)) {
            return new HashMap<>();
        }
        Map<Long, Set<String>> existGroupMap = new HashMap<>();
        for (AssistantGroupDto assistantGroupDto : groupDtoList) {
            addExistGroupMap(existGroupMap, assistantGroupDto);
        }
        return existGroupMap;
    }

    @Override
    public List<WorkorderInfo> queryToBeAllocateWorkOrder(Integer onceWorkOrderLimit, Integer tenantId) {
        return workorderInfoMapper.queryToBeAllocateWorkOrder(onceWorkOrderLimit, tenantId);
    }

    @Override
    public List<RelationWorkOrderInfo> queryRelationList(Long workOrderId) {
        List<RelationWorkOrderInfo> workOrderIdList = new ArrayList<>();

        WorkorderInfo workOrderInfo = getById(workOrderId);
        Asserts.notNull(workOrderInfo, "id对应的工单不存在:" + workOrderId);

        //查询关联的列表
        List<WorkorderInfo> relationInfoList = queryRelationInfoList(workOrderInfo);
        if (CollectionUtils.isEmpty(relationInfoList)) {
            //不存在私聊，群聊时，关联工单为空 返回自己
            workOrderIdList.add(ConvertUtils.sourceToTarget(workOrderInfo, RelationWorkOrderInfo.class));
            return workOrderIdList;
        }
        workOrderIdList.addAll(ConvertUtils.sourceToTarget(relationInfoList, RelationWorkOrderInfo.class));
        return workOrderIdList;
    }

    @Override
    public List<WorkorderInfo> queryRelationList(WorkorderInfo workorderInfo) {
        if (Objects.isNull(workorderInfo)) {
            return Collections.emptyList();
        }
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        Long ucDoctorId = healthExtraInfo.getUcDoctorId();
        Long ucPatientId = healthExtraInfo.getUcPatientId();
        if (Objects.isNull(ucDoctorId) && Objects.isNull(ucPatientId)) {
            return Collections.emptyList();
        }
        //查询关联工单
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        if (Objects.nonNull(ucDoctorId) && Objects.nonNull(ucPatientId)) {
            queryWrapper.and(wrapper -> wrapper.eq("extra_info_ucDoctorId", ucDoctorId).eq("extra_info_ucPatientId", ucPatientId));
        }
        if (Objects.nonNull(ucDoctorId) && Objects.isNull(ucPatientId)) {
            queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        }
        if (Objects.nonNull(ucPatientId) && Objects.isNull(ucDoctorId)) {
            queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        }
        queryWrapper.ne("deal_time", MIN_LOCAL_DATE_TIME);
        return list(queryWrapper);
    }

    private List<WorkorderInfo> queryRelationInfoList(WorkorderInfo workOrderInfo) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
        String doctorPatientGroupId = healthExtraInfo.getDoctorPatientGroupId();
        String assistantPatientGroupId = healthExtraInfo.getAssistantPatientGroupId();
        if (StringUtils.isBlank(doctorPatientGroupId) && StringUtils.isBlank(assistantPatientGroupId)) {
            return null;
        }
        //查询关联工单
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("belong_user_id", workOrderInfo.getBelongUserId());
        queryWrapper.in("state", getPendingState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        if (StringUtils.isNotBlank(doctorPatientGroupId) && StringUtils.isNotBlank(assistantPatientGroupId)) {
            queryWrapper.and(queryOr -> queryOr.eq("extra_info_doctorPatientGroupId", StringUtil.addQuoteSymbol(doctorPatientGroupId)).or()
                    .eq("extra_info_assistantPatientGroupId", StringUtil.addQuoteSymbol(assistantPatientGroupId)));
        }
        if (StringUtils.isNotBlank(doctorPatientGroupId) && StringUtils.isBlank(assistantPatientGroupId)) {
            queryWrapper.eq("extra_info_doctorPatientGroupId", StringUtil.addQuoteSymbol(doctorPatientGroupId));
        }
        if (StringUtils.isBlank(doctorPatientGroupId) && StringUtils.isNotBlank(assistantPatientGroupId)) {
            queryWrapper.eq("extra_info_assistantPatientGroupId", StringUtil.addQuoteSymbol(assistantPatientGroupId));
        }
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getByIds(List<Long> workOrderIdList) {
        if (CollectionUtils.isEmpty(workOrderIdList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(WorkorderInfo::getId, workOrderIdList);
        return list(queryWrapper);
    }

    @Override
    public long queryCountByPatientBusinessType(Long ucPatientId, Integer businessType, Set<Integer> stateSet) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("business_type", businessType);
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        return count(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getWorkOrderByUcPatientId(Long ucPatientId, Set<Integer> stateSet, Integer businessType) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("business_type", businessType);
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> getByAssistantPatientGroupId(String assistantPatientGroupId, Set<Integer> stateSet, Integer businessType) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_assistantPatientGroupId", StringUtil.addQuoteSymbol(assistantPatientGroupId));
        queryWrapper.eq("business_type", businessType);
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("type", getWorkOrderTypeList());
        return list(queryWrapper);
    }

    @Override
    public WorkOrderInfoRespDto queryLastPrescription(Long ucPatientId, Long ucDoctorId, String erpSn) {
        WorkorderInfo workorderInfo = workorderInfoMapper.queryLastPrescription(ucPatientId, ucDoctorId, erpSn);
        return ConvertUtils.sourceToTarget(workorderInfo, WorkOrderInfoRespDto.class);
    }

    @Override
    public WorkorderInfo queryToBePayByPrescriptionId(Long prescriptionId, Integer workOrderType, Set<Integer> stateSet) {
        if (BooleanUtil.isTrue(queryPg)) {
            log.info("queryToBePayByPrescriptionId使用pg查询, prescriptionId={}", prescriptionId);
            WorkorderInfoPostGre workorderInfoPostGre = workorderInfoPostGreMapper.queryToBePayByPrescriptionId(prescriptionId, workOrderType, stateSet);
            return WorkOrderInfoPgConvert.INSTANCE.toDTO(workorderInfoPostGre);
        }

        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_prescriptionId", prescriptionId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.TO_BE_PAY.getCode());
        queryWrapper.eq("type", workOrderType);
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("is_deleted", Boolean.FALSE);
        queryWrapper.last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> queryOverDueList(Set<Integer> businessTypeSet) {
        //待支付工单,续方工单过期
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.in("business_type",businessTypeSet);
        queryWrapper.eq("state",WorkOrderState.PENDING.getCode());
        queryWrapper.in("type",getBdTypeSet());
        queryWrapper.ge("timeout_time", DateUtil.minSecondsOfMinutes(new Date()));
        queryWrapper.le("timeout_time", DateUtil.maxSecondsOfMinutes(new Date()));
        queryWrapper.eq("is_deleted", Boolean.FALSE);
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> queryOverDueList(OverdueEventReq req) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(Objects.nonNull(req.getBusinessType()), "business_type", req.getBusinessType());
        queryWrapper.eq(Objects.nonNull(req.getState()), "state", req.getState());
        queryWrapper.in(CollectionUtils.isNotEmpty(req.getBusinessTypes()), "business_type", req.getBusinessTypes());
        queryWrapper.in(CollectionUtils.isNotEmpty(req.getStates()), "state", req.getStates());
        queryWrapper.eq(Objects.nonNull(req.getType()), "type", req.getType());
        queryWrapper.in(CollectionUtils.isNotEmpty(req.getTypes()), "type", req.getTypes());
        Date date = new Date();
        queryWrapper.ge("timeout_time", DateUtil.minSecondsOfMinutes(date));
        queryWrapper.le("timeout_time", DateUtil.maxSecondsOfMinutes(date));
        return list(queryWrapper);
    }

    private Set<Integer> getBdTypeSet() {
        Set<Integer> typeSet=new HashSet<>();
        typeSet.add(WorkOrderType.BD_REPLY.getCode());
        typeSet.add(WorkOrderType.AGENT.getCode());
        return typeSet;
    }

    @Override
    public List<WorkorderInfo> queryToBePayListByPrescriptionId(Long prescriptionId, Set<Integer> workOrderTypeSet, Set<Integer> stateSet) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_prescriptionId", prescriptionId);
        queryWrapper.eq("business_type", WorkOrderBusinessType.TO_BE_PAY.getCode());
        queryWrapper.in("type", workOrderTypeSet);
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("is_deleted", Boolean.FALSE);
        return list(queryWrapper);
    }

    @Override
    public List<WorkorderInfo> queryOverdueList(Set<Integer> businessType) {
        //查询过期时间为昨天
        Date startTime = DateUtil.yesterdayStartTime();
        Date endTime = DateUtil.yesterdayEndTime();

        //查询状态
        Set<Integer> stateSet = new HashSet<>();
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());

        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getTenantId, TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq(WorkorderInfo::getType, WorkOrderType.BD_REPLY.getCode());
        queryWrapper.ge(WorkorderInfo::getCreatedOn, startTime);
        queryWrapper.le(WorkorderInfo::getCreatedOn, endTime);
        queryWrapper.in(WorkorderInfo::getState, stateSet);
        queryWrapper.in(WorkorderInfo::getBusinessType, businessType);
        return list(queryWrapper);
    }

    @Override
    public List<PersonWorkOrderNumRespDto> queryCompleteCount(Date startTime, Date endTime) {
        Assert.notNull(startTime, "开始时间不能为空");
        Assert.notNull(endTime, "结束时间不能为空");
        List<PersonWorkOrderNumRespDto> numList = null;
        if (BooleanUtil.isTrue(queryPg)) {
            log.info("queryCompleteCount使用pg查询");
            numList = workorderInfoPostGreMapper.queryCompleteCount(startTime, endTime);
            if (CollectionUtils.isEmpty(numList)) {
                return numList;
            }
        } else {
            log.info("queryCompleteCount使用mysql查询");
            numList = workorderInfoMapper.queryCompleteCount(startTime, endTime);
            if (CollectionUtils.isEmpty(numList)) {
                return numList;
            }
            //转换去掉字符串的""号
            removeQuotationMarks(numList);
        }
        return numList;
    }

    @Override
    public List<WorkOrderInfoRespDto> queryByIds(List<Long> ids) {
        Assert.isTrue(CollectionUtils.isNotEmpty(ids), "ids不能为空");
        return ConvertUtils.sourceToTarget(getByIds(ids), WorkOrderInfoRespDto.class);
    }

    private void removeQuotationMarks(List<PersonWorkOrderNumRespDto> list) {
        for (PersonWorkOrderNumRespDto personWorkOrderNumRespDto : list) {
            if (StringUtils.isNotBlank(personWorkOrderNumRespDto.getErpSn())) {
                personWorkOrderNumRespDto.setErpSn(personWorkOrderNumRespDto.getErpSn().replaceAll("\"", ""));
            }
            if (StringUtils.isNotBlank(personWorkOrderNumRespDto.getAcceptorName())) {
                personWorkOrderNumRespDto.setAcceptorName(personWorkOrderNumRespDto.getAcceptorName().replaceAll("\"", ""));
            }
        }

    }


    /**
     * 待处理/处理中
     */
    private Set<Integer> getPendingState() {
        Set<Integer> stateList = new HashSet<>();
        stateList.add(WorkOrderState.PENDING.getCode());
        stateList.add(WorkOrderState.DOING.getCode());
        return stateList;
    }

    private void addExistGroupMap(Map<Long, Set<String>> existGroupMap, AssistantGroupDto assistantGroupDto) {
        //map中key不存在,先添加key
        if (!existGroupMap.containsKey(assistantGroupDto.getBelongUserId())) {
            Set<String> groupIdSet = new HashSet<>();
            existGroupMap.put(assistantGroupDto.getBelongUserId(), groupIdSet);
        }

        //添加userId 对应的处理群id
        if (StringUtils.isNotBlank(assistantGroupDto.getAssistantPatientGroupId())) {
            existGroupMap.get(assistantGroupDto.getBelongUserId()).add(assistantGroupDto.getAssistantPatientGroupId().replace("\"", ""));
        }
        if (StringUtils.isNotBlank(assistantGroupDto.getDoctorPatientGroupId())) {
            existGroupMap.get(assistantGroupDto.getBelongUserId()).add(assistantGroupDto.getDoctorPatientGroupId().replace("\"", ""));
        }
    }

    private List<Integer> getDefaultState() {
        List<Integer> list = new ArrayList<>();
        list.add(WorkOrderState.PENDING.getCode());
        list.add(WorkOrderState.DOING.getCode());
        list.add(WorkOrderState.FINISHED.getCode());
        list.add(WorkOrderState.INVALID.getCode());
        return list;
    }


    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessPage(UserTaskQueryReq queryReq) {
        return this.baseMapper.selectTaskPage(queryReq);

    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessFlowPage(UserTaskQueryReq queryReq) {
        LambdaQueryWrapper<WorkorderInfo> query = new LambdaQueryWrapper<>();
        query.or(CollectionUtils.isNotEmpty(queryReq.getCreatedBy()), item -> item.in(WorkorderInfo::getCreatedBy, queryReq.getCreatedBy()));
        query.or(CollectionUtils.isNotEmpty(queryReq.getExecuteBy()), item -> item.in(WorkorderInfo::getBelongUserId, queryReq.getExecuteBy()));
        query.between(Objects.nonNull(queryReq.getStartTime()) && Objects.nonNull(queryReq.getEndTime()), WorkorderInfo::getStartTime, queryReq.getStartTime(), queryReq.getEndTime());
        query.orderByDesc(WorkorderInfo::getStartTime);
        return this.getBaseMapper().selectPage(queryReq, query);
    }

    @Override
    public WorkorderInfo getByIdAndOrgId(Long id, Long orgId) {
        LambdaQueryWrapper<WorkorderInfo> query = new LambdaQueryWrapper<>();
        query.eq(WorkorderInfo::getId, id);
        query.eq(Objects.nonNull(orgId), WorkorderInfo::getTenantId, orgId);
        return this.baseMapper.selectOne(query);
    }

    @Override
    public List<TaskTree> queryRecursionChildrenByParentId(Long taskId, Long orgRootId) {
        List<WorkorderInfo> workorderInfos = this.baseMapper.queryRecursionChildrenByParentId(taskId, orgRootId);
        if (CollectionUtils.isEmpty(workorderInfos)){
            return new ArrayList<>();
        }
        return ConvertUtils.sourceToTarget(workorderInfos, TaskTree.class);
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<TaskTree> queryChildrenByParentId(TaskQueryRequest req, Long orgRootId) {
        LambdaQueryWrapper<WorkorderInfo> query = new LambdaQueryWrapper<>();
        query.in(CollectionUtils.isNotEmpty(req.getBelongUserId()),WorkorderInfo::getBelongUserId,req.getBelongUserId());
        query.in(CollectionUtils.isNotEmpty(req.getParticipantUserId()),WorkorderInfo::getCompleteUserId,req.getParticipantUserId());
        query.between(Objects.nonNull(req.getStartTime())&&Objects.nonNull(req.getCompleteTime()),WorkorderInfo::getStartTime,req.getStartTime(),req.getCompleteTime());
        return null;
    }

    @Override
    public WorkorderInfo getWorkorderInfoDTO(Long taskId) {
        return this.workorderInfoMapper.selectWithoutDeleted(taskId);
    }

    @Override
    public List<Long> queryTaskOverdueList() {
        LocalDateTime timeoutTimeTo = LocalDateTime.now();
        LocalDateTime timeoutTimeFrom = timeoutTimeTo.minusMinutes(taskOvertimeBeforeMinutes);
        if (BooleanUtil.isTrue(queryPg)) {
            log.info("queryTaskOverdueList使用pg查询");
            return workorderInfoPostGreMapper.queryTaskOverdueList(timeoutTimeFrom, timeoutTimeTo);
        }

        log.info("queryTaskOverdueList使用mysql查询");
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("source", WorkOrderSource.TASK.getCode());
        queryWrapper.in("state", UN_FINAL_STATE_LIST);
        queryWrapper.gt("timeout_time", timeoutTimeFrom);
        queryWrapper.lt("timeout_time", timeoutTimeTo);
        queryWrapper.and(wp -> wp.isNull("sub_state_secondState")
                .or()
                .ne("sub_state_secondState", SecondStateEnum.EXPIRED.getCode()));
        queryWrapper.select("id");
        List<WorkorderInfo> taskList = list(queryWrapper);
        return CollectionUtils.convertList(taskList, WorkorderInfo::getId);
    }

    @Override
    public void updateTaskExtraInfo(WorkorderInfo dbTaskInfo) {
        this.lambdaUpdate()
                .set(WorkorderInfo::getTaskExtraInfo, dbTaskInfo.getTaskExtraInfo())
                .eq(WorkorderInfo::getId, dbTaskInfo.getId())
                .update();
    }

    @Override
    public List<String> queryErpSnsByAllocateTag(Integer tenantId, Integer allocateTag) {
        List<String> erpSnList = workorderInfoMapper.queryErpSnsByAllocateTag(tenantId, allocateTag);
        return CollectionUtils.convertList(erpSnList, StringUtil::removeQuoteSymbol);
    }


    @Override
    public List<WorkorderInfo> getWorkOrderByUcDoctorId(Long ucDoctorId, Set<Integer> stateSet, Integer businessType) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.eq("business_type", businessType);
        queryWrapper.in("state", stateSet);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        return list(queryWrapper);
    }
    @Override
    public WorkorderInfo getWorkOrderByOrderSn(String orderSn, Integer businessType, Integer workOrderType) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info->'$.orderSn'", orderSn);
        queryWrapper.eq("business_type", businessType);
        queryWrapper.eq("type", workOrderType);
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("is_deleted", Boolean.FALSE);
        queryWrapper.last("limit 1");
        return getOne(queryWrapper);
    }


    @Override
    public List<WorkOrderInfoRespDto> queryByParentId(Long id) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", id);
        List<WorkorderInfo> list = list(queryWrapper);
        return ConvertUtils.sourceToTarget(list,WorkOrderInfoRespDto.class);
    }

    @Override
    public List<WorkOrderInfoRespDto> queryWorkOrderByBD(SaleChangeEventReq reqDto) {
        log.info("获取BD关联的工单信息-销售换绑-入参reqDto：{}", JSON.toJSONString(reqDto));
        Set<Integer> stateSet = getStateSet();
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(reqDto.getBelongUserErpSn());
        log.info("获取BD关联的工单信息-销售换绑-userInfo：{}", JSON.toJSONString(userInfo));
        //查询,待处理,处理中 的工单
        List<WorkorderInfo> workorderInfos = this.getWorkOrderByPendingState(userInfo.getUserId(), reqDto.getTenantId(), stateSet, reqDto.getDoctorIdList());
        log.info("获取BD关联的工单信息-销售换绑-workorderInfos：{}", JSON.toJSONString(workorderInfos));
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(workorderInfos)) {
            workorderInfos.forEach(x ->{
                WorkOrderInfoRespDto workOrderInfoRespDto = new WorkOrderInfoRespDto();
                BeanUtils.copyProperties(x,workOrderInfoRespDto);
                workOrderInfoRespDtoList.add(workOrderInfoRespDto);
            });
        }
        return workOrderInfoRespDtoList;
    }

    @Override
    public List<WorkOrderInfoRespDto> queryWorkOrderId(WorkOrderInfoQueryReq workOrderInfoQueryReq) {
        if (Objects.isNull(workOrderInfoQueryReq)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<WorkorderInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(WorkorderInfo::getIsDeleted, DelFlagEnum.NO.getValue());
        if (Objects.nonNull(workOrderInfoQueryReq.getBusinessType())) {
            lambdaQueryWrapper.eq(WorkorderInfo::getBusinessType,workOrderInfoQueryReq.getBusinessType());
        }
        if (CollectionUtil.isNotEmpty(workOrderInfoQueryReq.getStateList())) {
            lambdaQueryWrapper.in(WorkorderInfo::getState,workOrderInfoQueryReq.getStateList());
        }
        if (CollectionUtil.isNotEmpty(workOrderInfoQueryReq.getWorkOrderIdList())) {
            lambdaQueryWrapper.in(WorkorderInfo::getId,workOrderInfoQueryReq.getWorkOrderIdList());
        }
        lambdaQueryWrapper.select(WorkorderInfo::getId,WorkorderInfo::getCompleteTime,WorkorderInfo::getState);
        List<WorkorderInfo> list = this.list(lambdaQueryWrapper);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = new ArrayList<>();
        list.forEach(x -> {
            WorkOrderInfoRespDto workOrderInfoRespDto = new WorkOrderInfoRespDto();
            BeanUtils.copyProperties(x,workOrderInfoRespDto);
            workOrderInfoRespDtos.add(workOrderInfoRespDto);
        });
        return workOrderInfoRespDtos;
    }

    @Override
    public Page<WorkorderInfo> queryBdWorkOrderPage(PageAdapter<WorkorderInfo> pageAdapter, QueryBdWorkOrderPageReq queryReq) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        // 用source条件代替tenant_id条件，提高检索效率，（用tenant_id字段查询会比较慢）
        // queryWrapper.eq("tenant_id", queryReq.getTenantId());
        queryWrapper.in("source", Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode()));
        queryWrapper.eq(queryReq.getWorkOrderId() != null, "id", queryReq.getWorkOrderId());
        queryWrapper.eq(queryReq.getBdWorkOrderId() != null, "id", queryReq.getBdWorkOrderId());
        queryWrapper.in("type", WorkOrderType.BD_REPLY.getCode(), WorkOrderType.AGENT.getCode());
        if (CollectionUtils.isNotEmpty(queryReq.getErpSnList())) {
            List<Long> belongUserIds = getUserIdByErpId(queryReq.getErpSnList());
            // 业务方要求，erp查询不到用户，就直接返回空集合
            if (CollectionUtils.isEmpty(belongUserIds)) {
                return PageAdapter.of(pageAdapter, new ArrayList<>());
            }
            queryWrapper.in("belong_user_id", belongUserIds);
        }
        if (queryReq.getBusinessType() != null) {
            queryWrapper.eq("business_type", queryReq.getBusinessType());
        }
        if (queryReq.getCreatedOnFrom() != null) {
            queryWrapper.ge("created_on", queryReq.getCreatedOnFrom());
        }
        if (queryReq.getCreatedOnTo() != null) {
            queryWrapper.le("created_on", queryReq.getCreatedOnTo());
        }
        queryWrapper.orderByDesc("id");
        IPage<WorkorderInfo> page = this.getBaseMapper().selectPage(pageAdapter, queryWrapper);
        return PageAdapter.of(page, page.getRecords());
    }

    @Override
    public List<TodoOrderInfoResp> queryToDoWorkOrderByDate(String startTime, String endTime, String beforeDayTime) {
        return workorderInfoMapper.queryToDoWorkOrderByDate(startTime, endTime, beforeDayTime);
    }

    private List<Long> getUserIdByErpId(List<String> erpSnList) {
        Map<String, Long> erpMap = userSelectFacade.getErpMapByErpSnList(erpSnList);
        if (MapUtils.isEmpty(erpMap)) {
            return Collections.emptyList();
        }
        return erpMap.values().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    private Set<Integer> getStateSet() {
        Set<Integer> stateSet = new HashSet<>();
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());
        return stateSet;
    }
}
