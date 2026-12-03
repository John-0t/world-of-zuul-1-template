package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 表示地图中的一个房间，保存位置描述、出口和房间里的物品。
 */
public class Room
{
    /** 用于向玩家描述房间位置的文字。 */
    private String description;

    /** 以方向为键、以相邻房间为值的出口映射。 */
    private HashMap<String, Room> exits;

    /** 这间房间中的物品，按放入顺序保存。 */
    private final List<Item> items = new ArrayList<>();

    /**
     * 创建一个带有位置描述的房间，初始出口为空。
     *
     * @param description 房间的位置描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置指定方向的出口。再次设置同一方向会替换原来的目标房间。
     *
     * @param direction 出口方向，例如 {@code east}
     * @param neighbor 通过该出口到达的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的位置描述。
     *
     * @return 创建时指定的房间描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取可显示给玩家的房间详情。
     *
     * @return 第一行是位置描述，第二行列出出口方向
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 将一件物品放入此房间。
     *
     * @param item 要放入的物品
     * @throws NullPointerException 传入的物品为空引用
     */
    public void addItem(Item item)
    {
        items.add(Objects.requireNonNull(item, "item"));
    }

    /**
     * 按放入顺序列出此房间的物品。
     *
     * @return 包含各件物品的名称、描述及重量的列表，房间为空时显示 {@code Items: none}
     */
    public String getItemsDescription()
    {
        if (items.isEmpty()) {
            return "Items: none";
        }

        StringBuilder description = new StringBuilder("Items:");
        for (Item item : items) {
            description.append("\n- ").append(item.formatForDisplay());
        }
        return description.toString();
    }

    /**
     * 把出口映射中的方向名称拼接成一行文字。
     *
     * @return 以 {@code Exits:} 开头的出口列表，方向顺序不固定
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查找指定方向通往的房间。
     *
     * @param direction 玩家选择的移动方向
     * @return 对应的相邻房间，没有可到达的房间时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 确定玩家进入本房间后的实际落点。普通房间的落点就是它自身。
     *
     * @return 玩家移动后实际到达的房间
     */
    Room resolveArrival()
    {
        return this;
    }
}


