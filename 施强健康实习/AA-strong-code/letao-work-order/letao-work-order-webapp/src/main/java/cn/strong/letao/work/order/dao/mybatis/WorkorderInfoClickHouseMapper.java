package cn.strong.letao.work.order.dao.mybatis;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderInfoClickHouse;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.mybatis.page.PageAdapter;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 工单信息表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@DS("clickHouse")
public interface WorkorderInfoClickHouseMapper extends CustomBaseMapper<WorkorderInfoClickHouse> {

    PageAdapter<WorkorderInfoClickHouse> queryPage(Page<WorkorderInfo> page, @Param("req") WorkOrderInfoQueryReq queryReq);

    List<WorkorderInfoClickHouse> queryList(@Param("req") WorkOrderInfoQueryReq workOrderInfoQueryReq);
}
