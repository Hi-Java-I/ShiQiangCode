package com.naiterui.ehp.bs.cms.modules.active.entity;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.*;
import com.naiterui.ehp.bs.cms.modules.active.job.ActiveJob;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigInteger;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * @author admin
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class UserActive implements Serializable {
    private static final long serialVersionUID = 751680820752568717L;

    @TableId
    @ApiModelProperty(value = "主键ID")
    private BigInteger id;

    @ApiModelProperty(value = "统计日期")
    private Date statDate;

    @ApiModelProperty(value = "统计类型 1-日活 2-月活")
    private Integer activeType;

    @ApiModelProperty(value = "活跃用户数")
    private Integer activityUsers;

    @ApiModelProperty(value = "客户端类型 1-患者端，2-医生端，3-销售端")
    private Integer platformType;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    @ApiModelProperty(value = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    @ApiModelProperty(value = "修改时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    @ApiModelProperty(value = "修改人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String changedBy;

    @ApiModelProperty(value = "是否删除 0：正常 1：删除")
    @TableLogic
    private Integer delFlag;

    public void initField() {
        String now = DateUtil.now();
        this.statDate = DateUtil.parse(now, ActiveJob.YYYY_MM_DD);
        this.activityUsers = 0;
        if(changedBy==null){
            this.setChangedBy("system");
        }
        if(changedAt==null){
            this.setChangedAt(new Date());
        }
    }

    public void initFieldWithoutStatDate() {
//        String now = DateUtil.now();
//        this.statDate = DateUtil.parse(now, ActiveJob.YYYY_MM_DD);
        this.activityUsers = 0;
        if(changedBy==null){
            this.setChangedBy("system");
        }
        if(changedAt==null){
            this.setChangedAt(new Date());
        }
    }

}
