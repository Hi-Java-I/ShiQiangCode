package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @author: zkp
 * @date: 2021/9/7
 */

@Data
@TableName("dr_department")
public class Department {


    @TableId(value = "id",type = IdType.ID_WORKER)
    private Integer id;
    private String name;
    private int parentId;
    private Boolean available;
    private String createdBy;
    private Date createdAt;
    private String changedBy;
    private Date changedAt;
    private Integer sort;

}
