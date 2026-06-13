package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.WeixinInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 微信信息持久化
 * @Description <详细描述>
 * @see IEntityDao
 * @author Amber E-mail:E-mail地址
 * @version 2015年6月23日 下午6:21:49 by Amber
 */
public interface IWeixinInfoDao extends IEntityDao<WeixinInfo,Long> {

    WeixinInfo getWeixinInfo(String unionId, String openId);

}