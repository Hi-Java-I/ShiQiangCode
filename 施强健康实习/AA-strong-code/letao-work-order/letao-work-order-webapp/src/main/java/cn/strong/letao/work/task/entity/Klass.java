package cn.strong.letao.work.task.entity;

import lombok.Data;
import java.io.Serializable;

@Data
public class Klass implements Serializable {
    private static final long serialVersionUID = 1L;
    
    /**
     * 班级ID
     */
    private Long classId;
    
    /**
     * 班级名称
     */
    private String className;
    
    /**
     * 班级类型
     * 1- 行政班
     * 2- 选修班
     * 3- 学校分班
     * 4- 个人分班
     */
    private Integer type;
    
    /**
     * 学校ID
     */
    private Long schoolId;
    
    /**
     * 是否过期
     */
    private Integer isExpired;
    
    /**
     * 是否删除
     */
    private Integer isDeleted;
}