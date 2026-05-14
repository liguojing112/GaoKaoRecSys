package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoFeaturedMajor;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoFeaturedMajor.class, reverseConvertGenerate = false)
public class GaokaoFeaturedMajorBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    private String universityCode;

    @NotBlank(message = "院校名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String universityName;

    private String majorCode;

    @NotBlank(message = "专业名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String majorName;

    private Boolean isNationalFeature;

    private String remark;
}
