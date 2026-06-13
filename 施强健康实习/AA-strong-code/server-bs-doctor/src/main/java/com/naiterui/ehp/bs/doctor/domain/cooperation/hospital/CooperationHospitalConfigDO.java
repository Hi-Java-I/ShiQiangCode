package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author lsx
 * @date 2024/03/19 14:40
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cooperation_hospital_config")
public class CooperationHospitalConfigDO implements Serializable {
    private static final long serialVersionUID = 72351581788830463L;

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;

    /**
     * 宣广部门ID
     */
    private String promotionDepartmentId;

    /**
     * 宣广部门名称
     */
    private String promotionDepartmentName;


    /**
     * 医院 id
     */
    private Long hospitalId;

    /**
     * 真实医院 id
     */
    private Long realHospitalId;

    /**
     * 医生 id
     */
    private Long doctorId;

    /**
     * 完成状态：0-未完成，1-已完成
     */
    private Integer completeStatus;

    /**
     * 知情同意书链接
     */
    private String url;

    /**
     * 配置信息的 json 字符串
     */
    private String configStr;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

}
