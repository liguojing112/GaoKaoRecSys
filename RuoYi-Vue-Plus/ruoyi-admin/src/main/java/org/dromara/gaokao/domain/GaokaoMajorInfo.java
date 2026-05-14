package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 专业信息对象 gaokao_major_info
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_major_info")
public class GaokaoMajorInfo extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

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
     * 门类
     */
    @TableField("category")
    private String category;

    /**
     * 专业类
     */
    @TableField("major_class")
    private String majorClass;

    /**
     * 学制
     */
    @TableField("duration")
    private Integer duration;

    /**
     * 授予学位
     */
    @TableField("degree_type")
    private String degreeType;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
