package cn.strong.letao.work.task.dao.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.task.UserTaskListResp;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.mapper.TaskInfoMapper;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.pojo.TaskTree;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import cn.strong.letao.work.task.utils.ConvertUtils;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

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
public class TaskInfoDaoImpl extends CustomServiceImpl<TaskInfoMapper, TaskInfo> implements TaskInfoDao {

    @Value("${letao.taskOvertime.beforeMinutes:10}")
    private Long taskOvertimeBeforeMinutes;

    @Resource
    private TaskInfoMapper taskInfoMapper;

    private static final List<Integer> UN_FINAL_STATE_LIST = Arrays.asList(WorkOrderState.TO_BE_CONFIRM.getCode(),
            WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode(), WorkOrderState.DENY.getCode());

    @Override
    public List<TaskInfo> getWorkOrderByParentId(Long parentId) {
        LambdaQueryWrapper<TaskInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskInfo::getParentId, parentId);
        queryWrapper.eq(TaskInfo::getIsDeleted, Boolean.FALSE);
        return this.list(queryWrapper);
    }

    @Override
    public WorkOrderInfoRespDto queryById(Long id) {
        TaskInfo workorderInfo = getById(id);
//        DateParseUtil.processDefaultTimeToNull(workorderInfo);
        return ConvertUtils.sourceToTarget(workorderInfo, WorkOrderInfoRespDto.class);
    }

    @Override
    public List<TaskInfo> getByIds(List<Long> workOrderIdList) {
        if (CollectionUtils.isEmpty(workOrderIdList)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<TaskInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(TaskInfo::getId, workOrderIdList);
        return list(queryWrapper);
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessPage(UserTaskQueryReq queryReq) {
        return this.baseMapper.selectTaskPage(queryReq);

    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessFlowPage(UserTaskQueryReq queryReq) {
        LambdaQueryWrapper<TaskInfo> query = new LambdaQueryWrapper<>();
        query.or(CollectionUtils.isNotEmpty(queryReq.getCreatedBy()), item -> item.in(TaskInfo::getCreatedBy, queryReq.getCreatedBy()));
        query.or(CollectionUtils.isNotEmpty(queryReq.getExecuteBy()), item -> item.in(TaskInfo::getBelongUserId, queryReq.getExecuteBy()));
        query.between(Objects.nonNull(queryReq.getStartTime()) && Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getStartTime(), queryReq.getEndTime());
        query.orderByDesc(TaskInfo::getStartTime);
        return this.getBaseMapper().selectPage(queryReq, query);
    }

    @Override
    public TaskInfo getByIdAndOrgId(Long id, Long orgId) {
        LambdaQueryWrapper<TaskInfo> query = new LambdaQueryWrapper<>();
        query.eq(TaskInfo::getId, id);
        query.eq(Objects.nonNull(orgId), TaskInfo::getTenantId, orgId);
        return this.baseMapper.selectOne(query);
    }

    @Override
    public List<TaskTree> queryRecursionChildrenByParentId(Long taskId, Long orgRootId) {
        List<TaskInfo> workorderInfos = this.baseMapper.queryRecursionChildrenByParentId(taskId, orgRootId);
        if (CollectionUtils.isEmpty(workorderInfos)){
            return new ArrayList<>();
        }
        return ConvertUtils.sourceToTarget(workorderInfos, TaskTree.class);
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<TaskTree> queryChildrenByParentId(TaskQueryRequest req, Long orgRootId) {
        LambdaQueryWrapper<TaskInfo> query = new LambdaQueryWrapper<>();
        query.in(CollectionUtils.isNotEmpty(req.getBelongUserId()), TaskInfo::getBelongUserId,req.getBelongUserId());
        query.in(CollectionUtils.isNotEmpty(req.getParticipantUserId()), TaskInfo::getCompleteUserId,req.getParticipantUserId());
        query.between(Objects.nonNull(req.getStartTime())&&Objects.nonNull(req.getCompleteTime()), TaskInfo::getStartTime,req.getStartTime(),req.getCompleteTime());
        return null;
    }

    @Override
    public TaskInfo getWorkorderInfoDTO(Long taskId) {
        return this.taskInfoMapper.selectWithoutDeleted(taskId);
    }

    @Override
    public List<Long> queryTaskOverdueList() {
        LocalDateTime timeoutTimeTo = LocalDateTime.now();
        LocalDateTime timeoutTimeFrom = timeoutTimeTo.minusMinutes(taskOvertimeBeforeMinutes);
        QueryWrapper<TaskInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("state", UN_FINAL_STATE_LIST);
        queryWrapper.between("timeout_time", timeoutTimeFrom, timeoutTimeTo);
        queryWrapper.and(wp -> wp.isNull("sub_state_secondState")
                .or()
                .ne("sub_state_secondState", SecondStateEnum.EXPIRED.getCode()));
        queryWrapper.select("id");
        List<TaskInfo> taskList = list(queryWrapper);
        return CollectionUtils.convertList(taskList, TaskInfo::getId);
    }
}
