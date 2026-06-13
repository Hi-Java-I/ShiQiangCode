package cn.strong.letao.work.task.dao.mapper;

import cn.strong.letao.work.order.model.response.task.UserTaskListResp;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 任务信息表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface TaskInfoMapper extends CustomBaseMapper<TaskInfo> {

    /**
     * 值日值周分页列表
     *
     * @param queryReq
     * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<cn.strong.letao.work.order.model.response.task.UserTaskListResp>
     * @author yaofeng
     * @date 2023/3/31 11:41
     **/

    Page<UserTaskListResp> selectTaskPage(@Param("condition") UserTaskQueryReq queryReq);

    /**
     * 递归sql
     *
     * @param taskId
     * @param orgRootId
     * @return java.util.List<cn.strong.letao.work.task.entity.WorkorderInfo>
     * @author yaofeng
     * @date 2023/4/3 15:54
     **/

    List<TaskInfo> queryRecursionChildrenByParentId(@Param("taskId") Long taskId, @Param("orgId") Long orgRootId);

    TaskInfo selectWithoutDeleted(Long taskId);

}
