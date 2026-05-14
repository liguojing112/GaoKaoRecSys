import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { MajorInfoVO, MajorInfoQuery, MajorInfoForm } from './types';

/**
 * 查询专业信息列表
 */
export function listMajor(query: MajorInfoQuery): AxiosPromise<MajorInfoVO[]> {
  return request({
    url: '/gaokao/major/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询专业信息详细
 */
export function getMajor(id: string | number): AxiosPromise<MajorInfoVO> {
  return request({
    url: '/gaokao/major/' + id,
    method: 'get'
  });
}

/**
 * 新增专业信息
 */
export function addMajor(data: MajorInfoForm) {
  return request({
    url: '/gaokao/major',
    method: 'post',
    data: data
  });
}

/**
 * 修改专业信息
 */
export function updateMajor(data: MajorInfoForm) {
  return request({
    url: '/gaokao/major',
    method: 'put',
    data: data
  });
}

/**
 * 删除专业信息
 */
export function delMajor(id: string | number | Array<string | number>) {
  return request({
    url: '/gaokao/major/' + id,
    method: 'delete'
  });
}
