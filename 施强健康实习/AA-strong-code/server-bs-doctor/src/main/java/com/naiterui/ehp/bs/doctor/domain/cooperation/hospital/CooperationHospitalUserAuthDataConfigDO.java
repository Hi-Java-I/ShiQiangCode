package com.naiterui.ehp.bs.doctor.domain.cooperation.hospital;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/6/28
 * Time: 14:24
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("cooperation_hospital_user_auth_data_config")
public class CooperationHospitalUserAuthDataConfigDO implements Serializable {

    /**
     * 主键
     **/
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 合作医院配置表Id
     */
    private Long configId;

    /**
      所属医院id
     */
    private Long hospitalId;

    /**
     * 所属科室id
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    private Integer configType;

    /**
     * 中台用户中心ID
     */
    private Long ucUserId;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 标记状态
     */
    private Integer delFlag;

    /**
     * 操作人
     */
    private Long createdBy;

    /**
     * 操作时间
     */
    private LocalDateTime createdAt;

    /**
     * 操作人
     */
    private Long changedBy;

    /**
     * 操作时间
     */
    private LocalDateTime changedAt;
}
