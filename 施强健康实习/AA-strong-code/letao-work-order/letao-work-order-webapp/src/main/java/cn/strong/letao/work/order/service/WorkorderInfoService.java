package cn.strong.letao.work.order.service;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.dto.QueryWorkOrderCountDto;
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
import cn.strong.letao.work.task.pojo.TaskTree;
import cn.strong.letao.work.task.pojo.UserTaskQueryReq;
import cn.strong.mybatis.page.PageAdapter;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.*;

/**
 * <p>
 * 工单信息表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface WorkorderInfoService extends IService<WorkorderInfo> {

    /**
     * 根据父ID和类型获取工单信息
     *
     * @param parentId 父ID
     * @param type     类型
     * @return
     */
    WorkorderInfo getWorkOrderByParentId(Long parentId, Integer type);

    /**
     * 根据父ID获取工单信息
     *
     * @param parentId 父ID
     * @return 工单信息列表
     */
    List<WorkorderInfo> getWorkOrderByParentId(Long parentId);


    /**
     * 获取当前医生-患者 指定状态的工单数量
     * 排除抄送工单
     * @param ucDoctorId
     * @param ucPatientId
     * @param stateSet
     * @param businessType
     * @return
     */
    long getWorkOrderCountByUserId(Long ucDoctorId, Long ucPatientId, Set<Integer> stateSet, Integer businessType,Integer type);

    /**
     * 获取当前医生-患者 指定状态的工单列表
     * @param ucDoctorId
     * @param ucPatientId
     * @param stateSet
     * @param businessType
     * @param type
     * @return
     */
    List<WorkorderInfo> getWorkOrderListByUserId(Long ucDoctorId, Long ucPatientId, Set<Integer> stateSet, Integer businessType, Integer type);

    /**
     * 根据用户id 租户id查询 医生id 查询 待处理 处理中工单
     * @param userId 工单属于人id
     * @param tenantId 租户id
     * @return 工单列表
     */
    List<WorkorderInfo> getWorkOrderByPendingState(Long userId, Integer tenantId, Set<Integer> stateSet,List<Long> doctorIdList);


    /**
     * 获取当前患者 24h是否生成过对应状态的工单
     * @param ucPatientId
     * @param createdOn
     * @param businessType
     * @return
     */
    long getWorkOrderByPatientId(Long ucPatientId, LocalDateTime createdOn,Integer businessType,Long ucDoctorId);


    /**
     * 查询超时失效工单列表
     * 待分配，待处理，处理中，已过期，生成超过48小时-失效
     * @param request 过期失效参数
     * @return 失效工单列表
     */
    List<WorkorderInfo> queryOvertimeInvalidList(OvertimeInvalidReq request);

    /**
     * 查询过期工单列表 (昨天创建的，待处理,处理中的回复工单)
     * @param tenantId 租户id
     * @return 返回过期列表
     */
    List<WorkorderInfo> queryOverdueList(Integer tenantId);

    /**
     * 查询过期工单列表 (超时时间小于当前时间且未完成的工单)
     * @param tenantId 租户id
     * @return 返回过期列表
     */
    List<WorkorderInfo> queryOverdueList(Integer tenantId, Integer type, Integer businessType);

    /**
     * 根据父ID和类型列表获取工单信息
     * @param parentId
     * @param stateSet
     * @return
     */
    List<WorkorderInfo> getWorkOrderByParentIdAndType(Long parentId, Set<Integer> stateSet);

    /**
     * 根据父ID和类型列表获取工单信息
     * @param workOrderId
     * @param stateSet
     * @return
     */
    List<WorkorderInfo> getWorkOrderByIdAndType(Long workOrderId, Set<Integer> stateSet);

    /**
     * 根据随访id查询工单信息
     * @param follUpPlanId
     * @param stateSet
     * @param businessType
     * @return
     */
    List<WorkorderInfo> getWorkOrderByFollUpPlanId(Long follUpPlanId, Set<Integer> stateSet, Integer businessType);

    /**
     * 根据随访id查询工单信息
     */
    List<WorkorderInfo> getWorkOrderByFollUpPlanId(Long follUpPlanId, Set<Integer> stateSet, Set<Integer> businessTypeSet);

    /**
     * 获取用户工单列表
     * @param belongUserId 工单属于人
     * @param state 状态
     * @param type 工单类型
     * @return
     */
    List<WorkorderInfo> getWorkOrderByBelongUser(Long belongUserId, Integer state,Integer type);

    /**
     * 条件查询
     * @param workOrderInfoQueryReq 查询条件
     * @return 列表
     */
    List<WorkOrderInfoRespDto> queryWorkOrderList(WorkOrderInfoQueryReq workOrderInfoQueryReq);

    /**
     *
     * @param id 主键
     * @return 工单信息
     */
    WorkOrderInfoRespDto queryById(Long id);

    /**
     * 根据erp号查询 待处理、处理中工单数量
     * @param erpSn erp号
     * @return 数量
     */
    QueryCountRespDto queryCount(String erpSn,Integer type);

    /**
     * 根据健管的信息，工单状态，查询工单列表（分页）
     * @param queryWorkInfoPage
     * @return
     */
    Page<WorkOrderInfoRespDto> getWorkInfoPage(QueryWorkInfoPage queryWorkInfoPage);

    /**
     * 根据健管，医生，患者的信息查询关联待处理/处理中的工单
     * @param workOrderReq
     * @return
     */
    List<WorkOrderInfoRespDto> queryByAssistant(QueryWorkOrderReq workOrderReq);

    /**
     * 根据医生，患者的信息查询关联待处理/处理中/已完成的工单
     * @param workOrderReq
     * @return
     */
    List<WorkOrderInfoRespDto> queryByDoctorAndPatient(QueryWorkOrderReq workOrderReq);

    /**
     * 查询坐班中医助工单数
     * @param onDutyList 坐班中医助
     * @return 医助对应的工单数
     */
    Map<Long, Integer> queryOnDutyWorkOrderNum(List<Long> onDutyList);

    /**
     * 分页查询工单信息
     * @param workOrderInfoQueryReq
     * @return
     */
    Page<WorkOrderInfoRespDto> queryWorkOrderListByPage(WorkOrderInfoQueryReq workOrderInfoQueryReq);

    /**
     * 根据erp号，和工单状态查询工单数量
     * @param queryAllCountReqDto 参数
     * @return 返回值
     */
    List<QueryWorkOrderCountDto> queryCountBySates(QueryAllCountReqDto queryAllCountReqDto);

    /**
     * 查询医助已存在 待处理，处理中的 医患群,私聊群
     * @param usableList 可用医助
     * @return 医助的群列表
     */
    Map<Long, Set<String>> queryExistGroup(List<Long> usableList);

    /**
     * 查询待分配的工单列表
     * @param onceWorkOrderLimit 单次分配数量
     * @param tenantId 租户id
     * @return 待分配列表
     */
    List<WorkorderInfo> queryToBeAllocateWorkOrder(Integer onceWorkOrderLimit, Integer tenantId);

    /**
     * 查询工单关联的
     * @param workOrderId 工单id
     * @return 关联工单列表，包括自己
     */
    List<RelationWorkOrderInfo> queryRelationList(Long workOrderId);
    List<WorkorderInfo> queryRelationList(WorkorderInfo workorderInfo);

    /**
     * 根据id列表查询工单列表
     * @param workOrderIdList 工单id列表
     * @return 列表
     */
    List<WorkorderInfo> getByIds(List<Long> workOrderIdList);

    /**
     * 根据uc患者id查询 业务类型查询工单数量
     * @param ucPatientId
     * @param businessType
     * @return
     */
    long queryCountByPatientBusinessType(Long ucPatientId, Integer businessType,Set<Integer> stateSet);

    /**
     * 根据患者查询 工单类型 状态 查询工单
     * @param ucPatientId
     * @param stateSet
     * @param businessType
     * @return
     */
    List<WorkorderInfo> getWorkOrderByUcPatientId(Long ucPatientId, Set<Integer> stateSet, Integer businessType);

    /**
     * 根据私聊群查询工单信息
     * @param assistantPatientGroupId
     * @return
     */
    List<WorkorderInfo> getByAssistantPatientGroupId(String assistantPatientGroupId, Set<Integer> stateSet, Integer businessType);

    /**
     * 包含处方的最新工单
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    WorkOrderInfoRespDto queryLastPrescription(Long ucPatientId, Long ucDoctorId,String erpSn);

    /**
     * 根据处方id查询 待支付工单
     * @param prescriptionId
     * @return
     */
    WorkorderInfo queryToBePayByPrescriptionId(Long prescriptionId,Integer workOrderType,Set<Integer> stateSet);

    /**
     * 查询过期的工单
     * @return
     */
    List<WorkorderInfo> queryOverDueList(Set<Integer> businessTypeSet);

    /**
     * 根据过期请求查询过期工单
     * @param overdueEventReq 过期请求
     * @return
     */
    List<WorkorderInfo> queryOverDueList(OverdueEventReq overdueEventReq);

    /**
     * 根据处方id,工单类型，工单状态
     * 查询待支付工单列表
     */
    List<WorkorderInfo> queryToBePayListByPrescriptionId(Long prescriptionId, Set<Integer> workOrderTypeSet, Set<Integer> stateSet);

    /**
     * 查询过期工单列表--施强健康
     * @param businessType 工单类型
     * @return 工单列表
     */
    List<WorkorderInfo> queryOverdueList(Set<Integer> businessType);

    /**
     * 查询健管工单数量
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 工单数量
     */
    List<PersonWorkOrderNumRespDto> queryCompleteCount(Date startTime, Date endTime);

    /**
     * 根据id列表查询工单列表
     * @param ids id列表
     * @return 工单列表
     */
    List<WorkOrderInfoRespDto> queryByIds(List<Long> ids);


    com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessPage(UserTaskQueryReq queryReq);

    /**
     * 获取超时任务列表，一期定时任务使用，后续数据量增大会有性能问题，需要使用延时队列，目前无此组件
     * @author szz
     * @date 2023/4/12 14:39
     */
    List<Long> queryTaskOverdueList();

    WorkorderInfo getByIdAndOrgId(Long id, Long orgId);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<UserTaskListResp> queryTaskProcessFlowPage(UserTaskQueryReq queryReq);

    List<TaskTree> queryRecursionChildrenByParentId(Long taskId, Long orgRootId);

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<TaskTree> queryChildrenByParentId(TaskQueryRequest req, Long orgRootId);

    WorkorderInfo getWorkorderInfoDTO(Long taskId);

    /**
     * 更新任务表单中:任务扩展信息（json）、任务类型字段
     * @param dbTaskInfo
     */
    void updateTaskExtraInfo(WorkorderInfo dbTaskInfo);

    List<String> queryErpSnsByAllocateTag(Integer tenantId, Integer allocateTag);

    Page<WorkOrderInfoRespDto> queryWorkOrderListByClickHousePage(WorkOrderInfoQueryReq workOrderInfoQueryReq);

    Page<WorkOrderInfoRespDto> queryWorkOrderListByPostGrePage(WorkOrderInfoQueryReq workOrderInfoQueryReq);

    List<WorkOrderInfoRespDto> queryWorkOrderListByPostGre(WorkOrderInfoQueryReq workOrderInfoQueryReq);

    /**
     * 根据医生查询 工单类型 状态 查询工单
     * @param ucDoctorId
     * @param stateSet
     * @param businessType
     * @return
     */
    List<WorkorderInfo> getWorkOrderByUcDoctorId(Long ucDoctorId, Set<Integer> stateSet, Integer businessType);
    /**
     * 根据订单编号、工单业务类型、工单类型查询工单
     * @date 2024/7/30 17:14
     * @param orderSn 订单编号唯一
     * @param businessType 工单业务类型
     * @param workOrderType 工单类型
     * @return cn.strong.letao.work.order.model.WorkorderInfo
     **/
    WorkorderInfo getWorkOrderByOrderSn(String orderSn,Integer businessType, Integer workOrderType);

    List<WorkorderInfo> queryUntreatedWorkOrder(QueryWorkOrderListReq queryReq);


    List<WorkOrderInfoRespDto> queryByParentId(Long id);

    /**
     * 获取BD关联的工单信息-销售换绑
     * @param saleChangeEventReq
     * @return
     */
    List<WorkOrderInfoRespDto> queryWorkOrderByBD(SaleChangeEventReq saleChangeEventReq);


    List<WorkOrderInfoRespDto> queryWorkOrderId(WorkOrderInfoQueryReq workOrderInfoQueryReq);

    Page<WorkorderInfo> queryBdWorkOrderPage(PageAdapter<WorkorderInfo> pageAdapter, QueryBdWorkOrderPageReq queryReq);

    List<TodoOrderInfoResp> queryToDoWorkOrderByDate(String startTime, String endTime, String beforeDayTime);


}
