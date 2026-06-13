package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bp.domain.City;
import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigHospitalBO;
import com.naiterui.ehp.bs.doctor.dao.ICityDao;
import com.naiterui.ehp.bs.doctor.dao.IHospitalDao;
import com.naiterui.ehp.bs.doctor.domain.DrHospital;
import com.naiterui.ehp.bs.doctor.dto.HospitalListDTO;
import com.naiterui.ehp.bs.doctor.mapper.DrHospitalMapper;
import com.naiterui.ehp.bs.doctor.service.IHospitalService;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.vo.HospitalSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.vo.HospitalVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.text.Collator;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HospitalServiceImpl implements IHospitalService {

    @Autowired
    private IHospitalDao hospitalDao;

    @Autowired
    private ICityDao cityDao;

    @Resource
    private DrHospitalMapper drHospitalMapper;

    @Override
    public List<HospitalVO> getHopitalList(Integer cityId, String name) {
        List<Hospital> hospitalList = this.hospitalDao.getHospitalListByCity(cityId, name);

        // 查询市级城市ID下属各区的医院
        if (StringUtils.isEmpty(name)) {
            City city = this.cityDao.get(cityId);
            if (city != null && city.getType().equals(PropertyValueConstants.AREA_TYPE_CITY)) {
                List<City> cityList = this.cityDao.getCityByPid(cityId);
                List<Hospital> hopsitals = this.getHopitalsByCitys(cityList).stream().sorted(Comparator.comparing(Hospital::getType).thenComparing(Comparator.comparing(Hospital::getCreatedAt).reversed())).collect(Collectors.toList());
                if (hopsitals.size() > 0) {
                    hospitalList.addAll(hopsitals);
                }
            }
        }

        Map<Integer, List<Hospital>> levelMap = this.handleHospitalLevel(hospitalList);
        List<Hospital> resultlist = this.handleHospitalName(levelMap);

        List<HospitalVO> voList = new ArrayList<>();
        for (Hospital hpt : resultlist) {
            HospitalVO vo = new HospitalVO();
            BeanUtils.copyProperties(hpt, vo);
            voList.add(vo);
        }
        return voList;

    }

    private Map<Integer, List<Hospital>> handleHospitalLevel(List<Hospital> hospitalList) {
        Map<Integer, List<Hospital>> levelMap = new HashMap<>();

        for (Hospital hospital : hospitalList) {
            switch (hospital.getLevelType()) {// 判断医院的等级
                case PropertyValueConstants.HOSPITAL_LEVEL_THREE_TOP:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_TOP) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_THREE_TOP, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_TOP).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_A:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_A) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_A, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_A).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_B:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_B) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_B, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_B).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_C:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_C) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_C, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_THREE_GRADE_C).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_A:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_A) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_A, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_A).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_B:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_B) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_B, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_B).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_C:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_C) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_C, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_TWO_GRADE_C).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_A:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_A) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_A, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_A).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_B:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_B) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_B, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_B).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_C:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_C) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_C, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_ONE_GRADE_C).add(hospital);
                    }
                    break;
                case PropertyValueConstants.HOSPITAL_LEVEL_GRADE_DEFALT:
                    if (levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_GRADE_DEFALT) == null) {
                        List<Hospital> hlist = new ArrayList<>();
                        hlist.add(hospital);
                        levelMap.put(PropertyValueConstants.HOSPITAL_LEVEL_GRADE_DEFALT, hlist);
                    } else {
                        levelMap.get(PropertyValueConstants.HOSPITAL_LEVEL_GRADE_DEFALT).add(hospital);
                    }
                    break;
                default:
                    break;
            }
        }
        return levelMap;
    }

    private List<Hospital> handleHospitalName(Map<Integer, List<Hospital>> levelMap) {
        List<Hospital> resultlist = new ArrayList<>();
        int[] hoslevelsequeces = PropertyValueConstants.HOSPITAL_LEVEL_SEQUENCES;
        for (int hoslevelsequece : hoslevelsequeces) {
            List<Hospital> hlist = levelMap.get(hoslevelsequece);
            Map<String, Hospital> map = new HashMap<>();
            if (hlist != null && hlist.size() > 0) {
                for (Hospital hospital2 : hlist) {
                    map.put(hospital2.getName(), hospital2);
                }
                /*
                 * 按照医院名称首字母排序
                 */
                Comparator comparator = Collator.getInstance(Locale.CHINA);
                String[] hosNameArray = map.keySet().toArray(new String[map.keySet().size()]);
                Arrays.sort(hosNameArray, comparator);
                for (String aHosNameArray : hosNameArray) {
                    resultlist.add(map.get(aHosNameArray));
                }
            }

        }
        return resultlist;

    }

    /**
     * 根据城市列表获取医院 HospitalServiceImpl.getHopitalsByCitys()
     * @Author guoyongxiang
     * @Date 2015年12月2日
     * @since 1.5.0
     * @param cityList
     * @return
     */
    private List<Hospital> getHopitalsByCitys(List<City> cityList) {
        List<Integer> cityIds = new ArrayList<>();
        if (cityList != null && cityList.size() > 0) {
            for (City city : cityList) {
                cityIds.add(city.getId());
            }
        }
        List<Hospital> hopsitals = new ArrayList<>();
        if (cityIds.size() > 0) {
            hopsitals = this.hospitalDao.getHospitalListByCitys(cityIds);
        }
        return hopsitals;
    }

    /**
     * 根据医院id查询医院信息
     * HospitalServiceImpl.getHospitalVo()
     * <p>@Param : </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年5月3日 下午5:53:58</p>
     * @return :
     */
    @Override
    public HospitalVO getHospitalById(Integer hospitalId) {
        Hospital hospital = this.hospitalDao.getHospitalById(hospitalId);
        HospitalVO vo = new HospitalVO();
        if (hospital != null) {
            vo.setId(hospital.getId());// 医院id
            vo.setName(hospital.getName());// 医院名称
            vo.setCityId(hospital.getCityId());// 医院所在城市id
        }
        return vo;
    }

    @Override
    public List<ConfigHospitalBO> findByName(String name) {
        List<Hospital> hospitals = hospitalDao.findByName(name);
        return hospitals.stream().map(hospital -> {
            ConfigHospitalBO vo = new ConfigHospitalBO();
            vo.setHospitalId(hospital.getId().longValue());
            vo.setHospitalName(hospital.getName());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public PageResult<HospitalSimpleInfoVO> hospitalListPage(HospitalListDTO request) {
        // 分页查询
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DrHospital> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<DrHospital>(request.getPageNo(), request.getPageSize());
        LambdaQueryWrapper<DrHospital> wrapper = Wrappers.<DrHospital>lambdaQuery()
                .eq(request.getHospitalId() != null, DrHospital::getId, request.getHospitalId())
                .like(StrUtil.isNotEmpty(request.getHospitalName()), DrHospital::getName, request.getHospitalName());
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<DrHospital> pageResult = drHospitalMapper.selectPage(pageParam, wrapper);
        if (pageResult == null || CollectionUtil.isEmpty(pageResult.getRecords())) {
            return new PageResult<>(new ArrayList<>(), 0, request.getPageSize(), request.getPageNo());
        }
        List<HospitalSimpleInfoVO> vos = BeanUtil.copyToList(pageResult.getRecords(), HospitalSimpleInfoVO.class);
        return new PageResult<>(vos, (int) pageResult.getTotal(), request.getPageSize(), request.getPageNo());
    }

    @Override
    public HospitalVO getOtherOrg() {
        return HospitalVO.builder()
                .id(-1)
                .type(2)
                .name("其他机构")
                .cityId(0)
                .build();
    }
}
