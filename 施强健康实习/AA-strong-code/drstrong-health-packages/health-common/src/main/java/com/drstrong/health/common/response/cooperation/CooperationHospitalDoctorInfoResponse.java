package com.drstrong.health.common.response.cooperation;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CooperationHospitalDoctorInfoResponse implements Serializable {

    private static final long serialVersionUID = 202412231352523523L;

    /**
     * 主键
     **/
    private Long id;

    /**
     * 区域 id
     */
    private Long areaId;

    /**
     * 医院 id
     */
    private Long hospitalId;

    /**
     * 科室 id 集合，按照英文逗号分隔
     */
    private String departmentIdStr;

    /**
     * 医生 id 集合，按照英文逗号分隔
     */
    private String doctorIdStr;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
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
