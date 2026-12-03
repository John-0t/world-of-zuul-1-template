package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从标准输入读取玩家输入，将一行文字解析为一条游戏命令。
 */
public class Parser
{
    /** 用于检查命令词和列出有效命令的对象。 */
    private CommandWords commands;

    /** 逐行读取标准输入的扫描器。 */
    private Scanner reader;

    /**
     * 创建解析器，准备命令词列表和标准输入扫描器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 输出提示符并读取一行输入。
     * 按空白字符分词，只使用前两个词。首词被识别时用作命令词，第二个词用作参数。
     *
     * @return 解析得到的命令。首词缺失或不受支持时，返回命令词为 {@code null} 的对象
     * @throws java.util.NoSuchElementException 标准输入没有下一行可读
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 将游戏支持的全部命令词输出到终端。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
