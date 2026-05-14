package org.dromara.gaokao.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 热门高校VO
 */
@Data
public class HotUniversityVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 高校代码
     */
    private String universityCode;

    /**
     * 高校名称
     */
    private String universityName;

    /**
     * 层次（本科/专科）
     */
    private String level;

    /**
     * 类型（公办/民办）
     */
    private String type;

    /**
     * 最低分
     */
    private Integer minScore;
}
