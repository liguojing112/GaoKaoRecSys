package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoVolunteerPlan;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoVolunteerPlan.class, reverseConvertGenerate = false)
public class GaokaoVolunteerPlanBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "用户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    @NotBlank(message = "方案名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String planName;

    private String batch;

    private String category;

    private Integer score;

    private Integer volunteerCount;

    private String remark;
}
