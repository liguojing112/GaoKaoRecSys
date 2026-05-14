import request from '@/utils/request';
import { AxiosPromise } from 'axios';
import { FeaturedMajorVO, FeaturedMajorQuery, FeaturedMajorForm } from './types';

/**
 * 查询特色专业列表
 */
export function listFeatured(query: FeaturedMajorQuery): AxiosPromise<FeaturedMajorVO[]> {
  return request({
    url: '/gaokao/featured/list',
    method: 'get',
    params: query
  });
}

/**
 * 查询特色专业详细
 */
export function getFeatured(id: string | number): AxiosPromise<FeaturedMajorVO> {
  return request({
    url: '/gaokao/featured/' + id,
    method: 'get'
  });
}

/**
 * 新增特色专业
 */
export function addFeatured(data: FeaturedMajorForm) {
  return request({
    url: '/gaokao/featured',
    method: 'post',
    data: data
  });
}

/**
 * 修改特色专业
 */
export function updateFeatured(data: FeaturedMajorForm) {
  return request({
    url: '/gaokao/featured',
    method: 'put',
    data: data
  });
}

/**
 * 删除特色专业
 */
export function delFeatured(id: string | number | Array<string | number>) {
  return request({
    url: '/gaokao/featured/' + id,
    method: 'delete'
  });
}
