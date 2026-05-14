package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 用户偏好对象 gaokao_user_preference
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_user_preference")
public class GaokaoUserPreference extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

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
     * 偏好省份
     */
    @TableField("prefer_province")
    private String preferProvince;

    /**
     * 偏好高校
     */
    @TableField("prefer_university")
    private String preferUniversity;

    /**
     * 偏好专业
     */
    @TableField("prefer_major")
    private String preferMajor;

    /**
     * 偏好985
     */
    @TableField("prefer_985")
    private Boolean prefer985;

    /**
     * 偏好211
     */
    @TableField("prefer_211")
    private Boolean prefer211;

    /**
     * 偏好双一流
     */
    @TableField("prefer_double_first_class")
    private Boolean preferDoubleFirstClass;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
