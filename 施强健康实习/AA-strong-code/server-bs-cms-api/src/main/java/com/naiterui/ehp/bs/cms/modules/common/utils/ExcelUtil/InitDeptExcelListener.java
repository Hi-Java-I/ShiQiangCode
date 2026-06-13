package com.naiterui.ehp.bs.cms.modules.common.utils.ExcelUtil;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.vo.InitDeptVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/19
 * @Description: easyExcel Listener 
 */
@Slf4j
@Component
public class InitDeptExcelListener extends AnalysisEventListener<InitDeptVO> {
    @Autowired
    private CMSMapper cmsMapper;
    @Autowired
    private DeptMapper deptMapper;

    private static InitDeptExcelListener initDeptExcelListener;

    @PostConstruct
    public void init(){
        initDeptExcelListener = this;
    }
    
    /**
     * 批处理阈值
     */
    private static final int BATCH_COUNT = 10000;
    
    List<InitDeptVO> list = new ArrayList<>(BATCH_COUNT);

    @Override
    public void invoke(InitDeptVO initDeptVO, AnalysisContext analysisContext) {
        list.add(initDeptVO);
        if (list.size() >= BATCH_COUNT) {
            saveData();
            list.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        saveData();
    }

    private void saveData(){
        //已经存在的部门名字不插入
        List<Dept> oldAllDeptList = initDeptExcelListener.deptMapper.getAllSelect();
        List<String> deptNameList = list.stream().map(InitDeptVO::getName).collect(Collectors.toList());
        oldAllDeptList.stream().forEach(o->{
            String deptName = o.getName();
            if(deptNameList.contains(deptName)){
                deptNameList.remove(deptName);
            }
        });
        if(CollectionUtils.isEmpty(deptNameList)){
            return;
        }
        log.info("deptNameList:{}", JSON.toJSONString(deptNameList));
        initDeptExcelListener.cmsMapper.saveDeptNameList(deptNameList);
        List<Dept> allDeptList = initDeptExcelListener.deptMapper.getAllSelect();
        Map<String, List<Dept>> deptNameMap = allDeptList.stream().collect(Collectors.groupingBy(Dept::getName));
        List<Dept> deptList = new ArrayList<>();
        list.forEach(l->{
            List<Dept> deptIdList = deptNameMap.get(l.getName());
            List<Dept> deptParentNameList = deptNameMap.get(l.getParentName());
            Dept dept = new Dept();
            dept.setId(deptIdList.get(0).getId());
            if(CollectionUtils.isNotEmpty(deptParentNameList)){
                dept.setParentId(deptParentNameList.get(0).getId());
            }else {
                //一级部门
                dept.setParentId(-1L);
            }
            dept.setOrderNum(l.getOrderNum());
            deptList.add(dept);
        });
        log.info("deptList:{}", JSON.toJSONString(deptList));
        initDeptExcelListener.deptMapper.updateDeptByIds(deptList);
    }
}