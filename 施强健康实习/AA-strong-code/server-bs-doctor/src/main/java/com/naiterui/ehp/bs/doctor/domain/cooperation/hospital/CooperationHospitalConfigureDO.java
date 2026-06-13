package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author liuqiuyi
 * @date 2022/12/15 14:40
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cooperation_hospital_configure")
public class CooperationHospitalConfigureDO implements Serializable {
    private static final long serialVersionUID = 72351581788830463L;

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 配置类型 0-医院信息配置 1-科室信息配置
     */
    private Integer configureType;

    /**
     * 区域 id
     */
    private Long areaId;

    /**
     * 医院 id
     */
    private Long hospitalId;

    /**
     * 科室 id
     */
    private Long departmentId;

    /**
     * 配置信息的 json 字符串
     */
    private String configureStr;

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

    public static CooperationHospitalConfigureDO buildDefaultDO(){
        return CooperationHospitalConfigureDO.builder()
                .version(0)
                .delFlag(DelFlagEnum.NO.getValue())
                .createdAt(LocalDateTime.now())
                .createdBy(1L)
                .changedAt(LocalDateTime.now())
                .changedBy(1L)
                .build();
    }
}
