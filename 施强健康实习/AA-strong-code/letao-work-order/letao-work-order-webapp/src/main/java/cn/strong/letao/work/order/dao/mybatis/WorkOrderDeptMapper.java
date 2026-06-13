package cn.strong.letao.work.order.dao.mybatis;

import cn.strong.letao.work.order.model.WorkOrderDept;
import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 工单-组织架构关系 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
public interface WorkOrderDeptMapper extends CustomBaseMapper<WorkOrderDept> {

    /**
     * 通过部门id查询用户id
     * @param deptIds 部门id
     * @return
     */
    List<Long> getUserIdsByDeptIds(@Param("deptIds") List<Long> deptIds,@Param("statDate") String statDate,@Param("endDate") String endDate);

    Set<Long> getBelongUserIdsByDeptIds(@Param("deptIds") List<Long> deptIds, @Param("statDate") String statDate, @Param("endDate") String endDate);
}
