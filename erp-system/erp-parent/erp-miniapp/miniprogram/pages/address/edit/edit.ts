import { getAddressDetail, addAddress, updateAddress } from '../../../api/customer';

/** 收货地址编辑页面 */
Page({
  data: {
    /** 地址ID（编辑模式） */
    addressId: '',
    /** 是否是编辑模式 */
    isEdit: false,
    /** 表单数据 */
    formData: {
      contactName: '',
      contactPhone: '',
      province: '',
      city: '',
      district: '',
      detailAddress: '',
      isDefault: false,
    },
    /** 省市区显示文本 */
    areaText: '',
    /** 地区选择器显示状态 */
    showAreaPicker: false,
    /** 省市区数据加载中 */
    areaLoading: false,
    /** 是否正在提交 */
    submitting: false,
    /** 错误信息 */
    errors: {
      contactName: '',
      contactPhone: '',
      area: '',
      detailAddress: '',
    },
  },

  onLoad(options: Record<string, string>) {
    // 判断是编辑模式还是新增模式
    if (options.id) {
      this.setData({ addressId: options.id, isEdit: true });
      this.loadAddressDetail(options.id);
    } else if (options.wechatAddress) {
      // 从微信导入的地址
      try {
        const wechatAddress = JSON.parse(decodeURIComponent(options.wechatAddress)) as IAddress;
        this.setData({
          formData: {
            contactName: wechatAddress.contactName,
            contactPhone: wechatAddress.contactPhone,
            province: wechatAddress.province,
            city: wechatAddress.city,
            district: wechatAddress.district,
            detailAddress: wechatAddress.detailAddress,
            isDefault: false,
          },
          areaText: `${wechatAddress.province} ${wechatAddress.city} ${wechatAddress.district}`,
        });
      } catch (e) {
        console.error('解析微信地址失败', e);
      }
    }

    // 设置导航栏标题
    wx.setNavigationBarTitle({
      title: this.data.isEdit ? '编辑地址' : '新增地址',
    });
  },

  /**
   * 加载地址详情
   */
  async loadAddressDetail(addressId: string) {
    try {
      const res = await getAddressDetail(addressId);
      const address = res.data;
      this.setData({
        formData: {
          contactName: address.contactName,
          contactPhone: address.contactPhone,
          province: address.province,
          city: address.city,
          district: address.district,
          detailAddress: address.detailAddress,
          isDefault: address.isDefault,
        },
        areaText: `${address.province} ${address.city} ${address.district}`,
      });
    } catch (error) {
      console.error('获取地址详情失败', error);
      wx.showToast({ title: '获取地址失败', icon: 'none' });
    }
  },

  /**
   * 输入联系人姓名
   */
  onNameChange(e: WechatMiniprogram.Input) {
    this.setData({
      'formData.contactName': e.detail,
    });
    this.clearError('contactName');
  },

  /**
   * 输入联系电话
   */
  onPhoneChange(e: WechatMiniprogram.Input) {
    this.setData({
      'formData.contactPhone': e.detail,
    });
    this.clearError('contactPhone');
  },

  /**
   * 输入详细地址
   */
  onDetailChange(e: WechatMiniprogram.Input) {
    this.setData({
      'formData.detailAddress': e.detail,
    });
    this.clearError('detailAddress');
  },

  /**
   * 切换默认地址
   */
  onDefaultChange(e: WechatMiniprogram.SwitchChange) {
    this.setData({
      'formData.isDefault': e.detail,
    });
  },

  /**
   * 显示地区选择器
   */
  showAreaSelector() {
    // 使用微信地址选择API
    wx.chooseLocation({
      success: (res) => {
        // 解析地址信息
        const { province, city, district, name, address } = this.parseAddress(res);
        this.setData({
          'formData.province': province,
          'formData.city': city,
          'formData.district': district,
          'formData.detailAddress': address || name || '',
          areaText: `${province} ${city} ${district}`,
        });
        this.clearError('area');
      },
      fail: (err) => {
        console.log('选择位置取消或失败', err);
      },
    });
  },

  /**
   * 解析地址（简化版，实际项目需要更完善的解析逻辑）
   */
  parseAddress(res: WechatMiniprogram.ChooseLocationSuccessCallbackResult) {
    // 从返回的地址信息中解析省市区
    // 注意：这里需要根据实际情况处理，微信chooseLocation返回的是完整地址
    return {
      province: '',
      city: '',
      district: '',
      name: res.name,
      address: res.address,
    };
  },

  /**
   * 使用微信收货地址
   */
  async chooseWechatAddress() {
    try {
      const res = await wx.chooseAddress();
      this.setData({
        'formData.contactName': res.userName,
        'formData.contactPhone': res.telNumber,
        'formData.province': res.provinceName,
        'formData.city': res.cityName,
        'formData.district': res.countyName,
        'formData.detailAddress': res.detailInfo,
        areaText: `${res.provinceName} ${res.cityName} ${res.countyName}`,
      });
      this.clearError('contactName');
      this.clearError('contactPhone');
      this.clearError('area');
    } catch (e) {
      console.log('选择微信地址取消或失败', e);
    }
  },

  /**
   * 显示地区选择弹窗（使用Vant Area组件）
   */
  showAreaPicker() {
    this.setData({ showAreaPicker: true });
  },

  /**
   * 关闭地区选择弹窗
   */
  closeAreaPicker() {
    this.setData({ showAreaPicker: false });
  },

  /**
   * 地区选择确认
   */
  onAreaConfirm(e: WechatMiniprogram.TouchEvent) {
    const { values } = e.detail;
    if (values && values.length === 3) {
      this.setData({
        'formData.province': values[0].name,
        'formData.city': values[1].name,
        'formData.district': values[2].name,
        areaText: `${values[0].name} ${values[1].name} ${values[2].name}`,
        showAreaPicker: false,
      });
      this.clearError('area');
    }
  },

  /**
   * 清除错误提示
   */
  clearError(field: string) {
    this.setData({
      [`errors.${field}`]: '',
    });
  },

  /**
   * 表单校验
   */
  validateForm(): boolean {
    const { formData } = this.data;
    const errors: Record<string, string> = {};
    let isValid = true;

    // 校验联系人
    if (!formData.contactName.trim()) {
      errors.contactName = '请输入联系人姓名';
      isValid = false;
    }

    // 校验手机号
    if (!formData.contactPhone.trim()) {
      errors.contactPhone = '请输入联系电话';
      isValid = false;
    } else if (!/^1[3-9]\d{9}$/.test(formData.contactPhone)) {
      errors.contactPhone = '请输入正确的手机号';
      isValid = false;
    }

    // 校验地区
    if (!formData.province || !formData.city || !formData.district) {
      errors.area = '请选择所在地区';
      isValid = false;
    }

    // 校验详细地址
    if (!formData.detailAddress.trim()) {
      errors.detailAddress = '请输入详细地址';
      isValid = false;
    }

    this.setData({ errors });
    return isValid;
  },

  /**
   * 提交表单
   */
  async handleSubmit() {
    if (this.data.submitting) return;

    if (!this.validateForm()) {
      return;
    }

    this.setData({ submitting: true });

    try {
      const { formData, addressId, isEdit } = this.data;
      const params = {
        contactName: formData.contactName,
        contactPhone: formData.contactPhone,
        province: formData.province,
        city: formData.city,
        district: formData.district,
        detailAddress: formData.detailAddress,
        isDefault: formData.isDefault,
      };

      if (isEdit) {
        await updateAddress(addressId, params);
        wx.showToast({ title: '修改成功', icon: 'success' });
      } else {
        await addAddress(params);
        wx.showToast({ title: '添加成功', icon: 'success' });
      }

      // 返回上一页
      setTimeout(() => {
        wx.navigateBack();
      }, 500);
    } catch (error) {
      console.error('保存地址失败', error);
    } finally {
      this.setData({ submitting: false });
    }
  },
});
