package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoMajorInfo;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoMajorInfo.class, reverseConvertGenerate = false)
public class GaokaoMajorInfoBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotBlank(message = "专业代码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorCode;

    @NotBlank(message = "专业名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorName;

    @NotBlank(message = "学科门类不能为空", groups = {AddGroup.class, EditGroup.class})
    private String category;

    @NotBlank(message = "专业类不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorClass;

    @NotBlank(message = "学位类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String degreeType;

    @NotNull(message = "学制不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer duration;

    private String description;
}
