package org.dromara.gaokao.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.mybatis.core.domain.BaseEntity;
import org.dromara.gaokao.domain.GaokaoVolunteerDetail;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = GaokaoVolunteerDetail.class, reverseConvertGenerate = false)
public class GaokaoVolunteerDetailBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "方案ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long planId;

    @NotNull(message = "志愿顺序不能为空", groups = {AddGroup.class, EditGroup.class})
    private Integer volunteerOrder;

    private String strategyType;

    private String universityCode;

    private String universityName;

    private String majorGroupCode;

    private String majorName;

    private Integer lastYearScore;

    private Integer lastYearRank;

    private BigDecimal admissionProbability;

    private String remark;
}
