package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.BsPartner;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPartnerDao;

@Repository
public class PartnerDaoImpl extends DefaultBaseDaoImpl<BsPartner, Long> implements IPartnerDao {

    /*
     * 获取默认合作方(公司) IPartnerDao.getDefaultPartner()
     */
    @Override
    public BsPartner getDefaultPartner() {

        String queryHql = " FROM BsPartner WHERE isDefault = 1";
        List<BsPartner> resultList = super.find(queryHql);
        if (null != resultList && resultList.size() > 0) {
            return resultList.get(0);
        }
        return null;
    }

    /*
     * 查询所有合作商信息列表
     */
    @Override
    public Map<Long, BsPartner> getPartnerAll() {
        Map<Long, BsPartner> resultMap = new HashMap<>();
        List<BsPartner> partnerList = super.find(" FROM BsPartner");
        if (null != partnerList && !partnerList.isEmpty()) {
            for (BsPartner partner : partnerList) {
                resultMap.put(partner.getId(), partner);
            }
        }
        return resultMap;
    }

    /**
     * 根据合作商id查询合作商信息
     * PartnerDaoImpl.getPartnerById()
     * <p>@Param : partnerId 合作商id </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年9月6日 下午12:33:22</p>
     * @return :
     */
    @Override
    public BsPartner getPartnerById(Long partnerId) {
        String queryHql = " FROM BsPartner WHERE id = ?";
        List<BsPartner> resultList = super.find(queryHql, partnerId);
        if (null != resultList && resultList.size() > 0) {
            return resultList.get(0);
        }
        return null;
    }

}
