package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.order.model.request.task.PersonScheduleGroupRequest;
import cn.strong.letao.work.order.model.response.task.PersonScheduleGroupResponse;
import cn.strong.letao.work.task.entity.PersonScheduleGroup;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 个人日程分组 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-06 16:04:14
 */
public interface PersonScheduleGroupDao extends IService<PersonScheduleGroup> {

    /**
     * 获取个人分组列表
     *
     * @param userId
     * @return
     */
    List<PersonScheduleGroupResponse> getGroupList(Long userId);

    List<PersonScheduleGroupResponse> getGlobalGroupList();

    /**
     * 添加分组
     *
     * @param request
     * @param orgId
     * @return
     */
    Boolean addGroup(PersonScheduleGroupRequest request, Long orgId);

    /**
     * 删除分组
     *
     * @param id
     * @param userId
     * @return
     */
    Boolean deleteGroup(Long id, Long userId);

    /**
     * 编辑分组
     *
     * @param request
     * @param userId
     * @return
     */
    Boolean editGroup(PersonScheduleGroupRequest request, Long userId);
}
