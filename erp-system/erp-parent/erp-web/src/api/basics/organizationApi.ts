import { get, post, put, del } from '@/api/http';
import type {
  Organization,
  CreateOrganizationParams,
  UpdateOrganizationParams,
} from '@/types/basics';

/** 获取组织架构树 */
export const getOrganizationTree = () =>
  get<Organization[]>('/basics/organizations/tree');

/** 获取组织详情 */
export const getOrganization = (id: string | number) =>
  get<Organization>(`/basics/organizations/${id}`);

/** 创建组织 */
export const createOrganization = (data: CreateOrganizationParams) =>
  post<Organization>('/basics/organizations', data);

/** 更新组织 */
export const updateOrganization = (id: string | number, data: UpdateOrganizationParams) =>
  put<Organization>(`/basics/organizations/${id}`, data);

/** 删除组织 */
export const deleteOrganization = (id: string | number) =>
  del<void>(`/basics/organizations/${id}`);
