export interface VolunteerPlanVO {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 用户ID
   */
  userId?: string | number;

  /**
   * 方案名称
   */
  planName?: string;

  /**
   * 批次
   */
  batch?: string;

  /**
   * 科类
   */
  category?: string;

  /**
   * 高考分数
   */
  score?: number;

  /**
   * 志愿数量
   */
  volunteerCount?: number;

  /**
   * 备注
   */
  remark?: string;

  /**
   * 创建时间
   */
  createTime?: string;
}

export interface VolunteerPlanQuery extends PageQuery {
  /**
   * 用户ID
   */
  userId?: string | number;

  /**
   * 方案名称
   */
  planName?: string;

  /**
   * 批次
   */
  batch?: string;
}

export interface VolunteerPlanForm {
  /**
   * 主键ID
   */
  id?: string | number;

  /**
   * 用户ID
   */
  userId?: string | number;

  /**
   * 方案名称
   */
  planName?: string;

  /**
   * 批次
   */
  batch?: string;

  /**
   * 科类
   */
  category?: string;

  /**
   * 高考分数
   */
  score?: number;

  /**
   * 备注
   */
  remark?: string;
}
