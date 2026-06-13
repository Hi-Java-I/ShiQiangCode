package cn.strong.letao.work.task.service.impl;

import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.TaskProcessDao;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.task.pojo.Task;
import cn.strong.letao.work.task.service.ITaskService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 任务服务
 *
 * @author Mars
 * @date 2023/3/30 13:31
 */
@Service
public class TaskServiceImpl implements ITaskService {

    public static final String NULL_JSON = "{}";
    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private TaskProcessDao taskProcessDao;

    @Transactional
    public void saveTask(TaskInfo taskInfo, String processTitle, String processContent, Integer eventType) {
        taskInfoDao.save(taskInfo);
        saveTaskProcess(taskInfo, processTitle, processContent, eventType);
    }

    @Override
    public Task getTaskInfoById(Long taskId) {
        Task task = new Task();
        TaskInfo info = taskInfoDao.getById(taskId);
        Asserts.notNull(info,"任务已删除");
        task.setWorkorderInfo(info);
        return task;
    }

    @Override
    public Task getTaskInfoDTOById(Long taskId) {
        Task task = new Task();
        TaskInfo info = taskInfoDao.getWorkorderInfoDTO(taskId);
        Asserts.notNull(info,"任务已删除");
        task.setWorkorderInfo(info);
        return task;
    }

    public TaskProcess saveTaskProcess(TaskInfo info, String processTitle, String processContent, Integer eventType) {
        TaskProcess process = new TaskProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType);
        process.setProcessState(info.getState());
        if(StringUtils.isNotBlank(processContent)){
            process.setContent(processContent);
        }else {
            process.setContent(NULL_JSON);
        }
        process.setUserInfo(NULL_JSON);
        process.setSubState(info.getSubState());
        process.setProcessTitle(processTitle);
        process.setTenantId(info.getTenantId());
        process.setCreatedBy(info.getModifiedBy());
        process.setModifiedBy(info.getModifiedBy());
        taskProcessDao.save(process);
        return process;
    }
}
