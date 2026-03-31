/**
 * 表单管理 Hook
 * 封装新增/编辑表单的打开、关闭、提交逻辑
 */
import { useState, useCallback } from 'react';

// Hook 选项接口
export interface UseFormOptions {
  onSubmitCreate?: (values: any) => Promise<void>;
  onSubmitEdit?: (id: string, values: any) => Promise<void>;
  onSuccess?: () => void; // 提交成功后回调（如刷新列表）
  createTitle?: string; // 新增模式默认标题
  editTitle?: string; // 编辑模式默认标题
}

// Hook 返回值接口
export interface UseFormReturn {
  formOpen: boolean;
  formMode: 'create' | 'edit';
  formTitle: string;
  editingId: string | null;
  initialValues: Record<string, any> | undefined;
  loading: boolean;
  // 方法
  openCreate: (title?: string, defaultValues?: Record<string, any>) => void;
  openEdit: (id: string, record: Record<string, any>, title?: string) => void;
  closeForm: () => void;
  handleSubmit: (values: Record<string, any>) => Promise<void>;
}

export function useForm(options: UseFormOptions = {}): UseFormReturn {
  const {
    onSubmitCreate,
    onSubmitEdit,
    onSuccess,
    createTitle = '新增',
    editTitle = '编辑',
  } = options;

  // 表单状态
  const [formOpen, setFormOpen] = useState(false);
  const [formMode, setFormMode] = useState<'create' | 'edit'>('create');
  const [formTitle, setFormTitle] = useState(createTitle);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [initialValues, setInitialValues] = useState<Record<string, any> | undefined>(undefined);
  const [loading, setLoading] = useState(false);

  // 打开新增表单
  const openCreate = useCallback((title?: string, defaultValues?: Record<string, any>) => {
    setFormMode('create');
    setFormTitle(title || createTitle);
    setEditingId(null);
    setInitialValues(defaultValues);
    setFormOpen(true);
  }, [createTitle]);

  // 打开编辑表单
  const openEdit = useCallback((id: string, record: Record<string, any>, title?: string) => {
    setFormMode('edit');
    setFormTitle(title || editTitle);
    setEditingId(id);
    setInitialValues(record);
    setFormOpen(true);
  }, [editTitle]);

  // 关闭表单
  const closeForm = useCallback(() => {
    setFormOpen(false);
    // 延迟清空数据，避免弹窗关闭动画期间显示空白
    setTimeout(() => {
      setInitialValues(undefined);
      setEditingId(null);
    }, 300);
  }, []);

  // 处理提交
  const handleSubmit = useCallback(async (values: Record<string, any>) => {
    setLoading(true);
    try {
      if (formMode === 'create' && onSubmitCreate) {
        await onSubmitCreate(values);
      } else if (formMode === 'edit' && onSubmitEdit && editingId) {
        await onSubmitEdit(editingId, values);
      }
      // 提交成功
      closeForm();
      onSuccess?.();
    } catch (error) {
      // 提交失败，错误已在具体提交函数中处理
      console.error('表单提交失败:', error);
      throw error; // 向上抛出，让调用方处理
    } finally {
      setLoading(false);
    }
  }, [formMode, editingId, onSubmitCreate, onSubmitEdit, onSuccess, closeForm]);

  return {
    formOpen,
    formMode,
    formTitle,
    editingId,
    initialValues,
    loading,
    openCreate,
    openEdit,
    closeForm,
    handleSubmit,
  };
}

export default useForm;
