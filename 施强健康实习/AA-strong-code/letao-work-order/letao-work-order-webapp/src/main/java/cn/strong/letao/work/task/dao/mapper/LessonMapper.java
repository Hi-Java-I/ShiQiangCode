package cn.strong.letao.work.task.dao.mapper;

import cn.strong.letao.work.task.entity.Lesson;
import cn.strong.letao.work.task.entity.StudentLesson;
import cn.strong.letao.work.task.entity.TeacherLesson;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface LessonMapper {
    
    /**
     * 查询教师的课表信息
     *
     * @param teacherId 教师ID
     * @param classIds  教授班级ID列表
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return 教师课表列表
     */
    List<TeacherLesson> findTeacherLesson(@Param("teacherId") Long teacherId,
                                          @Param("classIds") Set<Long> classIds,
                                          @Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);
    
    /**
     * 查询学生的课表信息
     *
     * @param classIds  班级ID列表
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return 学生课表列表
     */
    List<StudentLesson> findStudentLesson(@Param("classIds") Set<Long> classIds,
                                          @Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);


    TeacherLesson findTeacherLessonByCourseSingleId(@Param("courseSingleId") Long courseSingleId);

    StudentLesson findStudentLessonByCourseSingleId(@Param("courseSingleId") Long courseSingleId);

}