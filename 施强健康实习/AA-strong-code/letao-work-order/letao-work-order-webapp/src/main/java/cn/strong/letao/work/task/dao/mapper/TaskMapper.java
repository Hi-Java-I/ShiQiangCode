package cn.strong.letao.work.task.dao.mapper;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.dto.TaskAndParticipantDTO;
import cn.strong.letao.work.order.model.request.task.QueryTaskAndParticipantReq;
import cn.strong.letao.work.order.model.request.task.SelectTaskPageReq;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.mybatis.page.PageAdapter;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 任务相关参与者表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
public interface TaskMapper {

    TaskAndParticipantDTO queryTaskAndParticipant(@Param("taskId") Long taskId);

    PageAdapter<TaskAndParticipantDTO> queryTaskAndParticipantList(Page<TaskAndParticipantDTO> page,
                                                                   @Param("req") QueryTaskAndParticipantReq req,
                                                                   @Param("taskAuthInfo") TaskAuthInfo taskAuthInfo);

    List<TaskAndParticipantDTO> queryTaskAndParticipantList(@Param("req") QueryTaskAndParticipantReq req,
                                                                   @Param("taskAuthInfo") TaskAuthInfo taskAuthInfo);

    List<Long> getParentIdsByBelongUserIdOrChargeUserId(@Param("userId") Long userId);

    PageAdapter<TaskAndParticipantDTO> queryParticipateParentList(Page<TaskAndParticipantDTO> page,
                                                                   @Param("req") QueryTaskAndParticipantReq req,
                                                                   @Param("ids") List<Long> ids,
                                                                   @Param("taskAuthInfo") TaskAuthInfo taskAuthInfo);

    PageAdapter<SelectTaskResp> queryTaskListByCreatedByOrIds(Page<SelectTaskResp> page,
                                                              @Param("req") SelectTaskPageReq req,
                                                              @Param("ids") Set<Long> ids,
                                                              @Param("taskAuthInfo") TaskAuthInfo taskAuthInfo);

    List<Long> getTaskTypeIdsByBelongUserIdAndTaskTypeIds(@Param("belongUserId") Long belongUserId, @Param("taskTypeIds") List<Long> taskTypeIds);

    List<Long> getTaskTypeIdsByBelongUserIdAndStates(@Param("belongUserId") Long belongUserId,
            @Param("states") List<Integer> states,
            @Param("systemId") Integer systemId);
}
