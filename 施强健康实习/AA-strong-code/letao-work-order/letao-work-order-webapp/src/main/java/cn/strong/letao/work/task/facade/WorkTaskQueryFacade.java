package cn.strong.letao.work.task.facade;

import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.leke.common.utils.BeanUtils;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.order.model.request.task.ProcessorPageRequest;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.response.task.TaskRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessRespDto;
import cn.strong.letao.work.order.model.response.task.UserTaskListResp;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.TaskProcessDao;
import cn.strong.letao.work.task.utils.ConvertUtils;
import cn.strong.letao.work.task.convert.WorkOrderProcessRespConvert;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import cn.strong.letao.work.task.utils.DateParseUtil;
import cn.strong.mybatis.page.PageAdapter;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.compress.utils.Sets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.strong.letao.work.task.facade.TaskQueryFacade.setSubStateSecondState;

/**
 * @ClassName: WorkOrderQueryFacade
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-29 16:53
 **/
@Component
public class WorkTaskQueryFacade {

    @Autowired
    private TaskInfoDao taskInfoDao;

    @Autowired
    private TaskProcessDao taskProcessDao;


    public TaskRespDto queryById(Long id, TaskAuthInfo info) {
        Long orgId = info.getOrgRootId();
        TaskInfo task = taskInfoDao.getByIdAndOrgId(id, orgId);
        DateParseUtil.processDefaultTimeToNull(task);
        return ConvertUtils.sourceToTarget(task,TaskRespDto.class);
    }

    public List<WorkOrderProcessRespDto> queryProcessByWorkId(Long id) {
        List<WorkOrderProcessRespDto> result = new ArrayList<>();
        List<TaskProcess> workorderProcesses = taskProcessDao.selectByWorkOrderIds(Sets.newHashSet(id));
        if (CollectionUtils.isEmpty(workorderProcesses)){
            return result;
        }
        for (TaskProcess pro:workorderProcesses) {
            WorkOrderProcessRespDto workOrderProcessRespDto = new WorkOrderProcessRespDto();
            BeanUtils.copyProperties(workOrderProcessRespDto,pro);
            result.add(workOrderProcessRespDto);
        }
        return result.stream().sorted(Comparator.comparing(WorkOrderProcessRespDto::getCreatedOn).reversed()).collect(Collectors.toList());
    }

    public Page<UserTaskListResp> queryTaskProcessPage(UserTaskQueryReq queryReq, TaskAuthInfo info) {
        this.checkProcessReq(queryReq,info);
        return taskInfoDao.queryTaskProcessPage(queryReq);
    }

    public Page<UserTaskListResp> queryTaskProcessFlow(UserTaskQueryReq queryReq, TaskAuthInfo info) {
        this.checkProcessReq(queryReq,info);
        return taskInfoDao.queryTaskProcessFlowPage(queryReq);
    }

    public void checkProcessReq(UserTaskQueryReq queryReq, TaskAuthInfo info){
        if (Objects.isNull(info)||Objects.isNull(queryReq)){
            throw new ParamValiateException("参数异常");
        }
        if (Objects.nonNull(queryReq.getStartTime())&&Objects.isNull(queryReq.getEndTime())){
            throw new ParamValiateException("时间范围异常");
        }
        if (Objects.isNull(queryReq.getStartTime())&&Objects.nonNull(queryReq.getEndTime())){
            throw new ParamValiateException("时间范围异常");
        }
    }

    public cn.strong.common.base.Page<WorkOrderProcessRespDto> queryTaskProcessPageByWorkId(ProcessorPageRequest request) {
        // 对上面注释代码的查询改进
        PageAdapter<TaskProcess> pageAdapter = PageAdapter.of(request);
        cn.strong.common.base.Page<TaskProcess> workorderProcessPage = taskProcessDao.lambdaQuery()
                .eq(TaskProcess::getWorkorderId, request.getTaskId())
                .orderByDesc(TaskProcess::getId)
                .page(pageAdapter);
        setSubStateSecondState(workorderProcessPage);

        return WorkOrderProcessRespConvert.INSTANCE.toDTOPage(workorderProcessPage);
    }
}
