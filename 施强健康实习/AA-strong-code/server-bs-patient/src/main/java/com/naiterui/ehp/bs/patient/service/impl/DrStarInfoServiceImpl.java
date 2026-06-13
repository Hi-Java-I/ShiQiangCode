package com.naiterui.ehp.bs.patient.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.patient.dao.IDrStarInfoDao;
import com.naiterui.ehp.bs.patient.service.IDrStarInfoService;
import com.naiterui.ehp.bs.patient.vo.doctor.StarInfoVO;

@Service
public class DrStarInfoServiceImpl implements IDrStarInfoService {

    @Autowired
    private IDrStarInfoDao drStarInfoDao;

    /**
     * 查询明星医生
     * @Author YongYang
     * @Date 2016年7月21日
     * @since 1.0.0
     * @param num
     * @return
     * @see com.naiterui.ehp.bs.patient.service.IDrStarInfoService#findDrStarInfo(int)
     */
    @Override
    public List<StarInfoVO> findDrStarInfo(int num) {
        return this.drStarInfoDao.findDrStarInfo(num);
    }

}
