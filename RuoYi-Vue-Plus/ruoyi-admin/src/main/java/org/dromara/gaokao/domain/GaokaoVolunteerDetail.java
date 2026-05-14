package org.dromara.gaokao.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("gaokao_volunteer_detail")
public class GaokaoVolunteerDetail extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long planId;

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
