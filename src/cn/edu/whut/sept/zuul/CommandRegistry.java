package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 维护游戏支持的命令及其处理方法，供解析器、帮助信息和命令分派共用。
 */
final class CommandRegistry {
    /** 按注册顺序保存命令及对应的处理方法。 */
    private static final Map<String, Handler> HANDLERS = createHandlers();

    /** 命令注册信息由类统一维护。 */
    private CommandRegistry() {
    }

    /**
     * 查找指定命令的处理方法。
     *
     * @param word 待查找的命令词，可以为 {@code null}
     * @return 对应的处理方法，未注册时返回 {@code null}
     */
    static Handler find(String word) {
        return HANDLERS.get(word);
    }

    /**
     * 获取用于显示帮助的命令词。
     *
     * @return 按注册顺序排列的只读命令词集合
     */
    static Set<String> words() {
        return HANDLERS.keySet();
    }

    /**
     * 为每个命令注册一项处理逻辑。普通命令执行后继续游戏，退出命令根据参数决定结果。
     *
     * @return 不可修改的命令映射
     */
    private static Map<String, Handler> createHandlers() {
        Map<String, Handler> handlers = new LinkedHashMap<>();
        handlers.put("go", (game, command) -> {
            game.goRoom(command);
            return false;
        });
        handlers.put("quit", Game::quit);
        handlers.put("help", (game, command) -> {
            game.printHelp();
            return false;
        });
        handlers.put("look", (game, command) -> {
            game.look();
            return false;
        });
        handlers.put("back", (game, command) -> {
            game.back(command);
            return false;
        });
        return Collections.unmodifiableMap(handlers);
    }

    /** 定义一条命令执行时需要完成的操作。 */
    @FunctionalInterface
    interface Handler {
        /**
         * 在当前游戏中执行已经解析的命令。
         *
         * @param game 当前运行的游戏
         * @param command 玩家输入的命令
         * @return 游戏应结束时返回 {@code true}，否则返回 {@code false}
         */
        boolean execute(Game game, Command command);
    }
}
