package cn.strong.letao.work.order.service;

import cn.strong.letao.work.order.model.WorkOrderDept;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 工单-组织架构关系 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface WorkOrderDeptService extends IService<WorkOrderDept> {

    void removeByWorkOrderId(Long workOrderId);

    /**
     * 查询用户id
     * @param deptIds 部门id
     * @return 用户id列表
     */
    List<Long> getUserIdsByDeptIds(List<Long> deptIds,Date statDate,Date endDate);
}
