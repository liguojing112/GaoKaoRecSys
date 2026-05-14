package org.dromara.gaokao.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.idev.excel.annotation.format.DateTimeFormat;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.gaokao.domain.GaokaoScoreDistribution;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GaokaoScoreDistribution.class)
public class GaokaoScoreDistributionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "主键")
    private Long id;

    @ExcelProperty(value = "年份")
    private Integer year;

    @ExcelProperty(value = "科类")
    private String category;

    @ExcelProperty(value = "分数")
    private Integer score;

    @ExcelProperty(value = "本科本段人数")
    private Integer bachelorCount;

    @ExcelProperty(value = "本科累计人数")
    private Integer bachelorCumulative;

    @ExcelProperty(value = "专科本段人数")
    private Integer collegeCount;

    @ExcelProperty(value = "专科累计人数")
    private Integer collegeCumulative;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "更新时间")
    private Date updateTime;
}
