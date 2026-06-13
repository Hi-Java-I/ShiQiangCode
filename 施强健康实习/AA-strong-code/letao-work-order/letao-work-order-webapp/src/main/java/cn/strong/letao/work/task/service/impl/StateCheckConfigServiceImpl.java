package cn.strong.letao.work.task.service.impl;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.task.dao.StateCheckConfigDao;
import cn.strong.letao.work.task.service.IStateCheckConfigService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
public class StateCheckConfigServiceImpl implements IStateCheckConfigService {

    @Resource
    private StateCheckConfigDao stateCheckConfigDao;

    /**
     * 状态校验，先获取租户自定义配置，否则获取系统配置，如果是新事件且没有状态校验要求，默认通过
     * @param taskEventEnum 事件
     * @param state 目标状态
     * @param systemId 非必传
     * @param type 非必传
     * @return
     */
    @Override
    public Boolean isAllow(TaskEventEnum taskEventEnum,Integer state,Long systemId,Integer type) {
        List<Integer> stateCheckConfig = Lists.newArrayList();
        Asserts.notNull(taskEventEnum,"任务事件不可为空");
        if(Objects.isNull(systemId) || Objects.isNull(type)) {
            stateCheckConfig =  stateCheckConfigDao.getDefaultEventStateCheckConfig(taskEventEnum);
        }else {
            stateCheckConfig = stateCheckConfigDao.getSystemEventStateCheckConfig(taskEventEnum, systemId, type);
            if (CollectionUtils.isEmpty(stateCheckConfig)) {
                stateCheckConfig = stateCheckConfigDao.getDefaultEventStateCheckConfig(taskEventEnum);
            }
        }
        if(stateCheckConfig.isEmpty()) {
            return true;
        }
        return stateCheckConfig.stream().anyMatch(sysState -> Objects.equals(sysState,state));
    }
}
