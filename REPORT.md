# 软件工程实践一实验报告

## 原始工程结构

World of Zuul 是一个 Java 命令行探险游戏。原版在程序启动时创建五个房间，玩家从学校正门外出发，可以输入 `go` 移动、`help` 查看帮助、`quit` 退出游戏。源码位于 `cn.edu.whut.sept.zuul` 包内，共有六个类。

本节的类图和职责说明依据模板提交 `9c68839`。

### UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void$
    }
    class Game {
        -Parser parser
        -Room currentRoom
        -createRooms() void
        +play() void
        -processCommand(Command command) boolean
        -goRoom(Command command) void
    }
    class Room {
        -String description
        -HashMap exits
        +setExit(String direction, Room neighbor) void
        +getExit(String direction) Room
        +getLongDescription() String
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands() void
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(String aString) boolean
        +showAll() void
    }

    Main ..> Game : 创建并启动
    Game --> "1" Parser : parser
    Game --> "1" Room : currentRoom
    Game ..> Command : 执行命令
    Parser --> "1" CommandWords : commands
    Parser ..> Command : 创建并返回
    Room --> "0..*" Room : exits
```

### 各类的职责

| 类 | 职责 |
| --- | --- |
| [Main](src/cn/edu/whut/sept/zuul/Main.java) | 程序入口，创建一个 `Game` 对象并调用 `play()`。 |
| [Game](src/cn/edu/whut/sept/zuul/Game.java) | 建立地图并保存当前房间。在主循环中读取和分派命令，处理移动、帮助和退出。 |
| [Room](src/cn/edu/whut/sept/zuul/Room.java) | 保存房间描述和出口。出口映射以方向字符串为键，以相邻的 `Room` 对象为值。 |
| [Parser](src/cn/edu/whut/sept/zuul/Parser.java) | 从终端读取一行输入，取出前两个词，检查命令词，然后构造 `Command` 对象。 |
| [Command](src/cn/edu/whut/sept/zuul/Command.java) | 保存命令词和可选的第二个词，并提供方法判断命令是否未知、是否带参数。 |
| [CommandWords](src/cn/edu/whut/sept/zuul/CommandWords.java) | 维护合法命令列表，负责判断命令词是否合法，并输出可用命令。 |

类图中的实线箭头表示通过字段保存对象引用。比如 `Game` 的 `currentRoom` 只保存当前所在的一个房间。房间通过 `exits` 保存相邻房间的引用，所以 `Room` 有一条指向自身的关联。虚线箭头表示方法中的依赖，例如 `Main.main()` 创建并启动 `Game`。

### 命令执行示例

本地运行时，从学校正门外输入 `go east`，游戏显示当前位置为阶梯教室，出口为 `west`。这个过程对应以下代码：

1. `Game.play()` 调用 `Parser.getCommand()`。解析器把输入拆成 `go` 和 `east`，确认 `go` 是合法命令后，返回一个 `Command`。
2. `Game.processCommand()` 读到命令词 `go`，调用 `goRoom()`。它通过当前房间的 `getExit("east")` 找到阶梯教室。
3. `Game` 更新 `currentRoom`，再调用新房间的 `getLongDescription()`，打印房间描述和可走的出口。

## 设计改进

### 命令分派

原版在 `CommandWords` 里维护合法命令列表，在 `Game.processCommand()` 里用多条 `if/else` 分支执行命令。添加一条命令时，需要同时改命令列表和分派逻辑，漏改其中一处就可能出现能识别但无法执行的命令。

改进后，[CommandRegistry](src/cn/edu/whut/sept/zuul/CommandRegistry.java) 把命令词和对应的处理方法放在同一张注册表中。解析器通过 `CommandWords` 查询注册表，帮助列表也从注册表读取。游戏收到命令后，按命令词查找处理方法并执行。扩展时实现相应的处理方法，再在注册表中添加一项即可。

### 重构验证

重构前先在原版上运行四个基线测试，重构后运行同一组用例，两次均通过。测试覆盖房间出口、正常和未知命令的解析，以及缺少方向、出口不存在、移动后返回和退出等终端行为。

## 功能扩充

### 房间物品与 look 命令

新增 [Item](src/cn/edu/whut/sept/zuul/Item.java) 表示房间中的物品，记录名称、描述和以克为单位的重量。每个 `Room` 有自己的物品列表，可以存放任意数量的物品，并按放入顺序显示。

新增的 `look` 命令通过命令注册表接入游戏。它显示当前房间的位置和出口，再列出每件物品的名称、描述和重量。学校正门外放有地图和访客指南，计算机实验室放有笔记本。没有物品的房间显示 `Items: none`。

实测从起点输入 `look` 可以看到两件物品，向东进入阶梯教室后输入 `look` 会提示房间为空。新增的单元测试和命令行测试检查了多件物品的显示、房间之间的物品隔离，以及移动后查看正确房间。原有回归测试与新增测试均通过。

### 连续返回 back 命令

每次 `go` 成功移动前，`Game` 都会把当前房间压入历史栈。执行 `back` 时，游戏取出最近离开的房间，返回该处并显示位置和出口。连续输入 `back` 可以逐步沿原路返回。移动失败或给 `back` 加参数时，游戏会提示玩家并保留原来的路线记录。

实测从校门口向南进入计算机实验室，再向东进入管理办公室，连续两次 `back` 依次返回实验室和校门。历史用完后再次输入 `back`，会显示 `There is no previous room.`。回归测试也覆盖了走错方向、缺少移动方向和带参数的 `back`，全部测试通过。

### 随机传送房间

在学校正门外新增向上的出口。输入 `go up` 会进入 [TeleportRoom](src/cn/edu/whut/sept/zuul/TeleportRoom.java)，随后随机到达阶梯教室、校园酒吧、计算机实验室或管理办公室，并显示实际落点及其出口。

普通房间的落点是自身，传送房间则从候选列表选出落点。移动时只把出发房间记录一次，因此传送结束后可以用 `look` 查看实际所在的房间，也可以用一次 `back` 返回校门。

单元测试使用可控的随机数逐一验证四个候选落点，并检查空候选列表会被拒绝。命令行测试验证了传送提示、落点范围、`look` 的位置和 `back` 的返回行为。新增测试和原有回归测试均通过。

## 运行与测试

在安装了 JDK 21 的 Windows 电脑上，打开命令提示符，在项目根目录执行下面两条命令。

```cmd
javac -encoding UTF-8 -d out -sourcepath src src\cn\edu\whut\sept\zuul\Main.java
java -cp out cn.edu.whut.sept.zuul.Main
```

游戏从学校正门外开始。看到提示符 `>` 后，可以按表中的顺序试玩。

| 操作 | 预期结果 |
| --- | --- |
| 输入 `help`，再输入 `look` | 帮助列出可用命令。查看校门时能看到校园地图（25 克）和访客指南（120 克）。 |
| 依次输入 `go south`、`go east`、`back`、`back` | 从校门经过计算机实验室到管理办公室，再沿原路退回校门。 |
| 在校门输入 `go up`，再输入 `look`、`back` | 随机到达四个候选房间之一。可查看落点的房间和物品，再用一次 `back` 返回校门。 |
| 输入 `quit` | 退出游戏。 |

退出游戏后，在同一命令提示符运行自动测试。

```cmd
javac -encoding UTF-8 -d out -sourcepath src test\cn\edu\whut\sept\zuul\ZuulTests.java
java -cp out cn.edu.whut.sept.zuul.ZuulTests
```

从提交 `c1a97ed` 的源码在独立目录重新编译，以上试玩路线和 [ZuulTests](test/cn/edu/whut/sept/zuul/ZuulTests.java) 中的 10 个测试用例都通过，测试程序输出 `Zuul tests passed.`。

## 开发记录

Git 实训平台的 7 项实验共 26 关，页面显示全部完成。游戏项目从个人 Fork 克隆到本地。先运行原版，再按实际开发进度分别提交和推送。

| 提交 | 本批内容 |
| --- | --- |
| `539b45e` | 记录原版的类图和代码结构。 |
| `4469412` | 给原版六个类补中文 Javadoc，新增包说明。 |
| `2f60b52` | 重构命令分派，加入回归测试。 |
| `d63798e` | 添加房间物品、`look` 命令和对应测试。 |
| `9652234` | 添加可连续返回的 `back` 命令和对应测试。 |
| `c1a97ed` | 添加随机传送房间和对应测试。 |
