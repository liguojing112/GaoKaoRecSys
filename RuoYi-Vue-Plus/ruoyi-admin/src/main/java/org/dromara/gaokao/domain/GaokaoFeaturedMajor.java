package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 特色专业对象 gaokao_featured_major
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_featured_major")
public class GaokaoFeaturedMajor extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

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
     * 是否国家特色
     */
    @TableField("is_national_feature")
    private Boolean isNationalFeature;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
