package cn.strong.letao.work.task.dao.mapper;

import cn.strong.letao.work.task.entity.Klass;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

public interface KlassMapper {
    
    /**
     * 查询教师的班级信息
     *
     * @param userId 教师用户ID
     * @return 教师班级列表
     */
    Set<Klass> findTeacherClasses(@Param("userId") Long userId);
    
    /**
     * 查询学生的班级信息
     *
     * @param userId 学生用户ID
     * @return 学生班级列表
     */
    Set<Klass> findStudentClasses(@Param("userId") Long userId);

    String findClassNameByClassId(@Param("classId") Long classId);
    
}