package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_major_group")
public class GaokaoMajorGroup extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    @TableField("year")
    private Integer year;

    @TableField("category")
    private String category;

    @TableField("batch")
    private String batch;

    @TableField("university_code")
    private String universityCode;

    @TableField("university_name")
    private String universityName;

    @TableField("major_group_code")
    private String majorGroupCode;

    @TableField("subject_requirement")
    private String subjectRequirement;

    @TableField("major_code")
    private String majorCode;

    @TableField("major_name")
    private String majorName;

    @TableField("plan_count")
    private Integer planCount;

    @TableField("tuition")
    private String tuition;

    @TableField("duration")
    private Integer duration;

    @TableField("remark")
    private String remark;
}
