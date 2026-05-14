package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoMajorGroup;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoMajorGroup.class, reverseConvertGenerate = false)
public class GaokaoMajorGroupBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "年份不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer year;

    @NotBlank(message = "科类不能为空", groups = {AddGroup.class, EditGroup.class})
    private String category;

    private String batch;

    @NotBlank(message = "院校代码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String universityCode;

    @NotBlank(message = "院校名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String universityName;

    @NotBlank(message = "专业组代码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorGroupCode;

    private String subjectRequirement;

    @NotBlank(message = "专业代码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorCode;

    @NotBlank(message = "专业名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorName;

    private Integer planCount;

    private String tuition;

    private Integer duration;

    private String remark;
}
