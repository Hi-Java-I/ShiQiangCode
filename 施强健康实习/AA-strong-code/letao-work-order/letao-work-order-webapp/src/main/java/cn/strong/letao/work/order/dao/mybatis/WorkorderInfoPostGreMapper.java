package cn.strong.letao.work.order.dao.mybatis;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import cn.strong.letao.work.order.model.request.query.QueryWorkInfoPage;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderPageReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.PersonWorkOrderNumRespDto;
import cn.strong.mybatis.page.PageAdapter;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 工单信息表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@DS("pg")
public interface WorkorderInfoPostGreMapper extends CustomBaseMapper<WorkorderInfoPostGre> {

    PageAdapter<WorkorderInfoPostGre> queryPage(Page<WorkorderInfo> page, @Param("req") WorkOrderInfoQueryReq queryReq);

    List<WorkorderInfoPostGre> queryList(@Param("req") WorkOrderInfoQueryReq workOrderInfoQueryReq);

    List<WorkorderInfoPostGre> queryPostGreList(@Param("req") QueryWorkOrderListReq queryReq);

    List<Long> queryPostGreIdList(@Param("req") QueryWorkOrderListReq queryReq);

    PageAdapter<WorkorderInfoPostGre> queryPostGrePage(Page<WorkorderInfo> page, @Param("req") QueryWorkOrderPageReq queryReq);

    List<WorkorderInfoPostGre> queryToBePayListByPrescriptionId(@Param("prescriptionId") Long prescriptionId, @Param("types") Set<Integer> types, @Param("states") Set<Integer> states);

    WorkorderInfoPostGre queryToBePayByPrescriptionId(@Param("prescriptionId") Long prescriptionId, @Param("type") Integer type, @Param("states") Set<Integer> states);

    List<PersonWorkOrderNumRespDto> queryCompleteCount(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    List<Long> queryTaskOverdueList(@Param("timeoutTimeFrom") LocalDateTime timeoutTimeFrom, @Param("timeoutTimeTo") LocalDateTime timeoutTimeTo);

    Long queryPostGreCount(@Param("req") QueryWorkOrderListReq queryReq);
}
