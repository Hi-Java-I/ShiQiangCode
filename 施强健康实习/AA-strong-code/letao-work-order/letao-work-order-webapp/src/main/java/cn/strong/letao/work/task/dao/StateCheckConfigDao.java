package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.task.entity.StateCheckConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 状态校验配置 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-13
 */
public interface StateCheckConfigDao extends IService<StateCheckConfig> {
    /**
     * 获取默认事件行为数据库配置
     * @param taskEventEnum
     * @return
     */
    List<Integer> getDefaultEventStateCheckConfig(TaskEventEnum taskEventEnum);

    /**
     * 获取业务系统注册的事件校验配置，一个业务系统可根据自身业务设置多套流转校验配置
     * @param taskEventEnum
     * @param systemId
     * @param type
     * @return
     */
    List<Integer> getSystemEventStateCheckConfig(TaskEventEnum taskEventEnum,Long systemId,Integer type);
}
