import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { VolunteerDetailVO, VolunteerDetailQuery, VolunteerDetailForm } from './types';

/**
 * 查询志愿详情列表
 */
export function listDetail(query: VolunteerDetailQuery): AxiosPromise<VolunteerDetailVO[]> {
  return request({
    url: '/gaokao/detail/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询志愿详情详细
 */
export function getDetail(id: string | number): AxiosPromise<VolunteerDetailVO> {
  return request({
    url: '/gaokao/detail/' + id,
    method: 'get'
  });
}

/**
 * 新增志愿详情
 */
export function addDetail(data: VolunteerDetailForm) {
  return request({
    url: '/gaokao/detail',
    method: 'post',
    data: data
  });
}

/**
 * 修改志愿详情
 */
export function updateDetail(data: VolunteerDetailForm) {
  return request({
    url: '/gaokao/detail',
    method: 'put',
    data: data
  });
}

/**
 * 删除志愿详情
 */
export function delDetail(id: string | number | Array<string | number>) {
  return request({
    url: '/gaokao/detail/' + id,
    method: 'delete'
  });
}
