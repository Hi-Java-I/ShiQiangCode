package com.naiterui.ehp.bs.doctor.dao;

import java.util.Map;

import com.naiterui.ehp.bp.domain.BsPartner;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 医生、商务代表 合作方Dao

 * @since 2.2.0
 */
public interface IPartnerDao extends IEntityDao<BsPartner, Long> {

    /**
     * 获取默认合作方(公司)
     * IPartnerDao.getDefaultPartner()

     * @Date 2016年3月2日
     * @since 2.2.0
     * @return
     */
    BsPartner getDefaultPartner();

    /**
     * 查询所有合作商信息列表
     * @Description
     *              IPartnerDao.getPartnerAll()
     * @Author linhf
     * @Date 2016年4月7日
     * @since 1.0.0
     * @return
     */
    Map<Long, BsPartner> getPartnerAll();

    /**
     * 根据合作商id查询合作商信息
     * IPartnerDao.getDefaultPartner()
     * <p>@Param : partnerId 合作商id </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年9月6日 下午12:26:49</p>
     * @return :
     */
    BsPartner getPartnerById(Long partnerId);

}
