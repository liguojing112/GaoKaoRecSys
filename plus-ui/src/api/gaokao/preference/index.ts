import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { UserPreferenceVO, UserPreferenceQuery, UserPreferenceForm } from './types';

/**
 * 查询用户偏好列表
 */
export function listPreference(query: UserPreferenceQuery): AxiosPromise<UserPreferenceVO[]> {
  return request({
    url: '/gaokao/preference/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询用户偏好详细
 */
export function getPreference(id: string | number): AxiosPromise<UserPreferenceVO> {
  return request({
    url: '/gaokao/preference/' + id,
    method: 'get'
  });
}

/**
 * 新增用户偏好
 */
export function addPreference(data: UserPreferenceForm) {
  return request({
    url: '/gaokao/preference',
    method: 'post',
    data: data
  });
}

/**
 * 修改用户偏好
 */
export function updatePreference(data: UserPreferenceForm) {
  return request({
    url: '/gaokao/preference',
    method: 'put',
    data: data
  });
}

/**
 * 删除用户偏好
 */
export function delPreference(id: string | number | Array<string | number>) {
  return request({
    url: '/gaokao/preference/' + id,
    method: 'delete'
  });
}
