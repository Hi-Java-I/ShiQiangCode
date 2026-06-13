package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.naiterui.ehp.bs.doctor.constants.CockpitConstants;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 *驾驶舱数据库实体类
 * @author Gao Linhua
 */
@Data
@TableName("platform_cockpit_data_config")
@AllArgsConstructor
@NoArgsConstructor
public class PlatformCockpitDataConfigEntity {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     *平台Id, 0:全平台
     */
    private Long paltformId= CockpitConstants.PALTFORMID;
    /**
     * 数据JSON
     */
    private String dataJson;
    /**
     * 平台驾驶舱类型；1：静态；2：动态
     */
    private Integer dataType;
    /**
     * 版本号
     */
    @Version
    private Integer version;
    /**
     * 逻辑删除位
     */
    @TableLogic
    private Boolean delFlag;
    /**
     * 创建人ID
     */
    private Long createdBy=0L;
    /**
     * 创建时间
     */
    @TableField(
            fill = FieldFill.INSERT_UPDATE
    )
    private LocalDateTime createdAt;
    /**
     * 修改人ID
     */
    private Long changedBy=0L;
    /**
     * 修改日期
     */
    @TableField(
            fill = FieldFill.INSERT_UPDATE
    )
    private LocalDateTime changedAt;
}
