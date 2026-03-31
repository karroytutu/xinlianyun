import { get, post, put, del } from '../utils/request';

// 注意: IAddress 类型在 typings/index.d.ts 中定义

/** 新增/编辑地址参数 */
interface AddressParams {
  contactName: string;
  contactPhone: string;
  province: string;
  city: string;
  district: string;
  detailAddress: string;
  isDefault?: boolean;
}

/** 获取客户资料 */
export function getCustomerProfile() {
  return get<ICustomerInfo>('/customer/profile');
}

/** 获取收货地址列表 */
export function getAddresses() {
  return get<IAddress[]>('/customer/addresses');
}

/** 获取收货地址详情 */
export function getAddressDetail(addressId: number | string) {
  return get<IAddress>(`/customer/addresses/${addressId}`);
}

/** 新增收货地址 */
export function addAddress(params: AddressParams) {
  return post<IAddress>('/customer/addresses', params);
}

/** 修改收货地址 */
export function updateAddress(addressId: number | string, params: AddressParams) {
  return put<IAddress>(`/customer/addresses/${addressId}`, params);
}

/** 删除收货地址 */
export function deleteAddress(addressId: number | string) {
  return del(`/customer/addresses/${addressId}`);
}

/** 设置默认地址 */
export function setDefaultAddress(addressId: number | string) {
  return put(`/customer/addresses/${addressId}/default`, {});
}
