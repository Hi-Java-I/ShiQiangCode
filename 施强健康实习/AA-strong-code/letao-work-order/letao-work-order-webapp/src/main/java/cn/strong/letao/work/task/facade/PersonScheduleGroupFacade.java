package cn.strong.letao.work.task.facade;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.model.response.task.PersonScheduleGroupResponse;
import cn.strong.letao.work.task.dao.PersonScheduleGroupDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 个人日程分组功能服务
 *
 * @author Mars
 * @date 2024/12/20 9:39
 */
@Service
@Slf4j
public class PersonScheduleGroupFacade {

    @Resource
    private PersonScheduleGroupDao personScheduleGroupDao;

    public List<PersonScheduleGroupResponse> getGroupList(Long userId) {
        List<PersonScheduleGroupResponse> resultList = personScheduleGroupDao.getGlobalGroupList();
        List<PersonScheduleGroupResponse> personScheduleGroupList = personScheduleGroupDao.getGroupList(userId);
        if (CollectionUtils.isNotEmpty(personScheduleGroupList)) {
            resultList.addAll(personScheduleGroupList);
        }
        return resultList;
    }

}
