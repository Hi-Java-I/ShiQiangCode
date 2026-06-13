package com.naiterui.ehp.bs.patient.service.impl;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bs.patient.dao.IHospitalDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IHospitalService;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.cache.BaseParamCacheUtil;
import com.naiterui.ehp.bs.patient.vo.common.CityVO;
import com.naiterui.ehp.bs.patient.vo.common.HospitalVO;

/**
 * 医院接口实现类
 * <P>File name : HospitalService.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年9月11日 </P>
 */
@Service
public class HospitalServiceImpl implements IHospitalService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HospitalServiceImpl.class);

    @Autowired
    private IHospitalDao hospitalDao;

    @Override
    public List<HospitalVO> getHospitalList(Integer cityId, String name) {
        List<Integer> cityIds = new ArrayList<>();
        cityIds.add(cityId);
        CityVO city = BaseParamCacheUtil.getCityFromRedis(cityId);
        if (city != null) {
            // 获取当前城市所有子类id
            cityIds.addAll(BaseParamCacheUtil.getChildCityIds(city));
            // } else {
            // TODO：缓存里没有，从数据库查询
        }

        List<Hospital> hospitalList = this.hospitalDao.getHospitalList(cityIds, name);
        List<HospitalVO> voList = new ArrayList<>();
        for (Hospital hpt : hospitalList) {
            HospitalVO vo = new HospitalVO();
            BeanUtils.copyProperties(hpt, vo);
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public Hospital getHospitalById(Integer id) {
        return this.hospitalDao.get(id);
    }

    @Override
    public String searchHospitals(String keyword) throws BusinessException {
        // 配置文件获取搜索服务地址
        String searchUrl = ConfigKeyUtil.getString(ConfigKeyUtil.HOSPITAL_SEARCH_URL);
        if (searchUrl == null) {
            // 搜索地址配置信息错误
            LOGGER.error("---------- hospital search config error url is null!");
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        // 参数处理
        // 拼接关键字
        try {
            searchUrl += URLEncoder.encode(keyword, "utf-8");
        } catch (Exception e) {
            // 关键字编码异常，返回空参数结果集
            LOGGER.error("---------- hospital search error keyword error {}", keyword, e);
        }
        // 远程调用
        String result = RpcHttpUtils.syncCallGet(searchUrl).getData();
        return result;
    }

}
