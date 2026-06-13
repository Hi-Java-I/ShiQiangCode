package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.pojo.TaskServiceConfigPO;
import cn.strong.letao.work.task.entity.TaskServiceConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 入驻服务系统配置表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
public interface TaskServiceConfigDao extends IService<TaskServiceConfig> {

    TaskServiceConfigPO getServiceConfig(Long orgRootId, Long systemId);
}
