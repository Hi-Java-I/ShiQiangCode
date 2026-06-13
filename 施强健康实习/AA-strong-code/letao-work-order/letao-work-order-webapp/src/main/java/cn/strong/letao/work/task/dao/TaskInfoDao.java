package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.task.UserTaskListResp;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.pojo.TaskTree;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 工单信息表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface TaskInfoDao extends IService<TaskInfo> {

    /**
     * 根据父ID获取工单信息
     *
     * @param parentId 父ID
     * @return 工单信息列表
     */
    List<TaskInfo> getWorkOrderByParentId(Long parentId);

    /**
     *
     * @param id 主键
     * @return 工单信息
     */
    WorkOrderInfoRespDto queryById(Long id);

    /**
     * 根据id列表查询工单列表
     * @param workOrderIdList 工单id列表
     * @return 列表
     */
    List<TaskInfo> getByIds(List<Long> workOrderIdList);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessPage(UserTaskQueryReq queryReq);

    /**
     * 获取超时任务列表，一期定时任务使用，后续数据量增大会有性能问题，需要使用延时队列，目前无此组件
     * @author szz
     * @date 2023/4/12 14:39
     */
    List<Long> queryTaskOverdueList();

    TaskInfo getByIdAndOrgId(Long id, Long orgId);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessFlowPage(UserTaskQueryReq queryReq);

    List<TaskTree> queryRecursionChildrenByParentId(Long taskId, Long orgRootId);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<TaskTree> queryChildrenByParentId(TaskQueryRequest req, Long orgRootId);

    TaskInfo getWorkorderInfoDTO(Long taskId);

}
