package cn.strong.letao.work.task.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/7/17 16:34
 */
@Data
public class TaskAlignInfoParamDTO implements Serializable {

    private String alignInfoStrategy;

    private List<String> alignInfoFields;

    private Long taskId;

}
