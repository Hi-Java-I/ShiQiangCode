package cn.strong.letao.work.order.dao.mybatis;

import cn.strong.letao.work.order.entity.WorkOrderStateNum;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.dto.AssistantGroupDto;
import cn.strong.letao.work.order.model.dto.BelongWorkOrderCountDto;
import cn.strong.letao.work.order.model.dto.QueryWorkOrderCountDto;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.response.healthResponse.PersonWorkOrderNumRespDto;
import cn.strong.letao.work.order.model.response.task.UserTaskListResp;
import cn.strong.letao.work.order.model.response.workorder.GroupPendingNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.GroupToBeAllocateNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.TodoOrderInfoResp;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import cn.strong.mybatis.page.PageAdapter;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 工单信息表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface WorkorderInfoMapper extends CustomBaseMapper<WorkorderInfo> {

    List<WorkorderInfo> selectTimeoutWorkOrder(@Param("minTime") LocalDateTime minTime, @Param("type") Integer type, @Param("minId") Long minId, @Param("limit") int limit);

    List<WorkOrderStateNum> statWorkOrderNumsGroupByState(@Param("userId") Long userId, @Param("types") List<Integer> types);

    int countWorkOrderNum(@Param("userId") Long userId, @Param("type") Integer type);

    int countCreateWorkOrderNum(@Param("userId") Long userId, @Param("type") Integer type);

    /**
     * 查询工单组里面未完成的工单列表
     *
     * @param workOrderType 工单类型
     * @param groupId       工单组id
     * @param groupType     工单组类型
     * @return
     */
    List<WorkorderInfo> selectWorkOrderNotCompleteInGroup(@Param("workOrderType") Integer workOrderType, @Param("groupId") String groupId, @Param("groupType") Integer groupType);

    /**
     * 根据belongUserId列表查询 工单数量
     *
     * @param onDutyList userId列表
     * @return 工单数量列表
     */
    List<BelongWorkOrderCountDto> queryOnDutyWorkOrderNum(@Param("onDutyList") List<Long> onDutyList);

    /**
     * 根据状态分组 查询用户工单数
     */
    List<QueryWorkOrderCountDto> queryCountByState(@Param("getBelongUserId") Long getBelongUserId, @Param("states") List<Integer> states, @Param("type") Integer type);

    List<QueryWorkOrderCountDto> queryCountByStateType(@Param("userId") Long userId, @Param("states") List<Integer> stateList, @Param("type") Integer type, @Param("ucDoctorIdList") List<Long> ucDoctorIdList);

    /**
     * 根据belongUserId列表查询 待处理,处理中的工单群
     *
     * @param usableList 可用医助id
     * @return 群列表
     */
    List<AssistantGroupDto> queryExistGroup(@Param("usableList") List<Long> usableList);

    /**
     * 查询待分配的工单
     *
     * @param onceWorkOrderLimit 查询数量
     * @param tenantId           租户id
     * @return 工单列表
     */
    List<WorkorderInfo> queryToBeAllocateWorkOrder(@Param("onceWorkOrderLimit") Integer onceWorkOrderLimit, @Param("tenantId") Integer tenantId);

    /**
     * 查询带有处方的最新工单
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    WorkorderInfo queryLastPrescription(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId, @Param("erpSn") String erpSn);

    /**
     * 查询健管完成工单数量
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 返回值
     */
    List<PersonWorkOrderNumRespDto> queryCompleteCount(@Param("startTime") Date startTime, @Param("endTime") Date endTime);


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
     * @return java.util.List<cn.strong.letao.work.order.model.WorkorderInfo>
     * @author yaofeng
     * @date 2023/4/3 15:54
     **/

    List<WorkorderInfo> queryRecursionChildrenByParentId(@Param("taskId") Long taskId, @Param("orgId") Long orgRootId);

    WorkorderInfo selectWithoutDeleted(Long taskId);

    List<WorkorderInfo> queryParticipantLinkTaskList(@Param("participantIds") List<Long> participantIds, @Param("participantType") Integer participantType);

    /**
     * 分组查询待处理工单数
     *
     * @param queryReq 查询请求
     * @return 各归属用户对应的待处理工单数 列表
     */
    List<GroupPendingNumRespDto> getGroupPendingNum(@Param("queryReq") GroupPendingNumQueryReq queryReq);

    /**
     * 分组查询工单业务类型对应的待分配工单数
     *
     * @param queryReq 查询请求
     * @return 工单业务类型对应的待分配工单数 列表
     */
    List<GroupToBeAllocateNumRespDto> getGroupToBeAllocateNum(@Param("queryReq") GroupToBeAllocateNumQueryReq queryReq);

    List<String> queryErpSnsByAllocateTag(@Param("tenantId") Integer tenantId, @Param("allocateTag") Integer allocateTag);

    Long getAnyOneId(@Param("queryReq") HasWorkOrderQueryReq queryReq);

    List<WorkorderInfo> queryUntreatedWorkOrder(@Param("req") QueryWorkOrderListReq queryReq);

    List<TodoOrderInfoResp> queryToDoWorkOrderByDate(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("beforeDayTime") String beforeDayTime);

}
