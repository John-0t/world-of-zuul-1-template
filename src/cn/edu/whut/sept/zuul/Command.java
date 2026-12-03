package cn.edu.whut.sept.zuul;

/**
 * 保存一条游戏命令的命令词和可选的第二个词。
 * 命令词为 {@code null} 时表示未知命令。
 */
public class Command
{
    /** 命令词，例如 {@code go}。 */
    private String commandWord;

    /** 第二个词，例如移动方向 {@code east}。省略时为 {@code null}。 */
    private String secondWord;

    /**
     * 创建一条命令并保存两个词。
     *
     * @param firstWord 命令词，未知时传入 {@code null}
     * @param secondWord 第二个词，省略时传入 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取保存的命令词。
     *
     * @return 命令词，未知时返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 获取保存的第二个词。
     *
     * @return 第二个词，省略时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断这条命令是否被标记为未知。
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断这条命令是否带有第二个词。
     *
     * @return 第二个词不为 {@code null} 时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
