package cn.strong.letao.work.task.facade;

import cn.strong.common.devkit.transfer.service.DevKitTransferOrgSchoolService;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.UrlTypeEnum;
import cn.strong.letao.work.order.model.dto.TaskTypeConfigDTO;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import cn.strong.letao.work.order.model.response.task.ToDoTaskResp;
import cn.strong.letao.work.task.config.LekeScheduleConfigProperties;
import cn.strong.letao.work.task.dao.mapper.KlassMapper;
import cn.strong.letao.work.task.dao.mapper.LessonMapper;
import cn.strong.letao.work.task.entity.Klass;
import cn.strong.letao.work.task.entity.StudentLesson;
import cn.strong.letao.work.task.entity.TeacherLesson;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 乐课校课日程功能服务
 *
 * @author Mars
 * @date 2025/7/27 15:11
 */
@Component
@Slf4j
public class LessonScheduleFacade {

    @Resource
    private KlassMapper klassMapper;

    @Resource
    private LessonMapper lessonMapper;

    @Resource
    private LekeScheduleConfigProperties lekeScheduleConfigProperties;

    @Resource
    private DevKitTransferOrgSchoolService devKitTransferOrgSchoolService;

    @Resource
    private OrgFacade orgFacade;

    private static final String LESSON_SCHOOL_CLASS_TYPE_NAME = "上课日程";
    private static final String PAD_SCHOOL_CLASS_URL = "leke:class:schoolclass?courseSingleId=%s";
    private static final Long TEACHER_ROLE_ID = 101L;

    public List<ToDoTaskResp> getTeacherScheduleList(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        Set<Klass> teacherClasses = klassMapper.findTeacherClasses(userId);
        if (CollectionUtils.isEmpty(teacherClasses)) {
            return Collections.emptyList();
        }
        Map<Long, String> klassMap = CollectionUtils.toMap(teacherClasses, Klass::getClassId, Klass::getClassName);

        List<TeacherLesson> teacherLesson = lessonMapper.findTeacherLesson(userId, klassMap.keySet(), startDate, endDate);
        if (CollectionUtils.isEmpty(teacherLesson)) {
            return Collections.emptyList();
        }

        // 补充班级名称
        teacherLesson.forEach(lesson -> lesson.setClassName(klassMap.get(lesson.getClassId())));

        return CollectionUtils.convertList(teacherLesson, this::buildSchedule);
    }

    private ToDoTaskResp buildSchedule(TeacherLesson teacherLesson) {
        ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
        toDoTaskResp.setTaskId(-teacherLesson.getCourseSingleId());
        // 如果是老师身份，日程名称显示【班级名称-学科名称】
        String title = teacherLesson.getClassName() + "-" + teacherLesson.getSubjectName();
        toDoTaskResp.setTitle(title);
        toDoTaskResp.setStartTime(teacherLesson.getStartTime());
        toDoTaskResp.setTimeoutTime(teacherLesson.getEndTime());
        if (BooleanUtils.isTrue(teacherLesson.getIsEnd())) {
            toDoTaskResp.setState(WorkOrderState.FINISHED.getCode());
        } else {
            toDoTaskResp.setState(WorkOrderState.PENDING.getCode());
        }
//        toDoTaskResp.setMessageContent("");  // 日程信息文案
//        toDoTaskResp.setMessageTitle(""); // 日程信息标题
        toDoTaskResp.setAppId(lekeScheduleConfigProperties.getLekeSchoolClassAppId());  // 乐课校课应用ID
        toDoTaskResp.setTypeName(LESSON_SCHOOL_CLASS_TYPE_NAME); // 乐课校课应用名称
        return toDoTaskResp;
    }

    public List<ToDoTaskResp> getStudentScheduleList(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        Set<Klass> studentClasses = klassMapper.findStudentClasses(userId);
        if (CollectionUtils.isEmpty(studentClasses)) {
            return Collections.emptyList();
        }
        Set<Long> classIds = CollectionUtils.convertToSet(studentClasses, Klass::getClassId);
        List<StudentLesson> studentLesson = lessonMapper.findStudentLesson(classIds, startDate, endDate);
        if (CollectionUtils.isEmpty(studentLesson)) {
            return Collections.emptyList();
        }

        return CollectionUtils.convertList(studentLesson, this::buildSchedule);
    }

    private ToDoTaskResp buildSchedule(StudentLesson studentLesson) {
        ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
        toDoTaskResp.setTaskId(-studentLesson.getCourseSingleId());
        // 如果是学生身份，日程名称就显示【学科名称-老师名称】
        String title = studentLesson.getSubjectName() + "-" + studentLesson.getTeacherName();
        toDoTaskResp.setTitle(title);
        toDoTaskResp.setStartTime(studentLesson.getStartTime());
        toDoTaskResp.setTimeoutTime(studentLesson.getEndTime());
        if (BooleanUtils.isTrue(studentLesson.getIsEnd())) {
            toDoTaskResp.setState(WorkOrderState.FINISHED.getCode());
        } else {
            toDoTaskResp.setState(WorkOrderState.PENDING.getCode());
        }
//        toDoTaskResp.setMessageContent("");  // 日程信息文案
//        toDoTaskResp.setMessageTitle(""); // 日程信息标题
        toDoTaskResp.setAppId(lekeScheduleConfigProperties.getLekeSchoolClassAppId());  // 乐课校课应用ID
        toDoTaskResp.setTypeName(LESSON_SCHOOL_CLASS_TYPE_NAME); // 乐课校课应用名称

        return toDoTaskResp;
    }

    public ToDoTaskResp getScheduleByCourseSingleId(Long courseSingleId, Long roleId) {
        ToDoTaskResp toDoTaskResp;
        Long schoolId;
        if (TEACHER_ROLE_ID.equals(roleId)) {
            TeacherLesson teacherLesson = lessonMapper.findTeacherLessonByCourseSingleId(courseSingleId);
            Asserts.notNull(teacherLesson, "该上课日程不存在");
            String className = klassMapper.findClassNameByClassId(teacherLesson.getClassId());
            teacherLesson.setClassName(className);
            toDoTaskResp = buildSchedule(teacherLesson);
            schoolId = teacherLesson.getSchoolId();
        } else {
            StudentLesson studentLesson = lessonMapper.findStudentLessonByCourseSingleId(courseSingleId);
            Asserts.notNull(studentLesson, "该上课日程不存在");
            toDoTaskResp = buildSchedule(studentLesson);
            schoolId = studentLesson.getSchoolId();
        }

        if (Objects.isNull(toDoTaskResp.getTaskId())) {
            return null;
        }
        setOrgRootIdAndName(schoolId, toDoTaskResp);

        // 设置跳转链接
        UrlDTO urlDTO = new UrlDTO();
        urlDTO.setType(UrlTypeEnum.PAD.getCode());
        urlDTO.setUrl(String.format(PAD_SCHOOL_CLASS_URL, courseSingleId));
        List<UrlDTO> targetUrls = Lists.newArrayList(urlDTO);
        TaskTypeConfigDTO taskTypeConfigDTO = new TaskTypeConfigDTO();
        taskTypeConfigDTO.setTargetUrls(targetUrls);
        toDoTaskResp.setTaskTypeConfigDTO(taskTypeConfigDTO);

        // 设置附件信息
//        List<Object> resourceList = lekeBeikeFacade.getResourceListByCourseSingleId(courseSingleId);
//        if (CollectionUtils.isNotEmpty(resourceList)) {
//            ExtraInfoDTO extraInfoDTO = new ExtraInfoDTO();
//            extraInfoDTO.setMessages(buildMessages(resourceList));
//            toDoTaskResp.setExtraInfoDTO(extraInfoDTO);
//        }

        Map<String, Integer> appIdAndTypeMap = lekeScheduleConfigProperties.getAppIdAndTypeMap();
        toDoTaskResp.setAppType(appIdAndTypeMap.get(toDoTaskResp.getAppId()));

        return toDoTaskResp;
    }

//    private List<ExtraInfoDTO.Message> buildMessages(List<Object> resourceList) {
//        List<ExtraInfoDTO.Message> messages = Lists.newArrayListWithCapacity(resourceList.size());
//        for (Object resource : resourceList) {
//            Map<String, Object> resourceMap = (Map<String, Object>) resource;
//            ExtraInfoDTO.Message message = new ExtraInfoDTO.Message();
//            message.setType(String.valueOf(resourceMap.get("typeIcon")));
//            message.setTitle(String.valueOf(resourceMap.get("resName")));
//            message.setId(String.valueOf(resourceMap.get("guid")));
//            message.setResId(String.valueOf(resourceMap.get("resId")));
//            messages.add(message);
//        }
//        return messages;
//    }

    private void setOrgRootIdAndName(Long schoolId, ToDoTaskResp toDoTaskResp) {
        if (Objects.isNull(schoolId)) {
            return;
        }
        try {
            Long orgRootId = devKitTransferOrgSchoolService.getInfraIdByLekeId(schoolId);
            if (Objects.isNull(orgRootId)) {
                return;
            }
            toDoTaskResp.setOrgRootId(orgRootId);
            toDoTaskResp.setOrgRootName(orgFacade.getOrgName(orgRootId));
        } catch (Exception e) {
            log.error("通过学校ID获取中台机构失败, schoolId:{}", schoolId, e);
        }
    }
}
