package cn.edu.whut.sept.zuul;

/**
 * 查询游戏注册的命令词，供解析输入和显示帮助时使用。
 */
public class CommandWords
{
    /**
     * 创建命令词查询对象，使用游戏的命令注册表。
     */
    public CommandWords()
    {
    }

    /**
     * 检查给定的词是否为游戏支持的命令，比较时区分大小写。
     *
     * @param aString 待检查的词，可以为 {@code null}
     * @return 找到完全匹配的命令词时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        return CommandRegistry.find(aString) != null;
    }

    /**
     * 按列表顺序将全部命令词输出到同一行，各词以空格隔开。
     */
    public void showAll()
    {
        for(String command: CommandRegistry.words()) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
