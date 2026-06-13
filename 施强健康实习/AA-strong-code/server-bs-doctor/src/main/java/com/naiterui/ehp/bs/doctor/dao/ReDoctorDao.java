package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.bo.BsUserDoctorBo;
import com.naiterui.ehp.bs.doctor.domain.BsUserDoctor;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/6
 * @Description:
 */
public interface ReDoctorDao extends IEntityDao<BsUserDoctor, Long> {
    /**
     * 保存代表和医生关系
     *
     * @param doctorId
     * @param repId
     * @return
     */
    @Transactional(readOnly = false)
    void saveReDoctor(Long doctorId, Long repId);

    /**
     * 查询医生绑定销售的数量
     */
    Long selectDoctorBindingCount(Long doctorId);

    /**
     *根据doctorId列表查询绑定BD的id
     */
    List<BsUserDoctorBo> queryUcUserInfoId(List<Long> doctorIdList);
}