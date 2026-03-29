import { useSelector } from 'react-redux';
import {
  Row,
  Col,
  Card,
  Statistic,
  Typography,
  Space,
  Tag,
  Timeline,
  List,
  Avatar,
} from 'antd';
import {
  ShoppingCartOutlined,
  UserOutlined,
  DollarOutlined,
  InboxOutlined,
  ArrowUpOutlined,
  ArrowDownOutlined,
  ClockCircleOutlined,
  CheckCircleOutlined,
  SyncOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons';
import type { RootState } from '@/store';

const { Title, Text } = Typography;

/**
 * 首页仪表板
 * 展示系统概览数据和快捷入口
 */
const Dashboard: React.FC = () => {
  const { userInfo } = useSelector((state: RootState) => state.auth);

  // 统计数据
  const statistics = [
    {
      title: '今日订单',
      value: 128,
      prefix: <ShoppingCartOutlined />,
      suffix: <Tag color="success"><ArrowUpOutlined /> 12%</Tag>,
      color: '#1890ff',
    },
    {
      title: '今日销售额',
      value: 56800,
      prefix: <DollarOutlined />,
      suffix: <Tag color="success"><ArrowUpOutlined /> 8%</Tag>,
      color: '#52c41a',
      formatter: (value: number | string) => `¥${Number(value).toLocaleString()}`,
    },
    {
      title: '新增客户',
      value: 15,
      prefix: <UserOutlined />,
      suffix: <Tag color="error"><ArrowDownOutlined /> 3%</Tag>,
      color: '#722ed1',
    },
    {
      title: '库存预警',
      value: 8,
      prefix: <InboxOutlined />,
      suffix: <Tag color="warning">需处理</Tag>,
      color: '#fa8c16',
    },
  ];

  // 待办事项
  const todos = [
    { title: '待审核订单', count: 12, color: 'blue' },
    { title: '待发货订单', count: 8, color: 'orange' },
    { title: '退货申请', count: 3, color: 'red' },
    { title: '库存预警', count: 5, color: 'volcano' },
  ];

  // 最近活动
  const activities = [
    { title: '订单 #2024033001 已创建', time: '10分钟前', icon: <ClockCircleOutlined />, color: 'blue' },
    { title: '订单 #2024032988 已发货', time: '30分钟前', icon: <CheckCircleOutlined />, color: 'green' },
    { title: '客户 张三 注册成功', time: '1小时前', icon: <UserOutlined />, color: 'cyan' },
    { title: '库存同步完成', time: '2小时前', icon: <SyncOutlined />, color: 'purple' },
    { title: '商品 "可口可乐500ml" 库存不足', time: '3小时前', icon: <ExclamationCircleOutlined />, color: 'red' },
  ];

  // 快捷入口
  const quickLinks = [
    { title: '销售订单', path: '/order/sales', color: '#1890ff' },
    { title: '采购订单', path: '/order/purchase', color: '#52c41a' },
    { title: '客户管理', path: '/crm/customers', color: '#722ed1' },
    { title: '商品管理', path: '/basics/products', color: '#fa8c16' },
    { title: '库存查询', path: '/wms/inventory', color: '#13c2c2' },
    { title: '财务报表', path: '/finance/receivable', color: '#eb2f96' },
  ];

  return (
    <div>
      {/* 欢迎语 */}
      <div style={{ marginBottom: 24 }}>
        <Title level={4}>
          欢迎回来，{userInfo?.realName || userInfo?.username || '管理员'}！
        </Title>
        <Text type="secondary">
          今天是 {new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })}
        </Text>
      </div>

      {/* 统计卡片 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        {statistics.map((stat, index) => (
          <Col xs={24} sm={12} lg={6} key={index}>
            <Card hoverable>
              <Statistic
                title={stat.title}
                value={stat.value}
                prefix={
                  <Avatar
                    style={{ backgroundColor: stat.color, marginRight: 8 }}
                    icon={stat.prefix}
                    size="small"
                  />
                }
                suffix={stat.suffix}
                formatter={stat.formatter}
              />
            </Card>
          </Col>
        ))}
      </Row>

      {/* 待办事项和快捷入口 */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} lg={12}>
          <Card title="待办事项" extra={<a href="#">查看全部</a>}>
            <Row gutter={[16, 16]}>
              {todos.map((todo, index) => (
                <Col span={12} key={index}>
                  <Card
                    size="small"
                    hoverable
                    style={{ textAlign: 'center' }}
                  >
                    <Statistic
                      value={todo.count}
                      valueStyle={{ color: todo.color, fontSize: 32, fontWeight: 'bold' }}
                    />
                    <Text type="secondary">{todo.title}</Text>
                  </Card>
                </Col>
              ))}
            </Row>
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="快捷入口">
            <Row gutter={[16, 16]}>
              {quickLinks.map((link, index) => (
                <Col span={8} key={index}>
                  <Card
                    size="small"
                    hoverable
                    style={{
                      textAlign: 'center',
                      borderTop: `3px solid ${link.color}`,
                    }}
                    onClick={() => window.location.href = link.path}
                  >
                    <Text strong style={{ color: link.color }}>
                      {link.title}
                    </Text>
                  </Card>
                </Col>
              ))}
            </Row>
          </Card>
        </Col>
      </Row>

      {/* 最近活动和系统公告 */}
      <Row gutter={[16, 16]}>
        <Col xs={24} lg={12}>
          <Card title="最近活动">
            <Timeline
              items={activities.map((activity, index) => ({
                key: index,
                dot: (
                  <Avatar
                    style={{ backgroundColor: activity.color }}
                    icon={activity.icon}
                    size="small"
                  />
                ),
                children: (
                  <Space direction="vertical" size={0}>
                    <Text>{activity.title}</Text>
                    <Text type="secondary" style={{ fontSize: 12 }}>
                      {activity.time}
                    </Text>
                  </Space>
                ),
              }))}
            />
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="系统公告">
            <List
              itemLayout="horizontal"
              dataSource={[
                {
                  title: '系统升级通知',
                  description: '系统将于本周六凌晨2:00-4:00进行升级维护',
                  date: '2026-03-29',
                },
                {
                  title: '新功能上线',
                  description: '订单批量导入功能已上线，欢迎使用',
                  date: '2026-03-28',
                },
                {
                  title: '库存管理优化',
                  description: '库存预警功能已优化，请及时关注库存状态',
                  date: '2026-03-27',
                },
              ]}
              renderItem={(item) => (
                <List.Item>
                  <List.Item.Meta
                    title={item.title}
                    description={item.description}
                  />
                  <Text type="secondary" style={{ fontSize: 12 }}>
                    {item.date}
                  </Text>
                </List.Item>
              )}
            />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default Dashboard;
