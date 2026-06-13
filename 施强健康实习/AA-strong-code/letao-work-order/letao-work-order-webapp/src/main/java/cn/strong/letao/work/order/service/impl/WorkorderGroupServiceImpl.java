package cn.strong.letao.work.order.service.impl;

import cn.strong.letao.work.order.model.WorkorderGroup;
import cn.strong.letao.work.order.dao.mybatis.WorkorderGroupMapper;
import cn.strong.letao.work.order.service.WorkorderGroupService;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 工单组关联表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-08-02
 */
@Service
public class WorkorderGroupServiceImpl extends CustomServiceImpl<WorkorderGroupMapper, WorkorderGroup> implements WorkorderGroupService {

    @Override
    public WorkorderGroup selectByWorkorderIdAndGroupType(Long workorderId, Integer groupType) {
        LambdaQueryWrapper<WorkorderGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderGroup::getWorkorderId, workorderId);
        queryWrapper.eq(WorkorderGroup::getGroupType, groupType);
        queryWrapper.last("limit 1");
        return baseMapper.selectOne(queryWrapper);
    }
}
