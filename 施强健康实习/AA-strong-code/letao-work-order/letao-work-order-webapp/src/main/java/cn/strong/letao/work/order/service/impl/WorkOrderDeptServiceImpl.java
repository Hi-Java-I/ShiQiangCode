package cn.strong.letao.work.order.service.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.model.WorkOrderDept;
import cn.strong.letao.work.order.dao.mybatis.WorkOrderDeptMapper;
import cn.strong.letao.work.order.service.WorkOrderDeptService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 工单-组织架构关系 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@Service
public class WorkOrderDeptServiceImpl extends CustomServiceImpl<WorkOrderDeptMapper, WorkOrderDept> implements WorkOrderDeptService {

    @Override
    public void removeByWorkOrderId(Long workOrderId) {
        this.baseMapper.delete(Wrappers.<WorkOrderDept>lambdaQuery().eq(WorkOrderDept::getWorkorderId, workOrderId));
    }

    @Override
    public List<Long> getUserIdsByDeptIds(List<Long> deptIds,Date statDate,Date endDate) {
//        return baseMapper.getUserIdsByDeptIds(deptIds,DateUtil.dateToStr(statDate,DateUtil.YMD_HSM),DateUtil.dateToStr(endDate,DateUtil.YMD_HSM));
        // 对上面的查询SQL进行优化
        List<List<Long>> deptIdParts = Lists.partition(deptIds, 30);

        Set<Long> allBelongUserIds = Sets.newHashSet();
        for (List<Long> deptIdPart : deptIdParts) {
            Set<Long> belongUserIds = baseMapper.getBelongUserIdsByDeptIds(deptIdPart, DateUtil.dateToStr(statDate, DateUtil.YMD_HSM), DateUtil.dateToStr(endDate, DateUtil.YMD_HSM));
            if (CollectionUtils.isNotEmpty(belongUserIds)) {
                allBelongUserIds.addAll(belongUserIds);
            }
        }
        return new ArrayList<>(allBelongUserIds);
    }
}
