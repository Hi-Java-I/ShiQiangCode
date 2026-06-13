package com.naiterui.ehp.bs.cms.modules.app.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class AssistantRoleVO {
    private Long id;

    private Integer postId;

    private String postName;

    private Integer companyId;

    private String companyName;

    private Date createdAt;

    private Long createdBy;

    private Date changedAt;

    private Long changedBy;

    @TableField(exist = false)
    private List<Long> menuIdList;

    @TableField(exist = false)
    private Integer accountNum;
}
