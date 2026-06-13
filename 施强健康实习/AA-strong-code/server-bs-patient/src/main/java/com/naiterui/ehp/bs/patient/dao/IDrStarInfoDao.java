package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrStarInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.vo.doctor.StarInfoVO;

public interface IDrStarInfoDao extends IEntityDao<DrStarInfo,Long> {

    /**
     * 查询明星医生
     * IDrStarInfoDao.findDrStarInfo()
     * @Author YongYang
     * @Date 2016年7月20日
     * @since 1.0.0
     * @param num
     * @return
     */
    List<StarInfoVO> findDrStarInfo(int num);

}
