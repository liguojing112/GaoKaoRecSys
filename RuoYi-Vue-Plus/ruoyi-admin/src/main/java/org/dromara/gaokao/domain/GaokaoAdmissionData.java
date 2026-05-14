package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 投档数据对象 gaokao_admission_data
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_admission_data")
public class GaokaoAdmissionData extends TenantEntity {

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
     * 批次
     */
    @TableField("batch")
    private String batch;

    /**
     * 科类
     */
    @TableField("category")
    private String category;

    /**
     * 院校代码
     */
    @TableField("university_code")
    private String universityCode;

    /**
     * 院校名称
     */
    @TableField("university_name")
    private String universityName;

    /**
     * 专业组代码
     */
    @TableField("major_group_code")
    private String majorGroupCode;

    /**
     * 专业代码
     */
    @TableField("major_code")
    private String majorCode;

    /**
     * 专业名称
     */
    @TableField("major_name")
    private String majorName;

    /**
     * 计划数
     */
    @TableField("plan_count")
    private Integer planCount;

    /**
     * 最低分
     */
    @TableField("min_score")
    private Integer minScore;

    /**
     * 最高分
     */
    @TableField("max_score")
    private Integer maxScore;

    /**
     * 平均分
     */
    @TableField("avg_score")
    private BigDecimal avgScore;

    /**
     * 最低排名
     */
    @TableField("min_ranking")
    private Integer minRanking;

    /**
     * 最高排名
     */
    @TableField("max_ranking")
    private Integer maxRanking;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
