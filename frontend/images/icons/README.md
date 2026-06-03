# 底部导航栏图标说明

微信小程序的 tabBar 需要使用 PNG 格式的图标。请按照以下方式获取图标：

## 方法一：使用在线图标库（推荐）

### 1. Iconfont (阿里巴巴矢量图标库)
- 网址：https://www.iconfont.cn/
- 搜索关键词：
  - 推荐：`home`, `recommend`, `star`
  - 发现：`compass`, `discover`, `search`
  - 书架：`book`, `bookshelf`, `library`

### 2. Flaticon
- 网址：https://www.flaticon.com/

### 3. IconPark
- 网址：https://iconpark.oceanengine.com/

## 图标要求
- 尺寸：81px × 81px（建议）
- 格式：PNG
- 需要两个版本：
  - 默认状态：灰色 (#999999)
  - 选中状态：金色 (#ffc107)

## 文件命名
```
images/icons/
├── recommend-default.png    # 推荐 - 默认
├── recommend-active.png     # 推荐 - 选中
├── discover-default.png     # 发现 - 默认
├── discover-active.png      # 发现 - 选中
├── bookshelf-default.png    # 书架 - 默认
└── bookshelf-active.png     # 书架 - 选中
```

## 临时解决方案
在获取到真实图标之前，可以临时注释掉 app.json 中的 iconPath 和 selectedIconPath 配置，只保留文字显示。
