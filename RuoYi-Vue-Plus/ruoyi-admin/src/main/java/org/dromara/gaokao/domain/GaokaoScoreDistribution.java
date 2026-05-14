package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 一分一段表对象 gaokao_score_distribution
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_score_distribution")
public class GaokaoScoreDistribution extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 年份
     */
    @TableField("year")
    private Integer year;

    /**
     * 科类
     */
    @TableField("category")
    private String category;

    /**
     * 分数
     */
    @TableField("score")
    private Integer score;

    /**
     * 本科人数
     */
    @TableField("bachelor_count")
    private Integer bachelorCount;

    /**
     * 本科累计人数
     */
    @TableField("bachelor_cumulative")
    private Integer bachelorCumulative;

    /**
     * 专科人数
     */
    @TableField("college_count")
    private Integer collegeCount;

    /**
     * 专科累计人数
     */
    @TableField("college_cumulative")
    private Integer collegeCumulative;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
