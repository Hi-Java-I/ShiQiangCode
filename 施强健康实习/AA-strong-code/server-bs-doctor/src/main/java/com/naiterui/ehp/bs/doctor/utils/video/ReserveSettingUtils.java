package com.naiterui.ehp.bs.doctor.utils.video;

import java.util.ArrayList;
import java.util.List;

public class ReserveSettingUtils {

    private static final int MIN = 0;
    private static final int MAX = 30;
    
    /**
     * 创建一周预约时间
     * ReserveSettingUtils.buildWeekReserveTime()
     * @Author YongYang
     * @Date 2016年10月8日
     * @since 1.0.0
     * @return
     */
    public static List<String> buildWeekReserveTime(){
        List<String> list = new ArrayList<>();
        for(int i=1;i<8;i++){
            for(int j=8;j<23;j++){
                list.add(buildNodeTime(i, j, MIN, MIN));
               if(j==22){
                   break;
               }
                list.add(buildNodeTime(i, j, MAX, MIN));
              
            }
        }
        return list;
    }
    /**
     * 创建时间节点
     * ReserveSettingUtils.buildNodeTime()
     * @Author YongYang
     * @Date 2016年10月8日
     * @since 1.0.0
     * @param week
     * @param h
     * @param m
     * @param s
     * @return
     */
    public static String buildNodeTime(int week,int h,int m,int s){
        StringBuilder sb = new StringBuilder();
        sb.append(week);
        sb.append(" ");
        sb.append(h);
        sb.append(" ");
        sb.append(m);
        sb.append(" ");
        sb.append(s);
        return sb.toString();
    }
    

}
