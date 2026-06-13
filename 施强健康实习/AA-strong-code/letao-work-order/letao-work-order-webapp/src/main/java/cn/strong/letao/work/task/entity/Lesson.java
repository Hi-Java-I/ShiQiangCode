package cn.strong.letao.work.task.entity;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class Lesson implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * 单课ID
     */
    private Long courseSingleId;
    
    /**
     * 班级ID
     */
    private Long classId;
    
    /**
     * 班级学科ID
     */
    private Long classSubjId;
    
    /**
     * 上课时间
     */
    private Date startTime;
    
    /**
     * 下课时间
     */
    private Date endTime;
    
    /**
     * 授课教师
     */
    private Long teacherId;
    
    /**
     * 教师姓名
     */
    private String teacherName;
    
    /**
     * 是否结束
     */
    private Integer isEnd;
    
    /**
     * 是否备课
     */
    private Integer isPrepared;
    
    /**
     * 学校ID
     */
    private Long schoolId;
    
    /**
     * 排课任务Id
     */
    private String planId;
    
    /**
     * 自动排课任务ID
     */
    private Long autoPlanId;
    
    /**
     * 是否删除
     */
    private Integer isDeleted;
    
    /**
     * 课堂类型,0:老版课堂; 1:直播课堂; 2:互动直播课堂; 3:音频互动课堂; 4:万人课堂
     */
    private Integer version;
}