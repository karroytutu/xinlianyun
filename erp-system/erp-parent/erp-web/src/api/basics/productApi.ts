import { get, post, put, patch, del } from '@/api/http';
import type { PageResult } from '@/types/api';
import type {
  Product,
  ProductQuery,
  CreateProductParams,
  UpdateProductParams,
  ProductCategory,
  CreateCategoryParams,
  UpdateCategoryParams,
  Sku,
  SkuQuery,
  CreateSkuParams,
  UpdateSkuParams,
} from '@/types/basics';

/** 分页查询商品列表 */
export const pageProducts = (params: ProductQuery) =>
  get<PageResult<Product>>('/basics/products', { params });

/** 获取商品详情 */
export const getProduct = (id: string | number) =>
  get<Product>(`/basics/products/${id}`);

/** 创建商品 */
export const createProduct = (data: CreateProductParams) =>
  post<Product>('/basics/products', data);

/** 更新商品 */
export const updateProduct = (id: string | number, data: UpdateProductParams) =>
  put<Product>(`/basics/products/${id}`, data);

/** 删除商品 */
export const deleteProduct = (id: string | number) =>
  del<void>(`/basics/products/${id}`);

/** 更新商品状态 */
export const updateProductStatus = (id: string | number, status: number) =>
  patch<void>(`/basics/products/${id}/status`, { status });

/** 获取商品分类树 */
export const getCategoryTree = () =>
  get<ProductCategory[]>('/basics/products/categories/tree');

/** 创建商品分类 */
export const createCategory = (data: CreateCategoryParams) =>
  post<ProductCategory>('/basics/products/categories', data);

/** 更新商品分类 */
export const updateCategory = (id: string | number, data: UpdateCategoryParams) =>
  put<ProductCategory>(`/basics/products/categories/${id}`, data);

/** 删除商品分类 */
export const deleteCategory = (id: string | number) =>
  del<void>(`/basics/products/categories/${id}`);

/** 分页查询SKU列表 */
export const pageSkus = (productId: string | number, params: SkuQuery) =>
  get<PageResult<Sku>>(`/basics/products/${productId}/skus`, { params });

/** 获取SKU详情 */
export const getSku = (id: string | number) =>
  get<Sku>(`/basics/skus/${id}`);

/** 创建SKU */
export const createSku = (data: CreateSkuParams) =>
  post<Sku>('/basics/skus', data);

/** 更新SKU */
export const updateSku = (id: string | number, data: UpdateSkuParams) =>
  put<Sku>(`/basics/skus/${id}`, data);

/** 删除SKU */
export const deleteSku = (id: string | number) =>
  del<void>(`/basics/skus/${id}`);
