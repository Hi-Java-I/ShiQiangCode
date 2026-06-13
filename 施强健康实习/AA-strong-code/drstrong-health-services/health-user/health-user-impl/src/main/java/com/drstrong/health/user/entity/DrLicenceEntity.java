package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 医生证件记录
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-05-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_licence")
public class DrLicenceEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 文件类型1:个人照片,2:工作证,3:医师执业证,4:身份证,5:职称证书,6:医师资格证
     */
    private Integer type;

    /**
     * 证件版本，0无版本信息 1新版 2旧版
     */
    private Integer versionType;

    /**
     * 证件编号
     */
    private String number;

    /**
     * 文件相对路径，如果有多张图逗号分隔，顺序：正，反；照片页，信息页

     */
    private String url;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 数据库锁
     */
    private Integer version;


}
