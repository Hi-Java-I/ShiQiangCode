package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Login;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ILoginDao;

@Repository
public class LoginDaoImpl extends CompatibleBaseDaoImpl<Login, Long> implements ILoginDao {

    @Override
    public boolean findCountByPhoneNum(String phoneNum) {
        String hql = "select count(*) from Login where phoneNum = ?";
        List<Long> list = super.findForAny(hql, new Object[]{phoneNum});
        if (list == null || list.isEmpty()) {
            return false;
        }
        return list.get(0) != 0;
    }

    @Override
    public Long saveLogin(Login login) {
        return super.save(login);
    }

    @Override
    public Login findLoginByPhoneNum(String phoneNum) {
        String hql = "from Login where phoneNum = ? ";
        List<Login> list = super.find(hql, phoneNum);
        if (list != null && list.size() == 1) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public void updateLogin(Login login) {
        super.update(login);
    }

    @Override
    public boolean findExsitSaltRecomm(String salt, String recommCode) {

        if (salt == null || "".equals(salt)) {
            return true;
        }

        if (StringUtils.isEmpty(recommCode)) {
            return true;
        }

        String hql = "select count(*) from Login where salt = ? or recommCode = ? ";
        List<Long> list = super.findForAny(hql, new Object[]{salt, recommCode});
        if (list == null || list.isEmpty()) {
            return true;
        }
        return list.get(0) != 0;
    }

    @Override
    public Login findLoginById(Long id) {
        return super.get(id);
    }

}
