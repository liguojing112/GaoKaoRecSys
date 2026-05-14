import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { VolunteerPlanVO, VolunteerPlanQuery, VolunteerPlanForm } from './types';

export interface UserQuery {
  pageNum?: number;
  pageSize?: number;
  userName?: string;
  phonenumber?: string;
  status?: string;
}

export interface UserVO {
  userId: number;
  userName: string;
  nickName: string;
  phonenumber: string;
  status: string;
  deptId: number;
  deptName: string;
}

/**
 * 查询志愿方案列表
 */
export function listPlan(query: VolunteerPlanQuery): AxiosPromise<VolunteerPlanVO[]> {
  return request({
    url: '/gaokao/plan/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询系统用户列表
 */
export function listUser(query: UserQuery): AxiosPromise<UserVO[]> {
  return request({
    url: '/gaokao/plan/user/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询志愿方案详细
 */
export function getPlan(id: string | number): AxiosPromise<VolunteerPlanVO> {
  return request({
    url: '/gaokao/plan/' + id,
    method: 'get'
  });
}

/**
 * 新增志愿方案
 */
export function addPlan(data: VolunteerPlanForm) {
  return request({
    url: '/gaokao/plan',
    method: 'post',
    data: data
  });
}

/**
 * 修改志愿方案
 */
export function updatePlan(data: VolunteerPlanForm) {
  return request({
    url: '/gaokao/plan',
    method: 'put',
    data: data
  });
}

/**
 * 删除志愿方案
 */
export function delPlan(id: string | number | Array<string | number>) {
  return request({
    url: '/gaokao/plan/' + id,
    method: 'delete'
  });
}
