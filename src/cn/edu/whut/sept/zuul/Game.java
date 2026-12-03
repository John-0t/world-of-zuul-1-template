package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * 管理 World of Zuul 的房间地图、玩家位置和命令循环。
 * 创建实例后，调用 {@link #play()} 开始游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 读取并解析玩家输入的命令。 */
    private Parser parser;

    /** 玩家当前所在的房间。 */
    private Room currentRoom;

    /** 已成功离开的房间，最近离开的一间位于栈顶。 */
    private final Deque<Room> roomHistory = new ArrayDeque<>();

    /**
     * 创建房间地图，设置起点并初始化命令解析器。
     */
    public Game()
    {
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建普通房间和传送房间，连接出口并放置物品，玩家从学校正门外出发。
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // 先创建房间，再用这些对象连接出口。
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        Room portal = new TeleportRoom("in a portal room", List.of(theater, pub, lab, office), new Random());

        // 每次调用只设置一个方向，返回路径需要单独设置。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        outside.setExit("up", portal);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        outside.addItem(new Item("campus-map", "A folded map of the university", 25));
        outside.addItem(new Item("visitor-guide", "A guide to the campus buildings", 120));
        lab.addItem(new Item("notebook", "A notebook from the computing lab", 180));

        currentRoom = outside;  // start game outside
    }

    /**
     * 显示欢迎信息，循环读取和执行命令，直到玩家输入有效的退出命令。
     */
    public void play()
    {
        printWelcome();

        // 命令处理的返回值决定是否结束循环。
        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 显示欢迎语、帮助提示和起点房间的信息。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 从注册表查找并执行对应的命令。遇到未知命令时给出提示。
     *
     * @param command 解析器生成的命令对象
     * @return 游戏应结束时返回 {@code true}，其他情况返回 {@code false}
     */
    private boolean processCommand(Command command)
    {
        CommandRegistry.Handler handler = CommandRegistry.find(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    // implementations of user commands:

    /**
     * 执行 {@code help} 命令，在终端显示帮助信息和合法命令列表。
     */
    void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 {@code look} 命令，查看当前房间、可走的出口和房间里的物品。
     */
    void look()
    {
        System.out.println(currentRoom.getLongDescription());
        System.out.println(currentRoom.getItemsDescription());
    }

    /**
     * 执行 {@code go} 命令。找到指定方向的出口时进入该房间并显示实际落点。
     * 缺少方向或该方向没有出口时提示玩家，当前位置保持原样。
     *
     * @param command 移动命令，第二个词表示方向
     */
    void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            Room destination = nextRoom.resolveArrival();
            roomHistory.push(currentRoom);
            if (destination != nextRoom) {
                System.out.println("You enter a portal room and are sent to another room.");
            }
            currentRoom = destination;
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行 {@code back} 命令，返回最近离开的房间，并从历史记录中取走这一步。
     *
     * @param command 返回命令，应当没有第二个词
     */
    void back(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Back takes no arguments.");
            return;
        }

        Room previousRoom = roomHistory.pollFirst();
        if (previousRoom == null) {
            System.out.println("There is no previous room.");
            return;
        }

        currentRoom = previousRoom;
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 检查 {@code quit} 命令是否带有额外参数。带参数时显示提示并继续游戏。
     *
     * @param command 待检查的退出命令
     * @return 命令没有第二个词时返回 {@code true}，表示结束游戏
     */
    boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
