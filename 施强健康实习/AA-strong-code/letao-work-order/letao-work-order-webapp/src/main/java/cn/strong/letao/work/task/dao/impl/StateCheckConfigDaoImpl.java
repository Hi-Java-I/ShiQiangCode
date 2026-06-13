package cn.strong.letao.work.task.dao.impl;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.task.entity.StateCheckConfig;
import cn.strong.letao.work.task.dao.mapper.StateCheckConfigMapper;
import cn.strong.letao.work.task.dao.StateCheckConfigDao;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 状态校验配置 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-13
 */
@Service
public class StateCheckConfigDaoImpl extends CustomServiceImpl<StateCheckConfigMapper, StateCheckConfig> implements StateCheckConfigDao {

    @Override
    public List<Integer> getDefaultEventStateCheckConfig(TaskEventEnum taskEventEnum) {
        LambdaQueryWrapper<StateCheckConfig> qw = new LambdaQueryWrapper<>();
        //默认行为的系统ID为-1L
        qw.eq(StateCheckConfig::getSystemId,-1L);
        qw.eq(StateCheckConfig::getEventType,taskEventEnum.getCode());
        return this.getBaseMapper().selectList(qw).stream().map(StateCheckConfig::getAllowState).collect(Collectors.toList());
    }

    @Override
    public List<Integer> getSystemEventStateCheckConfig(TaskEventEnum taskEventEnum, Long systemId, Integer type) {
        LambdaQueryWrapper<StateCheckConfig> qw = new LambdaQueryWrapper<>();
        qw.eq(StateCheckConfig::getSystemId,systemId);
        qw.eq(StateCheckConfig::getEventType,taskEventEnum.getCode());
        qw.eq(StateCheckConfig::getType,type);
        return this.getBaseMapper().selectList(qw).stream().map(StateCheckConfig::getAllowState).collect(Collectors.toList());
    }
}
