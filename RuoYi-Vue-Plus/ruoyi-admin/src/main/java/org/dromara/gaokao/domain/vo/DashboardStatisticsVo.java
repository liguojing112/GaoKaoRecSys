package org.dromara.gaokao.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 仪表盘统计数据VO
 */
@Data
public class DashboardStatisticsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 高校数量
     */
    private Long universityCount;

    /**
     * 专业数量
     */
    private Long majorCount;

    /**
     * 投档数据数量
     */
    private Long admissionCount;

    /**
     * 用户数量
     */
    private Long userCount;
}
