package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;


import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployOperMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisSumPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.OperAnalysisService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.utils.Constant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * @Auther: llq
 * @Date: 2021/5/23
 * @Description:
 */
@Slf4j
@Service
public class OperAnalysisServiceImpl implements OperAnalysisService {

    //按日查询
    public static final String DAY_TYPE = "0";
    //按月查询
    public static final String MONTH_TYPE = "1";
    //按月查询
    @Autowired
    private EmployOperMapper employOperMapper;
    //药品客单价 0-50
    int one_interval;
    //药品客单价 50-100
    int Two_interval;
    //药品客单价 100-200
    int Three_interval;
    //药品客单价 200-300
    int four_interval;
    //药品客单价 300-500
    int five_interval;
    //药品客单价 500+
    int six_interval;

    /**
     * 日常数据查询
     * @param dateGte 查询类型
     * @return
     */
    @Override
    public List<OperationAnalysisPO> queryDailyPage(String dateGte) {
        List<OperationAnalysisPO> operationAnalysisPOS = null;
           if(dateGte == null){
               dateGte=DAY_TYPE;
           }
        if (dateGte.equals(MONTH_TYPE)){
            operationAnalysisPOS =  employOperMapper.selectOperAnalysisMonth();
        }else {
            operationAnalysisPOS =  employOperMapper.selectOperAnalysisDay();
        }
      return operationAnalysisPOS;
    }

    /**
     * 日均数据查询
     * @return
     */
    @Override
    public List<OperationAnalysisPO> queryAvgDailyPage() {
        return  employOperMapper.selectOperAnalysisAvg();
    }

    /**
     * 汇总数据查询
     * @return
     */
    @Override
    public OperationAnalysisSumPO querySumPage() {
        return  employOperMapper.selectOperAnalysisSum();
    }

    /**
     * 客单价范围查询
     * @return
     */
    @Override
    public  Map<String, Map<String, Integer>> queryMedicaPage() {
        initializatNum();
        employOperMapper.selectChinaMedicaPrice().forEach(l -> orderData(l));
        Map<String, Integer> chinaMedicaPrices = new HashMap<>();
        chinaMedicaPrices.put("six_interval",six_interval);
        chinaMedicaPrices.put("five_interval",five_interval);
        chinaMedicaPrices.put("four_interval",four_interval);
        chinaMedicaPrices.put("Three_interval",Three_interval);
        chinaMedicaPrices.put("Two_interval",Two_interval);
        chinaMedicaPrices.put("one_interval",one_interval);
        initializatNum();
        employOperMapper.selectWestMedicaPrice().forEach(l -> orderData(l));
        Map<String, Integer> westMedicaPrices  = new HashMap<String, Integer>();
        westMedicaPrices.put("six_interval",six_interval);
        westMedicaPrices.put("five_interval",five_interval);
        westMedicaPrices.put("four_interval",four_interval);
        westMedicaPrices.put("Three_interval",Three_interval);
        westMedicaPrices.put("Two_interval",Two_interval);
        westMedicaPrices.put("one_interval",one_interval);
        Map<String, Map<String, Integer>> mapMap=new HashMap<>();
        mapMap.put("westMedicaPrices",westMedicaPrices);
        mapMap.put("chinaMedicaPrices",chinaMedicaPrices);
        return mapMap;
    }

    /**
     * 汇总金额范围
     * @param medicaPrices 价格
     */
    public void orderData(String medicaPrices ){
        if (medicaPrices ==null){
            return;
        }
         if(Integer.parseInt(medicaPrices)-Constant.SIX<0){
             if(Integer.parseInt(medicaPrices)-Constant.FOUR<0){
                 if(Integer.parseInt(medicaPrices)-Constant.THREE<0){
                     if(Integer.parseInt(medicaPrices)-Constant.TWO<0){
                         if(Integer.parseInt(medicaPrices)-Constant.ONE<0){
                             one_interval ++;
                             return;
                         }
                         Two_interval ++;
                         return;
                     }
                     Three_interval ++;
                     return;
                 }
                 four_interval ++;
                 return;
             }
             five_interval ++;
         }else{
             six_interval ++;
         }
    }

    /**
     * 初始化数据
     */
    public void  initializatNum(){
        one_interval=0;
        Two_interval=0;
        Three_interval=0;
        four_interval=0;
        five_interval=0;
        six_interval=0;
    }
}