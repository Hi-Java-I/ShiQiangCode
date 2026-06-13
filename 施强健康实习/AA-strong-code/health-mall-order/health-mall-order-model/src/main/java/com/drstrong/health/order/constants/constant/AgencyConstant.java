package com.drstrong.health.order.constants.constant;

import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 互联网医院Contant
 * @createTime 2022/08/19 21:16
 */
public class AgencyConstant {

    /**
     * 桐庐与海南互联网医院Id
     */
    public static final Integer ALL_AGENCY = 0;
    /**
     * 海南互联网医院Id
     */
    public static final Integer HAINAN_AGENCY = 1;
    /**
     * 海南互联网医院名字
     */
    public static final String HAINAN_AGENCY_NAME = "海南施强互联网医院";

    /**
     * 桐庐互联网医院Id
     */
    public static final Integer TONGLU_AGENCY = 2;
    /**
     * 桐庐互联网医院名字
     */
    public static final String TONGLU_AGENCY_NAME = "杭州桐庐施强互联网医院";

    private static final List<Integer> ALL_AGENCY_ID = new ArrayList<>();
    static {
        ALL_AGENCY_ID.add(HAINAN_AGENCY);
        ALL_AGENCY_ID.add(TONGLU_AGENCY);
    }
    public static List<Integer> getAllAgencyId(){
       return Collections.unmodifiableList(ALL_AGENCY_ID);
    }
}
