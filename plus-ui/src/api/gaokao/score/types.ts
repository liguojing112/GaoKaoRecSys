export interface ScoreDistributionVO {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 年份
   */
  year?: number;

  /**
   * 科类（历史/物理）
   */
  category?: string;

  /**
   * 分数
   */
  score?: number;

  /**
   * 本科人数
   */
  bachelorCount?: number;

  /**
   * 本科累计人数
   */
  bachelorCumulative?: number;

  /**
   * 专科人数
   */
  collegeCount?: number;

  /**
   * 专科累计人数
   */
  collegeCumulative?: number;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 创建时间
   */
  createTime?: string;
}

export interface ScoreDistributionQuery extends PageQuery {
  /**
   * 年份
   */
  year?: number;

  /**
   * 科类
   */
  category?: string;

  /**
   * 分数
   */
  score?: number;
}

export interface ScoreDistributionForm {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 年份
   */
  year?: number;

  /**
   * 科类
   */
  category?: string;

  /**
   * 分数
   */
  score?: number;

  /**
   * 本科人数
   */
  bachelorCount?: number;

  /**
   * 本科累计人数
   */
  bachelorCumulative?: number;

  /**
   * 专科人数
   */
  collegeCount?: number;

  /**
   * 专科累计人数
   */
  collegeCumulative?: number;

  /**
   * 备注
   */
  remark?: string;
}
