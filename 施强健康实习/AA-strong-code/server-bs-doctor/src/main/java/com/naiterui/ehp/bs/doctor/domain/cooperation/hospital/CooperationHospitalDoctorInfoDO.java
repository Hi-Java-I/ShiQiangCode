package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.DelFlagEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Table;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 合作医院医生信息
 *
 * @author liuqiuyi
 * @date 2022/12/15 14:50
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
@TableName("cooperation_hospital_doctor_info")
public class CooperationHospitalDoctorInfoDO implements Serializable {
    private static final long serialVersionUID = 1684519861147629549L;

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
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

    public static CooperationHospitalDoctorInfoDO buildDefaultDO() {
        return CooperationHospitalDoctorInfoDO.builder()
                .version(0)
                .delFlag(DelFlagEnum.NO.getValue())
                .createdAt(LocalDateTime.now())
                .createdBy(1L)
                .changedAt(LocalDateTime.now())
                .changedBy(1L)
                .build();
    }
}
