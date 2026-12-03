package cn.edu.whut.sept.zuul;

/**
 * 保存游戏支持的命令词，供解析输入和显示帮助时使用。
 */
public class CommandWords
{
    /** 支持的命令词，按帮助信息的显示顺序排列。 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令词查询对象，使用类中已有的命令词列表。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 检查给定的词是否为游戏支持的命令，比较时区分大小写。
     *
     * @param aString 待检查的词，可以为 {@code null}
     * @return 找到完全匹配的命令词时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 按列表顺序将全部命令词输出到同一行，各词以空格隔开。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
