# 无人超市管理系统 — Java Swing GUI 改造实施 Prompt

> **用途**：将本文件作为完整 Prompt 交给开发者或 AI Agent，按阶段将控制台版商超管理系统改造为 Java Swing 图形界面版。  
> **技术方案**：A 方案 — Java Swing（JDK 内置，零额外依赖）  
> **项目路径**：`0#Java基础项目/Supermarket`  
> **数据库**：Oracle（scott/123456，localhost:1521/orcl，驱动 `lib/ojdbc8.jar`）

---

## 一、任务目标

将现有基于 `Scanner` + `System.out` 的控制台程序，改造为 **Java Swing 桌面 GUI 应用**，要求：

1. **功能等价**：保留控制台版全部业务功能，行为一致。
2. **分层清晰**：GUI 不直接操作 JDBC；业务逻辑抽到 Service 层；DAO 去除控制台依赖。
3. **零新依赖**：仅使用 JDK 自带 Swing/AWT，保留现有 `ojdbc8.jar`。
4. **可演示**：界面中文友好，适合课设答辩演示。
5. **可回退**：保留原 `lyons.page` 包不删除，新入口独立为 `lyons.gui.SupermarketApp`。

---

## 二、现有代码基线（必读）

### 2.1 当前入口

```
lyons.page.MainPage#main → mainPage() 主菜单循环
```

### 2.2 功能模块对照

| 模块 | 控制台类 | 功能 |
|------|----------|------|
| 主菜单 | `MainPage.mainPage()` | 商品维护 / 前台收银 / 商品管理 |
| 商品维护 | `GoodsPage` | 增删改查 + 显示全部 |
| 前台收银 | `MainPage.checkstandLogPage()` + `shoppingSettlementPage()` | 登录(3次) + 购物结算 |
| 售货员管理 | `SalesManPage` | 增删改查 + 显示全部 |
| 当日销售 | `GsalesPage.dailySaleGoodsPage()` | 只读列表 |

### 2.3 可复用（尽量不改）

- `lyons.entity.Goods` / `SalesMan` / `Gsales`
- `lyons.db.DbConn` / `DbClose`
- `lyons.tools.Arith`（金额乘除加减）
- `lyons.dao.*` 核心 SQL 逻辑

### 2.4 必须解耦的问题点

| 位置 | 问题 | 改造要求 |
|------|------|----------|
| `GoodsDao.queryGoods(3)` | 内部调用 `ScannerChoice.ScannerInfoString()` 读键盘 | 新增 `queryGoodsByKeyword(String keyword)`，原 case 3 改为调用新方法或废弃 |
| `QueryPrint.query()` / `querySettlement()` | 混合查询 + `System.out` 打印 + Scanner | 查询逻辑迁入 Service，打印由 JTable 替代 |
| `lyons.page.*` | 全部控制台 UI | 保留不删，GUI 新建 `lyons.gui` 包 |
| `ScannerChoice` | 控制台输入工具 | GUI 版不再使用，校验逻辑迁入 `InputValidator` |

---

## 三、目标架构

```
lyons.gui.*          → 界面展示与用户交互（Swing）
lyons.service.*      → 业务逻辑（从 page 抽取）
lyons.dao.*          → 数据库访问（去除 Scanner 依赖）
lyons.entity.*       → 实体类（不动）
lyons.db.*           → 连接管理（不动）
lyons.tools.Arith    → 工具类（不动）
lyons.page.*         → 原控制台（保留，@Deprecated 可选）
```

### 数据流

```
用户操作 → JPanel 事件监听 → Service 方法 → Dao 方法 → Oracle
                ↓
         JTable / JOptionPane 反馈结果
```

---

## 四、包结构与文件清单

### 4.1 新建文件（必须创建）

```
src/lyons/
├── service/
│   ├── GoodsService.java
│   ├── SalesManService.java
│   ├── CheckoutService.java
│   └── CheckoutResult.java          # 结算结果 DTO
├── gui/
│   ├── SupermarketApp.java          # 新 main 入口
│   ├── MainFrame.java               # 主窗口 + CardLayout
│   ├── util/
│   │   ├── DialogUtil.java          # JOptionPane 封装
│   │   ├── InputValidator.java      # 输入校验
│   │   └── TableBuilder.java        # JTable 列模型快捷构建
│   └── panel/
│       ├── MainMenuPanel.java
│       ├── GoodsPanel.java
│       ├── GoodsFormDialog.java
│       ├── GoodsEditDialog.java
│       ├── LoginPanel.java
│       ├── SettlementPanel.java
│       ├── ManagementMenuPanel.java
│       ├── SalesManPanel.java
│       ├── SalesManFormDialog.java
│       ├── SalesManEditDialog.java
│       └── DailySalesPanel.java
```

### 4.2 修改文件（最小改动）

| 文件 | 改动 |
|------|------|
| `GoodsDao.java` | 新增 `queryGoodsByKeyword(String keyword)`；`queryGoods(3)` 改为接收参数或标记废弃 |
| `.idea/runConfigurations/MainPage.xml` | 新增或复制为 `SupermarketApp` 运行配置 |

### 4.3 不修改

- 所有 SQL 脚本（`files/sql文件/`）
- `entity`、`db`、`Arith`
- 原 `page` 包全部文件

---

## 五、Service 层接口规范

### 5.1 GoodsService

```java
package lyons.service;

public class GoodsService {
    private final GoodsDao goodsDao = new GoodsDao();

    /** 添加商品 */
    public boolean addGoods(String name, double price, int quantity);

    /** 按 key 更新：1=名称 2=价格 3=数量 */
    public boolean updateGoods(int gid, int fieldKey, String newName, Double newPrice, Integer newQuantity);

    /** 删除商品 */
    public boolean deleteGoods(int gid);

    /** 查询：1=数量升序 2=价格升序 */
    public List<Goods> queryGoodsSorted(int sortKey);

    /** 关键字模糊查询 */
    public List<Goods> searchByKeyword(String keyword);

    /** 显示全部 */
    public List<Goods> listAll();

    /** 按 gid 或名称精确/模糊查一条（收银选品用） */
    public List<Goods> findByIdOrName(int gid, String name);

    /** 库存备注：0=售空 <10=不足10件 否则 "-" */
    public static String stockRemark(int gnum);
}
```

### 5.2 SalesManService

```java
package lyons.service;

public class SalesManService {
    private final SalesManDao salesManDao = new SalesManDao();
    private final QueryPrint queryPrint = new QueryPrint(); // 或把 querySalesMan 迁入 Dao

    /** 登录验证，成功返回 SalesMan（含 sid），失败返回 null */
    public SalesMan login(String username, String password);

    public boolean addSalesMan(String name, String password);
    public boolean updateName(int sid, String newName);
    public boolean updatePassword(int sid, String newPassword);
    public boolean deleteSalesMan(String name);
    public List<SalesMan> searchByKeyword(String keyword);
    public List<SalesMan> listAll();
    public List<SalesMan> findByExactName(String name);
}
```

### 5.3 CheckoutService + CheckoutResult

```java
package lyons.service;

public class CheckoutResult {
    private final boolean success;
    private final String message;
    private final double change;      // 找零，失败时为 0
    // 构造器 + getter
}

public class CheckoutService {
    /**
     * 购物结算（事务）：
     * 1. 校验商品存在且库存 >= quantity
     * 2. 计算总价 = Arith.mul(quantity, price)
     * 3. 校验 paidAmount >= 总价
     * 4. conn.setAutoCommit(false)
     * 5. GsalesDao.shoppingSettlement + GoodsDao.updateGoods(3, 扣库存)
     * 6. commit 或 rollback
     * 逻辑与 MainPage.shoppingSettlementPage 完全一致
     */
    public CheckoutResult checkout(int gid, int salesManId, int quantity, double paidAmount);
}
```

### 5.4 收银搜索辅助（替代 QueryPrint.querySettlement）

```java
/** 关键字搜索可售商品（gnum > 0） */
public List<Goods> searchAvailableGoods(String keyword);

/**
 * 返回选品状态码（与控制台语义一致）：
 *  正数 = 唯一商品 gid
 *  -1 = 售空（有匹配但库存为0）
 *  -2 = 多条匹配需用户选 gid
 *  -3 = 查无此商品
 */
public int resolveSettlementSelection(String keyword);
```

---

## 六、DAO 层改造细则

### 6.1 GoodsDao 新增方法

```java
/**
 * 关键字模糊查询（从 queryGoods case 3 抽出，不再读 Scanner）
 */
public ArrayList<Goods> queryGoodsByKeyword(String keyword) {
    String sql = "SELECT * FROM GOODS WHERE GNAME LIKE '%'||?||'%'";
    // 参数绑定 keyword，其余与现 case 3 相同
}
```

### 6.2 queryGoods 兼容处理

```java
// 方案：保留 queryGoods(int key) 但 case 3 改为抛异常或返回空列表并注释废弃
// GUI 和 Service 统一调用 queryGoodsByKeyword
```

---

## 七、GUI 层详细规范

### 7.1 SupermarketApp（入口）

```java
public class SupermarketApp {
    public static void main(String[] args) {
        // 启动前检测数据库连接
        if (DbConn.getconn() == null) {
            JOptionPane.showMessageDialog(null,
                "无法连接 Oracle 数据库，请检查服务与 scott 账号配置。",
                "连接失败", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainFrame().setVisible(true);
        });
    }
}
```

### 7.2 MainFrame

- 尺寸：900 × 600，居中，`setDefaultCloseOperation(EXIT_ON_CLOSE)`
- 标题：`商超购物管理系统`
- 布局：`BorderLayout`
  - `CENTER`：`JPanel contentPanel` + `CardLayout cardLayout`
  - `SOUTH`：状态栏 `JLabel statusLabel`（显示"就绪" / 当前模块名）
- Card 名称常量：

```java
public static final String CARD_MAIN_MENU     = "MAIN_MENU";
public static final String CARD_GOODS         = "GOODS";
public static final String CARD_LOGIN         = "LOGIN";
public static final String CARD_SETTLEMENT    = "SETTLEMENT";
public static final String CARD_MANAGEMENT    = "MANAGEMENT";
public static final String CARD_SALESMAN      = "SALESMAN";
public static final String CARD_DAILY_SALES   = "DAILY_SALES";
```

- 提供 `public void showCard(String cardName)` 供各 Panel 调用
- 提供 `public void setStatus(String text)` 更新状态栏

### 7.3 MainMenuPanel

**布局**：`GridBagLayout` 或垂直 `BoxLayout`，三个大按钮居中。

| 按钮文本 | 动作 |
|----------|------|
| 商品维护 | `showCard(CARD_GOODS)` |
| 前台收银 | `showCard(CARD_LOGIN)` |
| 商品管理 | `showCard(CARD_MANAGEMENT)` |
| 退出系统 | `System.exit(0)` |

### 7.4 GoodsPanel（商品维护）

**顶部工具栏**（`FlowLayout`）：

| 控件 | 行为 |
|------|------|
| 添加 | 打开 `GoodsFormDialog`（mode=ADD），成功后刷新表格 |
| 修改 | 需选中一行 → 打开 `GoodsEditDialog` |
| 删除 | 需选中一行 → `JOptionPane.showConfirmDialog` → `GoodsService.deleteGoods` |
| 查询方式 `JComboBox` | 选项：全部 / 数量升序 / 价格升序 / 关键字查询 |
| 关键字 `JTextField` | 仅"关键字查询"时启用 |
| 查询 | 按 ComboBox 执行查询并刷新 JTable |
| 刷新 | `listAll()` |
| 返回主菜单 | `showCard(CARD_MAIN_MENU)` |

**中部**：`JScrollPane` + `JTable`

| 列名 | 字段 |
|------|------|
| 商品编号 | gid |
| 商品名称 | gname |
| 商品价格 | gprice（保留两位小数显示） |
| 商品数量 | gnum |
| 备注 | `GoodsService.stockRemark(gnum)` |

- 表格 `setSelectionMode(SINGLE_SELECTION)`
- 使用 `DefaultTableModel`，列不可编辑

### 7.5 GoodsFormDialog（添加）

- `JDialog`，modal=true，标题"添加商品"
- 字段：名称 `JTextField`、价格 `JTextField`、数量 `JSpinner`（min=1）
- 校验（`InputValidator`）：
  - 名称非空
  - 价格：正则 `(([1-9][0-9]*)\\.([0-9]{2}))|[0]\\.([0-9]{2})`（与控制台一致）
  - 数量：正整数
- 确定 → `GoodsService.addGoods` → 成功弹窗 → `dispose`
- 取消 → `dispose`

### 7.6 GoodsEditDialog（修改）

- 传入选中 `Goods` 对象
- `JComboBox` 选择修改项：名称 / 价格 / 数量
- 动态显示对应输入框
- 确定 → `GoodsService.updateGoods(gid, fieldKey, ...)`

### 7.7 LoginPanel（收银登录）

- 用户名 `JTextField`、密码 `JPasswordField`
- 登录按钮、返回主菜单按钮
- 剩余次数标签（初始 3）
- 逻辑：
  1. `SalesManService.login(username, password)`
  2. 成功 → 保存 `currentSalesManId` 到 `MainFrame` 或 `SettlementPanel` → `showCard(CARD_SETTLEMENT)`
  3. 失败 → 次数减 1，次数为 0 时弹窗"已被强制退出"并 `System.exit(0)`（与控制台一致）

### 7.8 SettlementPanel（购物结算）

**布局**：上下分割 `JSplitPane`（VERTICAL）

**上半部分 — 选品区**：

| 控件 | 行为 |
|------|------|
| 关键字 `JTextField` + 搜索按钮 | 调用 `searchAvailableGoods` 或 `resolveSettlementSelection` |
| 商品列表 `JTable` | 显示搜索结果（仅 gnum>0 的商品） |
| 购买数量 `JSpinner` | max = 选中商品库存 |

**下半部分 — 结算区**：

| 控件 | 行为 |
|------|------|
| 选中商品信息标签 | 名称、单价、数量、总价 |
| 实付金额 `JTextField` | |
| 确认购买按钮 | 调用 `CheckoutService.checkout` |
| 找零显示标签 | 成功后显示 |
| 继续购物 / 返回登录 / 返回主菜单 | 导航按钮 |

**业务规则（必须与控制台一致）**：

- 关键字无匹配 → 提示"查无此商品"
- 有匹配但全部售空 → 提示"该商品已售空"
- 多条匹配 → 表格展示，用户选中 gid 后再输入数量
- 数量 > 库存 → 提示"仓库储备不足"
- 实付 < 总价 → 提示"缴纳金额不足"
- 支付成功 → 显示找零 + "谢谢光临，欢迎下次惠顾"

### 7.9 ManagementMenuPanel（商品管理子菜单）

| 按钮 | 动作 |
|------|------|
| 售货员管理 | `showCard(CARD_SALESMAN)` |
| 列出当日卖出列表 | `showCard(CARD_DAILY_SALES)` |
| 返回主菜单 | `showCard(CARD_MAIN_MENU)` |

### 7.10 SalesManPanel（售货员管理）

结构与 `GoodsPanel` 对称：

| 列名 | 字段 |
|------|------|
| 售货员编号 | sid |
| 售货员姓名 | sname |
| 售货员密码 | spassword |

- 添加 → `SalesManFormDialog`
- 修改 → `SalesManEditDialog`（改姓名或密码）
- 删除 → 按**姓名**删除（与 `SalesManDao.deleteSalesMan(String)` 一致）
- 查询 → 关键字模糊查询
- 刷新 → `listAll()`

### 7.11 DailySalesPanel（当日销售）

- 只读 `JTable`，进入面板时自动加载 `GsalesDao.dailyGsales()`
- 列：商品名称、商品价格、商品数量、销量、备注
- 备注规则与商品表相同（售空 / 不足10件 / -）
- 无数据 → 提示"今日无商品售出"
- 返回按钮 → `showCard(CARD_MANAGEMENT)`

---

## 八、工具类规范

### 8.1 DialogUtil

```java
public final class DialogUtil {
    public static void showInfo(Component parent, String message);
    public static void showError(Component parent, String message);
    public static boolean confirm(Component parent, String message);
}
```

### 8.2 InputValidator

```java
public final class InputValidator {
    /** 价格两位小数，不合法返回 null */
    public static Double parsePrice(String text);
    /** 正整数，不合法返回 null */
    public static Integer parsePositiveInt(String text);
    public static boolean isNotBlank(String text);
}
```

### 8.3 TableBuilder

```java
public final class TableBuilder {
    /** 根据列名和二维数据快速构建 DefaultTableModel */
    public static DefaultTableModel createModel(String[] columnNames, Object[][] data);
    /** List<Goods> → Object[][] */
    public static Object[][] fromGoodsList(List<Goods> list);
    public static Object[][] fromSalesManList(List<SalesMan> list);
    public static Object[][] fromGsalesList(List<Gsales> list);
}
```

---

## 九、实施阶段与验收标准

### 阶段 1：基础设施（验收：能启动主窗口）

- [ ] 创建 `service` 包下 3 个 Service + `CheckoutResult`
- [ ] `GoodsDao.queryGoodsByKeyword` 新增完成
- [ ] `SupermarketApp` + `MainFrame` + `MainMenuPanel` 可运行
- [ ] 数据库连接失败时有弹窗提示

### 阶段 2：商品维护（验收：商品 CRUD 全流程）

- [ ] `GoodsPanel` + `GoodsFormDialog` + `GoodsEditDialog`
- [ ] 三种查询 + 显示全部 + 库存备注正确
- [ ] 与控制台操作同一数据库，结果一致

### 阶段 3：售货员 + 报表（验收：人员管理与日报）

- [ ] `SalesManPanel` + 两个 Dialog
- [ ] `DailySalesPanel` 正确显示当日销售
- [ ] `ManagementMenuPanel` 导航正常

### 阶段 4：收银流程（验收：完整购物闭环）

- [ ] `LoginPanel` 三次登录限制
- [ ] `SettlementPanel` 搜索、选品、数量、支付、找零
- [ ] 事务提交后库存减少、gsales 表有记录

### 阶段 5：收尾

- [ ] 所有 Panel 有"返回"导航，无死胡同
- [ ] 中文界面无乱码（源文件 UTF-8）
- [ ] IDEA 运行配置指向 `lyons.gui.SupermarketApp`
- [ ] 全功能手动回归测试通过

---

## 十、测试用例（手动回归）

### 10.1 商品维护

| 步骤 | 操作 | 期望 |
|------|------|------|
| 1 | 添加商品：名称=测试GUI，价格=9.99，数量=20 | 表格出现新行 |
| 2 | 修改价格为 10.50 | 价格更新 |
| 3 | 关键字查询"测试" | 能查到 |
| 4 | 删除该商品并确认 | 行消失 |

### 10.2 收银

| 步骤 | 操作 | 期望 |
|------|------|------|
| 1 | 用 admin/123456 登录 | 进入结算页 |
| 2 | 搜索"苹果"，买 2 个，实付 20.00 | 成功，显示找零 |
| 3 | 查 goods 表苹果库存 | 减少 2 |
| 4 | 查 gsales 表 | 有今日记录 |

### 10.3 登录安全

| 步骤 | 操作 | 期望 |
|------|------|------|
| 1 | 连续 3 次错误密码 | 程序退出 |

### 10.4 售货员

| 步骤 | 操作 | 期望 |
|------|------|------|
| 1 | 添加售货员 test/111111 | 列表出现 |
| 2 | 用 test 登录收银 | 可结算 |
| 3 | 删除 test | 登录失败 |

---

## 十一、约束与禁止事项

1. **禁止**在 GUI 代码中直接 `new Scanner(System.in)` 或 `System.out.println` 作为用户反馈（`printStackTrace` 调试除外）。
2. **禁止**在 DAO 中读取 UI 输入。
3. **禁止**引入 JavaFX、FlatLaf 等第三方 UI 库。
4. **禁止**删除或大幅改写 `lyons.page` 原有控制台代码。
5. **禁止**修改数据库表结构或 SQL 脚本。
6. **尽量**不改动 `entity` 和 `db` 包。
7. 所有 Swing 组件创建与事件处理在 **EDT** 中执行（`SwingUtilities.invokeLater`）。
8. 金额计算统一使用 `Arith.mul` / `Arith.sub`，不使用裸 `*` `-` 避免精度问题。

---

## 十二、IDEA 运行配置

新建 Application 运行配置：

| 项 | 值 |
|----|-----|
| Main class | `lyons.gui.SupermarketApp` |
| Module | `Supermarket` |
| Working directory | 项目根目录 `Supermarket` |
| Classpath | 含 `lib/ojdbc8.jar` |

---

## 十三、给 Agent 的执行指令（可直接复制）

```
请按照 docs/swing-gui-implementation-prompt.md 的规范，将无人超市管理系统从控制台版改造为 Java Swing GUI 版。

执行要求：
1. 严格按「阶段 1 → 5」顺序实施，每阶段完成后简要汇报验收项。
2. 遵循现有代码风格（final 类、驼峰命名、中文注释）。
3. 最小改动原则：只新建 gui/service 包，微调 GoodsDao，不删 page 包。
4. 业务逻辑与控制台版保持一致，尤其是收银事务和登录 3 次限制。
5. 完成后更新 IDEA 运行配置，并列出手动测试步骤供用户验证。

从阶段 1 开始执行。
```

---

## 十四、附录：控制台 → GUI 导航映射

```
MainPage.mainPage()
├── 1 商品维护 → GoodsPanel
│   ├── 添加 → GoodsFormDialog(ADD)
│   ├── 更改 → GoodsEditDialog
│   ├── 删除 → confirm + deleteGoods
│   ├── 查询 → ComboBox 排序/关键字
│   └── 显示全部 → listAll
├── 2 前台收银 → LoginPanel → SettlementPanel
│   ├── 登录(3次) → SalesManService.login
│   └── 结算 → CheckoutService.checkout
└── 3 商品管理 → ManagementMenuPanel
    ├── 售货员管理 → SalesManPanel
    └── 当日销售 → DailySalesPanel
```

---

*文档版本：1.0 | 方案：Java Swing (A) | 生成日期：2026-07-01*
