# 软件工程实践一实验报告

## 原始工程结构

World of Zuul 是一个 Java 命令行探险游戏。原版在程序启动时创建五个房间，玩家从学校正门外出发，可以输入 `go` 移动、`help` 查看帮助、`quit` 退出游戏。源码位于 `cn.edu.whut.sept.zuul` 包内，共有六个类。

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
