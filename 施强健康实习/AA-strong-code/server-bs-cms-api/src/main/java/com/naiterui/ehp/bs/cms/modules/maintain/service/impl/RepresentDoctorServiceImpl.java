package com.naiterui.ehp.bs.cms.modules.maintain.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.bo.im.ListLongBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.feign.IMFeignClient;
import com.naiterui.ehp.bs.cms.common.utils.AsynUtils;
import com.naiterui.ehp.bs.cms.modules.maintain.mapper.RepresentDoctorMapper;
import com.naiterui.ehp.bs.cms.modules.maintain.po.ExcelBsPO;
import com.naiterui.ehp.bs.cms.modules.maintain.po.ExcelDoctorPO;
import com.naiterui.ehp.bs.cms.modules.maintain.service.RepresentDoctorService;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ReDoctorExcelVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/5/19
 * @Description:
 */
@Slf4j
@Service
public class RepresentDoctorServiceImpl implements RepresentDoctorService{

    @Autowired
    private RepresentDoctorMapper reDoctorMapper;

    @Autowired
    private IMFeignClient imFeignClient;
    
    @Autowired
    private DeptMapper deptMapper;

    @Override
    public void saveRepresentDoctor(MultipartFile file) throws BusinessException {
        List<ReDoctorExcelVO> list;
        try {
            list = EasyExcel.read(file.getInputStream()).head(ReDoctorExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写");
        }
        if (!CollectionUtils.isEmpty(list)) {
            Long userId = UserUtils.getUser().getId();
            //校验医生是否存在
            checkDoctor(list);
            //校验代表大区
//            checkDeptName(list);
            
            //获取所有医药代表
            List<String> excelBusErpList = list.stream().map(ReDoctorExcelVO::getErpId).distinct().collect(Collectors.toList());
            //查询数据库中已经存在的医药代表
            List<ExcelBsPO> bsPOList = reDoctorMapper.selectBusInfo(excelBusErpList);
            List<String> existErpId = bsPOList.stream().map(ExcelBsPO::getErpId).collect(Collectors.toList());
            
            Set<String> reDocIdSet = bsPOList.stream().collect(Collectors.groupingBy(e -> e.getErpId() + "_" + e.getDoctorId())).keySet();
            
            Map<String, List<ExcelBsPO>> existErpMap = bsPOList.stream().collect(Collectors.groupingBy(ExcelBsPO::getErpId));
            //去除数据库中已有的代表和医生关系
            List<ReDoctorExcelVO> disList = list.stream().filter(l -> !reDocIdSet.contains(l.getErpId() + "_" + l.getDoctorId())).collect(Collectors.toList());
            //没有的医药代表提示错误
            List<ReDoctorExcelVO> noExistReList = disList.stream().filter(l -> !existErpId.contains(l.getErpId())).collect(Collectors.toList());
            disList.removeAll(noExistReList);
            disList.forEach(l -> l.setRepresentId(existErpMap.get(l.getErpId()).get(0).getId()));

            if (!CollectionUtils.isEmpty(noExistReList)) {
                Set<String> noExistErpIdSet = noExistReList.stream().map(ReDoctorExcelVO::getErpId).collect(Collectors.toSet());
                throw new BusinessException("erp编号" + StringUtils.join(noExistErpIdSet.toArray(), ",") + "不存在");
//                ArrayList<ReDoctorExcelVO> disNoExistReList = noExistReList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(o -> o.getErpId()))), ArrayList::new));
//                reDoctorMapper.insertRepresent(disNoExistReList, userId);
//                List<ExcelBsPO> nowExistList = reDoctorMapper.selectBusInfo(noExistReList.stream().map(ReDoctorExcelVO::getErpId).distinct().collect(Collectors.toList()));
//                Map<String, List<ExcelBsPO>> nowExistErpIdMap = nowExistList.stream().collect(Collectors.groupingBy(ExcelBsPO::getErpId));
//                noExistReList.forEach(l -> l.setRepresentId(nowExistErpIdMap.get(l.getErpId()).get(0).getId()));
//                disList.addAll(noExistReList);
            }
//            List<ReDoctorExcelVO> disErpList = list.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(o -> o.getErpId()))), ArrayList::new));
//            if(!CollectionUtils.isEmpty(disErpList)){
//                //更新医药代表信息
//                reDoctorMapper.updateBusInfo(disErpList,userId);   
//            }
            List<ReDoctorExcelVO> disDocReList = disList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(o -> o.getErpId() + "_" + o.getDoctorId()))), ArrayList::new));
            //更新医药代表信息，插入医代关系和清除缓存
            saveAndClearCache(userId, disDocReList);
        }
    }

    /**
     * 更新医药代表信息，插入医代关系和清除缓存
     * @param list
     * @param userId
     * @param disList
     */
    private void saveAndClearCache(Long userId, List<ReDoctorExcelVO> disDocReList) throws BusinessException {
        if (!CollectionUtils.isEmpty(disDocReList)) {
            List<Long> insertDocIdList = disDocReList.stream().map(ReDoctorExcelVO::getDoctorId).distinct().collect(Collectors.toList());
            //医药代表和医生已有关系
            if(!CollectionUtils.isEmpty(insertDocIdList)){
                log.info("已有的医生代表全部解绑,insertDocIdList:{},userId:{}", JSON.toJSONString(insertDocIdList),userId);
                //已有的医生代表全部解绑 
                reDoctorMapper.updateDocRe(insertDocIdList,userId);   
            }
            //插入医药代表和医助关系
            reDoctorMapper.insertRepDoctor(disDocReList, userId);

            AsynUtils.executor.execute(() -> {
                //处理医药代表和医生聊天群组关系
                if(insertDocIdList !=null){
                    ListLongBO listLongBO = new ListLongBO();
                    listLongBO.setLongs(insertDocIdList);
                    try {
                        imFeignClient.modifyGroup(listLongBO);
                    } catch (BusinessException e) {
                        log.info("处理医药代表和医生聊天群组关系异常e:{}",e);
                    }
                }
            });
        }
//        //由于可以更新代表大区信息，这样还需要判断原大区信息，比较麻烦，所以全部缓存都清除
//        for(int i=1;i<12;i++){
//            RedisUtil.keyOps().delete(CacheConstants.RE_DOCTOR + i); 
//        }
//        //删除管理员医代缓存
//        RedisUtil.keyOps().delete(CacheConstants.RE_DOCTOR + "-1");
    }

    /**
     * 校验医生是否存在
     * @param list
     * @throws BusinessException
     */
    private void checkDoctor(List<ReDoctorExcelVO> list) throws BusinessException {
        //获取医生信息
        List<String> docPhoneList = list.stream().map(ReDoctorExcelVO::getDoctorPhone).distinct().collect(Collectors.toList());
        List<ExcelDoctorPO> excelDoctorList = reDoctorMapper.selectDocInfo(docPhoneList);
        //查看医生信息是否缺少
        Map<String, List<ExcelDoctorPO>> docPhoneMap = excelDoctorList.stream().collect(Collectors.groupingBy(ExcelDoctorPO::getPhone));
        for (int i = 0; i < list.size(); i++) {
            ReDoctorExcelVO reDoctorExcelVO = list.get(i);
            List<ExcelDoctorPO> existDoctorList = docPhoneMap.get(reDoctorExcelVO.getDoctorPhone());
            if (CollectionUtils.isEmpty(existDoctorList)) {
                throw new BusinessException(reDoctorExcelVO.getDoctorName() + "不存在");
            } else {
                reDoctorExcelVO.setDoctorId(existDoctorList.get(0).getId());
            }
        }
    }

    /**
     * 校验大区是否存在
     * @param list
     * @throws BusinessException
     */
    private void checkDeptName(List<ReDoctorExcelVO> list) throws BusinessException {
        List<Dept> deptList = deptMapper.getAllSelect();
        Map<String, List<Dept>> depNameMap = deptList.stream().collect(Collectors.groupingBy(Dept::getName));
        for(ReDoctorExcelVO re :list){
            List<Dept> depIdList = depNameMap.get(re.getDeptName());
            if(CollectionUtils.isEmpty(depIdList)){
                throw new BusinessException(re.getDeptName() + "不存在");
            }
            re.setDeptId(depIdList.get(0).getId());
        }
    }
}