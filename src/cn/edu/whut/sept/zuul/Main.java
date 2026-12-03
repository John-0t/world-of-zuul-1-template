package cn.edu.whut.sept.zuul;

/**
 * World of Zuul 文本探险游戏的命令行入口。
 */
public class Main {

    /**
     * 创建并启动一局游戏。
     *
     * @param args 命令行参数，游戏目前不读取这些参数
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
