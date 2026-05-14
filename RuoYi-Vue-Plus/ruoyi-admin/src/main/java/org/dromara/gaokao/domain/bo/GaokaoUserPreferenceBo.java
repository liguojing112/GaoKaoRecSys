package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoUserPreference;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoUserPreference.class, reverseConvertGenerate = false)
public class GaokaoUserPreferenceBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "用户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long userId;

    private String category;

    private Integer score;

    private String preferProvince;

    private String preferUniversity;

    private String preferMajor;

    private Boolean prefer985;

    private Boolean prefer211;

    private Boolean preferDoubleFirstClass;

    private String remark;
}
