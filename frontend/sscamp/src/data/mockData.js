// 模拟账号数据
export const mockAccounts = [
  {
    id: 1,
    title: "三角洲行动 - 高等级账号",
    level: "千员等级: 50级",
    manDeEr: "曼德尔砖数量: 25个",
    weapons: "稀有枪械皮肤: 黄金AK47, 钻石M4A1",
    price: 299,
    status: "待租出",
    image: "/images/account1.jpg",
    description: "高等级账号，装备齐全，适合高级玩家"
  },
  {
    id: 2,
    title: "三角洲行动 - 中级账号",
    level: "千员等级: 35级",
    manDeEr: "曼德尔砖数量: 15个", 
    weapons: "稀有枪械皮肤: 银色AK47",
    price: 199,
    status: "待租出",
    image: "/images/account2.jpg",
    description: "中级账号，性价比高，适合进阶玩家"
  },
  {
    id: 3,
    title: "三角洲行动 - 新手账号",
    level: "千员等级: 20级",
    manDeEr: "曼德尔砖数量: 8个",
    weapons: "稀有枪械皮肤: 普通M4A1",
    price: 99,
    status: "待租出",
    image: "/images/account3.jpg",
    description: "新手账号，价格实惠，适合入门玩家"
  },
  {
    id: 4,
    title: "三角洲行动 - 满级账号",
    level: "千员等级: 60级",
    manDeEr: "曼德尔砖数量: 50个",
    weapons: "稀有枪械皮肤: 黄金AK47, 钻石M4A1, 传奇狙击枪",
    price: 499,
    status: "已租出",
    image: "/images/account4.jpg",
    description: "满级账号，顶级装备，适合大神玩家"
  }
];

// 模拟用户信息
export const mockUsers = [
  {
    id: 1,
    username: "admin",
    password: "e10adc3949ba59abbe56e057f20f883e", // MD5加密后的123456
    phone: "13800138000",
    email: "admin@example.com"
  }
];