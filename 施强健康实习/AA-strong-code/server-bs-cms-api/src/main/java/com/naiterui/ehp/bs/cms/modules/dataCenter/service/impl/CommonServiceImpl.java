package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployeeSalesMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.RepreDoctorPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.CommonService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.CityTileVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
@Service
public class CommonServiceImpl implements CommonService {

    @Autowired
    private EmployeeSalesMapper employeeSalesMapper;
    @Autowired
    private CityMapper cityMapper;
    @Autowired
    private DeptMapper deptMapper;
    
    @Override
    public List<RepreDoctorPO> getBussinessDoctorReleation(Long deptId) {
//        List<RepreDoctorPO> busDocRelationList;
//        //TODO 需要清除员工和医生绑定Excel缓存
//        Object object = RedisUtil.valueOps().getObject(CacheConstants.RE_DOCTOR + deptId);
//        if(object == null){
//            busDocRelationList = employeeSalesMapper.selectRepreDoctorRelation(deptId);
//            RedisUtil.valueOps().setObject(CacheConstants.RE_DOCTOR + deptId,busDocRelationList);
//        }else{
//            busDocRelationList = (List<RepreDoctorPO>)object;
//        }
        return employeeSalesMapper.selectRepreDoctorRelation(deptId);
    }

    @Override
    public List<RepreDoctorPO> getBussinessDoctorReleationNew(Long deptId) {
        String erpId = null;
        if(deptId == null){
            erpId = UserUtils.getUser().getErpId();
        }
        List<RepreDoctorPO> repreDoctorList = employeeSalesMapper.selectRepreDoctorRelationNew(deptId,erpId);
        if(CollectionUtils.isNotEmpty(repreDoctorList)){
            List<Dept> deptList = deptMapper.getByIds(repreDoctorList.stream().map(RepreDoctorPO::getDepartmentId).collect(Collectors.toSet()));
            Map<Long, List<Dept>> deptMap = deptList.stream().collect(Collectors.groupingBy(Dept::getId));
            repreDoctorList.forEach(r->{
                List<Dept> depts = deptMap.get(r.getDepartmentId());
                if(CollectionUtils.isNotEmpty(depts)){
                    r.setDepartmentName(depts.get(0).getName());
                }
            });
        }
        return repreDoctorList;
    }

    @Override
    public List<Long> handleQueryCity(List<Long> cityList) {
        List<Long> queryCityList = new ArrayList<>();
        if(CollectionUtils.isEmpty(cityList)){
            return queryCityList;
        }
        queryCityList.addAll(cityList);
        //获取cms省市区
        List<CmsCityVO> cmsCity = getCmsCity();
        //省
        for (CmsCityVO province : cmsCity) {
            Long value = province.getValue();
            //市
            List<CmsCityVO> cityChildren = province.getChildren();
            //查询省
            if(cityList.contains(value)){
                for (CmsCityVO city : cityChildren) {
                    //区
                    city.getChildren().forEach(c->queryCityList.add(c.getValue()));
                }
            }else{
                //查询市
                for (CmsCityVO city : cityChildren) {
                    if(cityList.contains(city.getValue())){
                        //区
                        city.getChildren().forEach(c->queryCityList.add(c.getValue()));
                    }
                }
            }
        }
        return queryCityList;
    }

    @Override
    public Map<Long, CityTileVO> handleCityProvince(List<Long> cityIdList) {
        //<市/区，省市>
        Map<Long, CityTileVO> map = new HashMap<>();
        //获取cms省市区
        List<CmsCityVO> cmsCity = getCmsCity();
        for (CmsCityVO province : cmsCity) {
            Long provinceId = province.getValue();
            if (cityIdList.contains(provinceId)) {
                CityTileVO provinceTile = new CityTileVO();
                provinceTile.setProvinceId(provinceId);
                provinceTile.setProvinceName(province.getLabel());
                map.put(provinceId, provinceTile);
                cityIdList.remove(provinceId);
            }
            List<CmsCityVO> cityChildren = province.getChildren();
            for (CmsCityVO city : cityChildren) {
                Long cityId = city.getValue();
                if (cityIdList.contains(cityId)) {
                    CityTileVO provinceTile = new CityTileVO();
                    provinceTile.setProvinceId(provinceId);
                    provinceTile.setProvinceName(province.getLabel());
                    provinceTile.setCityId(cityId);
                    provinceTile.setCityName(city.getLabel());
                    map.put(cityId, provinceTile);
                    cityIdList.remove(cityId);
                }
                for (CmsCityVO cmsCityVO : city.getChildren()) {
                    Long areaId = cmsCityVO.getValue();
                    if (cityIdList.contains(areaId)) {
                        CityTileVO provinceTile = new CityTileVO();
                        provinceTile.setProvinceId(provinceId);
                        provinceTile.setProvinceName(province.getLabel());
                        provinceTile.setCityId(cityId);
                        provinceTile.setCityName(city.getLabel());
                        map.put(areaId, provinceTile);
                        cityIdList.remove(areaId);
                    }
                }
            }
        }
        return map;
    }

    /**
     * 获取cms省市区
     * @return
     */
    private List<CmsCityVO> getCmsCity(){
        List<CmsCityVO> list;
        Object object = RedisUtil.valueOps().getObject(CacheConstants.HANDLE_CITY);
        if(object != null){
            list = (List<CmsCityVO>)object;
        }else {
            list = BaseTree.toCmsCityTree(cityMapper.findCmsAll());
        }
        return list;
    }
}