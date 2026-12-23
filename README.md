# 本地生活小程序 · 同城商家目录与到店预约

周末想修车，哪家店还有空位？顾客可以按街区和服务类型筛选商家，查看未来三天的可约时段，再预约或取消。这个示例适合验证社区便民服务、门店预约和同城商家目录的交互。

**操作流程**　找店 → 选日期 → 预约时段 → 切换顾客查看占用 → 原顾客取消

[本地运行](#本地运行) · [实现细节](docs/design.md) · [GitHub](https://github.com/XJingWei/uniapp-local-services) · [Gitee](https://gitee.com/hjw_Blog/uniapp-local-services) · [English](README.en.md)

## 友猫社区体验与交流

[产品官网](https://www.chongyou.info/) · [手机 H5](https://m.youmao.pro/) · [App 下载](https://app.youmao.pro/) · [Web 入口](https://www.youmao.pro/) · [功能文档](https://www.yuque.com/ecvnlg/bi6m7t)

<table>
  <thead>
    <tr>
      <th>App 体验（Android / iOS）</th>
      <th>手机 H5 体验</th>
      <th>微信小程序体验</th>
      <th>微信交流</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><a href="https://app.youmao.pro/"><img src="./docs/product/app-qr.png" alt="友猫 App 下载与体验二维码" width="126"></a></td>
      <td align="center"><a href="https://m.youmao.pro/"><img src="./docs/product/h5-qr.png" alt="友猫 H5 体验二维码" width="126"></a></td>
      <td align="center"><img src="./docs/product/mini-qr.jpg" alt="友猫微信小程序体验码" width="126"></td>
      <td align="center"><img src="./docs/product/wechat.png" alt="友猫微信联系二维码" width="144"></td>
    </tr>
  </tbody>
</table>

在友猫广场查看图文动态和话题，再从用户主页进入消息页，体验本地信息从发现到沟通的过程。到店预约请按下文在本地运行。 H5 如提示登录，请按页面指引操作。

友猫完整产品采用 uni-app 前端和 Java Spring Boot 微服务架构。上方入口及产品图用于体验完整社区。本仓库是独立的单服务示例，使用虚构数据，不连接线上业务系统。

![友猫社区真实首页与内容发现入口](./docs/product/youmao-preview.webp)

## 本地运行

需要 JDK 17、Maven 和 Node.js 22 或更高版本。先在项目根目录启动 Spring Boot 服务。

```bash
git clone https://github.com/XJingWei/uniapp-local-services.git
cd uniapp-local-services
mvn spring-boot:run
```

另开一个终端，进入同一项目目录启动 uni-app 前端。

```bash
npm ci
npm run dev:h5
```

打开 [本地 H5](http://127.0.0.1:4187/)。服务端监听 `127.0.0.1:8097`，H2 数据保存在 `data/`。

## 操作验证

1. 选择「河西」和「维修」，在青石单车铺的明天一栏预约 10:00。
2. 点「切换顾客」。小余能看到 10:00 已占用，看不到原顾客的名字。
3. 切到后天，同一家店的 10:00 仍可预约。回到明天，切回小林，点已约时段即可取消。
4. 打开第二个浏览器标签页，保留同一份空档列表。一个窗口先预约，另一个窗口再提交，会收到冲突提示。

## 接口与实现

| 接口 | 用途 |
| --- | --- |
| GET /api/shops | 以 guest 指定演示用户，按 district、service、q 和 offset 查询日期与空档 |
| POST /api/bookings | 提交 shop、day、hour 和 guest，成功返回 201，时段冲突返回 409 |
| POST /api/bookings/cancel | 取消符合商家、日期、时段和当前顾客的预约 |

**[两位顾客同时预约，怎样避免同一时段被占两次？](docs/design.md)**

[uni-app 页面](src/pages/index.vue) · [Java 接口](src/main/java/dev/samples/local/BookingApi.java) · [数据表](src/main/resources/schema.sql) · [自动化测试](src/test/java/dev/samples/local/BookingApiTest.java)

示例包含四家虚构门店，每店每天三个单人时段。没有真实商家入驻、地图定位、付款或短信通知。

## 测试与构建

```bash
mvn verify
npm run build:h5
npm run build:mp-weixin
```

H5 产物位于 `dist/build/h5`。将 `dist/build/mp-weixin` 导入微信开发者工具并配置自己的 AppID。真机联调需要在构建前设置 `VITE_API` 为自己的 HTTPS 地址（包含 `/api`），并配置合法域名。当前为本机开发示例，正式部署前需要接入登录、服务端权限校验与跨域配置。

示例源码采用 [MIT 许可](LICENSE)。产品图、名称和二维码保留相关权利。

## 友猫 V2 完整产品界面

两张长图直接展示首页、动态广场、圈子、个人中心、即时通讯与运营模块。

![友猫社区 V2 产品界面长图一，包括首页、动态广场、话题与圈子](./docs/product/youmao-v2-1.webp)

![友猫社区 V2 产品界面长图二，包括个人中心、消息、即时通讯和运营模块](./docs/product/youmao-v2-2.webp)
