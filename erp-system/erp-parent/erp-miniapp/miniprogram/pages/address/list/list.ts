import { getAddresses, deleteAddress, setDefaultAddress } from '../../../api/customer';

/** 收货地址列表页面 */
Page({
  data: {
    /** 地址列表 */
    addressList: [] as IAddress[],
    /** 是否正在加载 */
    loading: true,
    /** 是否从订单页进入（选择模式） */
    selectMode: false,
    /** 选中的地址ID（选择模式下使用） */
    selectedId: '',
  },

  onLoad(options: Record<string, string>) {
    // 判断是否从订单确认页进入（选择模式）
    if (options.select === 'true' || options.select === '1') {
      this.setData({ selectMode: true });
      if (options.selectedId) {
        this.setData({ selectedId: options.selectedId });
      }
      wx.setNavigationBarTitle({ title: '选择收货地址' });
    }
  },

  onShow() {
    this.loadAddressList();
  },

  /**
   * 加载地址列表
   */
  async loadAddressList() {
    this.setData({ loading: true });
    try {
      const res = await getAddresses();
      this.setData({
        addressList: res.data || [],
        loading: false,
      });
    } catch (error) {
      console.error('获取地址列表失败', error);
      this.setData({ loading: false });
    }
  },

  /**
   * 新增地址
   */
  handleAddAddress() {
    wx.navigateTo({
      url: '/pages/address/edit',
    });
  },

  /**
   * 编辑地址
   */
  handleEdit(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/address/edit?id=${id}`,
    });
  },

  /**
   * 删除地址
   */
  handleDelete(e: WechatMiniprogram.TouchEvent) {
    const { id, isdefault } = e.currentTarget.dataset;
    
    // 默认地址不能删除
    if (isdefault) {
      wx.showToast({
        title: '默认地址不能删除',
        icon: 'none',
      });
      return;
    }

    wx.showModal({
      title: '确认删除',
      content: '确定要删除这个地址吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await deleteAddress(id);
            wx.showToast({ title: '删除成功', icon: 'success' });
            this.loadAddressList();
          } catch (error) {
            console.error('删除地址失败', error);
          }
        }
      },
    });
  },

  /**
   * 设为默认地址
   */
  async handleSetDefault(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    try {
      await setDefaultAddress(id);
      wx.showToast({ title: '设置成功', icon: 'success' });
      this.loadAddressList();
    } catch (error) {
      console.error('设置默认地址失败', error);
    }
  },

  /**
   * 选择地址（选择模式）
   */
  handleSelect(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    const { selectMode } = this.data;
    
    if (!selectMode) return;

    // 获取选中的地址信息
    const address = this.data.addressList.find((item) => item.id === id);
    if (!address) return;

    // 返回上一页并传递选中的地址
    const pages = getCurrentPages();
    const prevPage = pages[pages.length - 2];
    if (prevPage) {
      // 通过事件或全局变量传递数据
      const app = getApp<IAppOption>();
      if (app) {
        app.globalData.defaultAddress = address;
      }
      wx.navigateBack();
    }
  },

  /**
   * 使用微信地址
   */
  async handleChooseWechatAddress() {
    try {
      const res = await wx.chooseAddress({
        success: (addressRes) => {
          // 将微信地址转换为应用地址格式
          const wechatAddress: IAddress = {
            id: '',
            contactName: addressRes.userName,
            contactPhone: addressRes.telNumber,
            province: addressRes.provinceName,
            city: addressRes.cityName,
            district: addressRes.countyName,
            detailAddress: addressRes.detailInfo,
            isDefault: false,
          };
          
          // 跳转到编辑页，传递微信地址数据
          const params = encodeURIComponent(JSON.stringify(wechatAddress));
          wx.navigateTo({
            url: `/pages/address/edit?wechatAddress=${params}`,
          });
        },
      });
    } catch (error) {
      console.error('获取微信地址失败', error);
    }
  },

  /**
   * 获取完整地址
   */
  getFullAddress(address: IAddress): string {
    return `${address.province}${address.city}${address.district}${address.detailAddress}`;
  },
});
