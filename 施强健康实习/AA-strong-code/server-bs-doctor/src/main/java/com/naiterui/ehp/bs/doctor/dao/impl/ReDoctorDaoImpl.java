package com.naiterui.ehp.bs.doctor.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.bo.BsUserDoctorBo;
import com.naiterui.ehp.bs.doctor.dao.ReDoctorDao;
import com.naiterui.ehp.bs.doctor.domain.BsUserDoctor;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.enums.BsUserDoctorStatusEnum;
import com.naiterui.ehp.bs.doctor.mapper.BsUserDoctorMapper;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.sql.Wrapper;
import java.util.Date;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/6
 * @Description:
 */
@Repository
public class ReDoctorDaoImpl extends DefaultBaseDaoImpl<BsUserDoctor, Long> implements ReDoctorDao {
    @Resource
    private BsUserDoctorMapper bsUserDoctorMapper;


    @Override
    public void saveReDoctor(Long doctorId, Long repId) {
        BsUserDoctor bsUserDoctor = new BsUserDoctor();
        bsUserDoctor.setDoctor_id(doctorId);
        bsUserDoctor.setBusiness_id(repId);
        bsUserDoctor.setUd_status(0);
        bsUserDoctor.setCreated_at(new Date());
        bsUserDoctor.setCreated_by(String.valueOf(repId));
        super.save(bsUserDoctor);
    }

    @Override
    public Long selectDoctorBindingCount(Long doctorId) {
        return bsUserDoctorMapper.queryBdByDoctorId(doctorId);
    }

    @Override
    public List<BsUserDoctorBo> queryUcUserInfoId(List<Long> doctorIdList) {
        return bsUserDoctorMapper.queryUcUserInfoId(doctorIdList);
    }
}