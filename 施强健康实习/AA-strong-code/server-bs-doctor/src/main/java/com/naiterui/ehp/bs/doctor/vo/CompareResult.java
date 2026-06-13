package com.naiterui.ehp.bs.doctor.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompareResult {

    private Object data;

    private List<String> dataList;

}
