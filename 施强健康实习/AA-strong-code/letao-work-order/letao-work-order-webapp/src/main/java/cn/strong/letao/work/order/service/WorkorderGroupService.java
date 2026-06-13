package cn.strong.letao.work.order.service;

import cn.strong.letao.work.order.model.WorkorderGroup;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 工单组关联表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-08-02
 */
public interface WorkorderGroupService extends IService<WorkorderGroup> {

    /**
     * 根据工单id获取和分组类型查询工单组关联信息
     *
     * @param workorderId 工单id
     * @param groupType   分组类型
     * @return
     */
    WorkorderGroup selectByWorkorderIdAndGroupType(Long workorderId, Integer groupType);

}
