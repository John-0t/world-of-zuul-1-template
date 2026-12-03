package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * 使用 JDK 直接运行的测试入口。任一用例失败时抛出 {@link AssertionError}。
 */
public final class ZuulTests {
    private ZuulTests() {
    }

    /**
     * 执行单元测试和命令行回归测试。
     *
     * @param args 本测试入口不需要命令行参数
     */
    public static void main(String[] args) {
        roomConnectsOnlyConfiguredExits();
        roomDescribesItsLocationAndExits();
        roomKeepsItsOwnItemsInOrder();
        parserReadsValidAndInvalidCommands();
        gameHandlesAnEntireSession();
        lookShowsItemsInTheCurrentRoom();
        backRetracesOnlySuccessfulMoves();
        teleportSelectsConfiguredDestinations();
        teleportRejectsAnEmptyDestinationList();
        gameMovesThroughThePortalAsOneStep();
        System.out.println("Zuul tests passed.");
    }

    private static void roomConnectsOnlyConfiguredExits() {
        Room hall = new Room("in the hall");
        Room library = new Room("in the library");
        Room courtyard = new Room("in the courtyard");

        hall.setExit("east", library);

        expectEquals(library, hall.getExit("east"), "设置后的东侧出口");
        expectEquals(null, hall.getExit("north"), "未设置的出口");
        expectEquals(null, library.getExit("west"), "出口不会自动生成反向路径");

        hall.setExit("east", courtyard);
        expectEquals(courtyard, hall.getExit("east"), "重新设置出口后的目标");
    }

    private static void roomDescribesItsLocationAndExits() {
        Room hall = new Room("in the hall");
        hall.setExit("east", new Room("in the library"));
        hall.setExit("south", new Room("in the courtyard"));

        expectEquals("in the hall", hall.getShortDescription(), "房间简述");
        List<String> details = hall.getLongDescription().lines().toList();
        expectEquals("You are in the hall.", details.getFirst(), "房间详述的首行");
        String exits = details.get(1);
        expect(exits.startsWith("Exits:"), "房间详述应列出出口");
        List<String> directions = List.of(exits.substring("Exits:".length()).trim().split("\\s+"));
        expect(directions.containsAll(List.of("east", "south")), "房间详述应包含两个已设置的方向");
    }

    private static void roomKeepsItsOwnItemsInOrder() {
        Room hall = new Room("in the hall");
        Room library = new Room("in the library");

        expectEquals("Items: none", hall.getItemsDescription(), "新房间应为空");
        hall.addItem(new Item("map", "A fold-out map", 25));
        hall.addItem(new Item("guide", "A visitor guide", 120));
        library.addItem(new Item("book", "A library book", 350));

        expectEquals(List.of("Items:", "- map: A fold-out map (25 g)", "- guide: A visitor guide (120 g)"),
                hall.getItemsDescription().lines().toList(), "大厅应按放入顺序列出每件物品的描述和重量");
        expectEquals(List.of("Items:", "- book: A library book (350 g)"),
                library.getItemsDescription().lines().toList(), "图书馆只能列出自己的物品");
    }

    private static void parserReadsValidAndInvalidCommands() {
        runInTerminal("  go   east\n\ngo\nwander north\nGO west\n", () -> {
            Parser parser = new Parser();

            Command movement = parser.getCommand();
            expect(!movement.isUnknown(), "go 应是已知命令");
            expectEquals("go", movement.getCommandWord(), "移动命令词");
            expectEquals("east", movement.getSecondWord(), "移动命令的方向");

            Command empty = parser.getCommand();
            expect(empty.isUnknown() && !empty.hasSecondWord(), "空行应解析成没有参数的未知命令");

            Command noDirection = parser.getCommand();
            expectEquals("go", noDirection.getCommandWord(), "缺少方向时应保留命令词");
            expect(!noDirection.hasSecondWord(), "缺少方向时不应生成参数");

            expect(parser.getCommand().isUnknown(), "未注册的命令词应被拒绝");
            expect(parser.getCommand().isUnknown(), "命令词的匹配应区分大小写");
        });
    }

    private static void gameHandlesAnEntireSession() {
        String input = "help\ngo\nwander\ngo north\ngo east\ngo north\ngo west\nquit later\nquit\n";
        String output = runInTerminal(input, () -> new Game().play());

        expectInOrder(output,
                "Welcome to the World of Zuul!",
                "You are outside the main entrance of the university.",
                "Your command words are:",
                "Go where?",
                "I don't know what you mean...",
                "There is no door!",
                "You are in a lecture theater.",
                "There is no door!",
                "You are outside the main entrance of the university.",
                "Quit what?",
                "Thank you for playing.  Good bye.");

        String commandList = output.lines()
                .dropWhile(line -> !line.equals("Your command words are:"))
                .skip(1)
                .findFirst()
                .orElseThrow(() -> new AssertionError("帮助应显示命令列表"));
        expect(List.of(commandList.trim().split("\\s+")).containsAll(List.of("go", "quit", "help")),
                "帮助应列出基础命令");
    }

    private static void lookShowsItemsInTheCurrentRoom() {
        String input = "help\nlook\ngo east\nlook\ngo west\ngo south\nlook\nquit\n";
        String output = runInTerminal(input, () -> new Game().play());
        String[] turns = output.split("(?m)^> ");

        expectEquals(9, turns.length, "每个命令应有一段独立输出");
        expect(List.of(turns[1].split("\\s+")).contains("look"), "帮助应列出 look");
        expectInOrder(turns[2], "You are outside the main entrance of the university.",
                "Exits:", "Items:", "- campus-map:", "(25 g)", "- visitor-guide:", "(120 g)");
        expect(!turns[3].contains("Items:"), "移动命令应继续只显示位置和出口");
        expectEquals(List.of("You are in a lecture theater.", "Exits: west", "Items: none"),
                turns[4].lines().toList(), "空教室应显示位置和出口，并说明没有物品");
        expectInOrder(turns[7], "You are in a computing lab.", "Exits:", "Items:", "- notebook:", "(180 g)");
        expect(!turns[7].contains("campus-map"), "进入实验室后只能看到当前房间的物品");
    }

    private static void backRetracesOnlySuccessfulMoves() {
        String input = String.join("\n",
                "help", "back", "go south", "go east", "go east", "go",
                "back extra", "look", "back", "back", "back", "quit") + "\n";
        String output = runInTerminal(input, () -> new Game().play());
        String[] turns = output.split("(?m)^> ");

        expectEquals(13, turns.length, "每个命令应有一段独立输出");
        expect(List.of(turns[1].split("\\s+")).contains("back"), "帮助应列出 back");
        expectEquals("There is no previous room.", turns[2].strip(), "刚开始游戏时没有返回记录");
        expectInOrder(turns[3], "You are in a computing lab.", "Exits:");
        expectInOrder(turns[4], "You are in the computing admin office.", "Exits:");
        expectEquals("There is no door!", turns[5].strip(), "办公室没有东侧出口");
        expectEquals("Go where?", turns[6].strip(), "缺少方向时应提示玩家");
        expectEquals("Back takes no arguments.", turns[7].strip(), "带参数的 back 应提示玩家");
        expectInOrder(turns[8], "You are in the computing admin office.", "Exits:");
        expectInOrder(turns[9], "You are in a computing lab.", "Exits:");
        expectInOrder(turns[10], "You are outside the main entrance of the university.", "Exits:");
        expectEquals("There is no previous room.", turns[11].strip(), "退到起点后应已用完成功移动的记录");
    }

    private static void teleportSelectsConfiguredDestinations() {
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");
        List<Room> destinations = List.of(theater, pub, lab, office);
        RandomGenerator random = new RandomGenerator() {
            private final int[] selections = {2, 0, 3, 1};
            private int nextSelection;

            @Override
            public int nextInt(int bound) {
                expectEquals(destinations.size(), bound, "随机范围应覆盖候选房间");
                return selections[nextSelection++];
            }

            @Override
            public long nextLong() {
                throw new AssertionError("传送应使用候选数量作为随机索引的上限");
            }
        };
        Room portal = new TeleportRoom("in a portal room", destinations, random);

        expectEquals(lab, portal.resolveArrival(), "第一次传送应到实验室");
        expectEquals(theater, portal.resolveArrival(), "第二次传送应到阶梯教室");
        expectEquals(office, portal.resolveArrival(), "第三次传送应到管理办公室");
        expectEquals(pub, portal.resolveArrival(), "第四次传送应到校园酒吧");
        expectEquals(lab, lab.resolveArrival(), "普通房间的到达位置应是该房间");
    }

    private static void teleportRejectsAnEmptyDestinationList() {
        try {
            new TeleportRoom("in a portal room", List.of(), RandomGenerator.getDefault());
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("传送房间应至少有一个目标");
    }

    private static void gameMovesThroughThePortalAsOneStep() {
        String input = "go up\nlook\nback\nback\nquit\n";
        String output = runInTerminal(input, () -> new Game().play());
        String[] turns = output.split("(?m)^> ");
        List<String> move = turns[1].lines().toList();
        List<String> look = turns[2].lines().toList();
        List<String> destinations = List.of(
                "You are in a lecture theater.",
                "You are in the campus pub.",
                "You are in a computing lab.",
                "You are in the computing admin office.");

        expectEquals("You enter a portal room and are sent to another room.", move.getFirst(), "传送提示");
        expect(destinations.contains(move.get(1)), "传送应到达四个普通候选房间之一");
        expect(move.get(2).startsWith("Exits:"), "移动后应显示目标房间的出口");
        expectEquals(move.get(1), look.getFirst(), "look 应显示传送后的房间");
        expectEquals(move.get(2), look.get(1), "look 应显示传送后的出口");
        expectInOrder(turns[3], "You are outside the main entrance of the university.", "Exits:");
        expectEquals("There is no previous room.", turns[4].strip(), "一次传送只能占用一步移动记录");
    }

    private static String runInTerminal(String input, Runnable run) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream capturedOut = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(capturedOut);
            run.run();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            capturedOut.close();
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static void expectInOrder(String output, String... fragments) {
        int offset = 0;
        for (String fragment : fragments) {
            int index = output.indexOf(fragment, offset);
            expect(index >= 0, "终端未按顺序输出预期文本「" + fragment + "」");
            offset = index + fragment.length();
        }
    }

    private static void expectEquals(Object expected, Object actual, String description) {
        expect(Objects.equals(expected, actual),
                description + "，预期为「" + expected + "」，实际为「" + actual + "」");
    }

    private static void expect(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
    }
}
