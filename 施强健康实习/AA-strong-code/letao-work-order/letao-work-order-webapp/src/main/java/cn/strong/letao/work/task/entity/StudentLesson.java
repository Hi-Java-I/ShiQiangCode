package cn.strong.letao.work.task.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@Data
public class StudentLesson implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * 单课ID
     */
    private Long courseSingleId;
    
    /**
     * 上课时间
     */
    private LocalDateTime startTime;
    
    /**
     * 下课时间
     */
    private LocalDateTime endTime;

    /**
     * 是否已结束
     */
    private Boolean isEnd;
    
    /**
     * 科目名称
     */
    private String subjectName;
    
    /**
     * 教师姓名
     */
    private String teacherName;
    
    /**
     * 班级ID
     */
    private Long classId;
    
    /**
     * 班级名称
     */
    private String className;

    /**
     * 学校ID
     */
    private Long schoolId;
}